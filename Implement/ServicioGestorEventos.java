package Implement;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Lógica de negocio del gestor, desacoplada de las ventanas Swing. */
public final class ServicioGestorEventos {
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private final GestorEventos gestor;

    public ServicioGestorEventos(GestorEventos gestor) {
        if (gestor == null) {
            throw new IllegalArgumentException("El gestor no puede ser nulo");
        }
        this.gestor = gestor;
    }

    public GestorEventos getGestor() {
        return gestor;
    }

    public List<Solicitud> obtenerSolicitudesPendientes() {
        List<Solicitud> resultado = new ArrayList<>();
        Mc_ColaSSoli colas = gestor.getPendientes();
        for (int i = 0; i < colas.getN(); i++) {
            ColaSSoli cola = colas.getC()[i];
            if (cola == null) continue;
            int indice = cola.getFi();
            int cantidad = cola.nroElem();
            for (int j = 0; j < cantidad; j++) {
                Solicitud solicitud = cola.getV()[indice];
                if (solicitud != null) resultado.add(solicitud);
                indice = (indice + 1) % cola.getMAX();
            }
        }
        return resultado;
    }

    public List<Evento> obtenerEventosEnAgenda() {
        List<Evento> resultado = new ArrayList<>();
        NodoEvent nodo = gestor.getProgramados().getE();
        while (nodo != null) {
            resultado.add(nodo.getEv());
            nodo = nodo.getSig();
        }
        return resultado;
    }

    public List<Evento> obtenerEventosProgramados() {
        List<Evento> resultado = new ArrayList<>();
        for (Evento evento : obtenerEventosEnAgenda()) {
            if (estado(evento, "Programado")) resultado.add(evento);
        }
        return resultado;
    }

    public List<Evento> obtenerTodosLosEventos() {
        List<Evento> resultado = obtenerEventosEnAgenda();
        for (Solicitud solicitud : obtenerSolicitudesPendientes()) {
            if (solicitud.getE() != null && !resultado.contains(solicitud.getE())) {
                resultado.add(solicitud.getE());
            }
        }
        return resultado;
    }

    public List<Ambiente> obtenerAmbientes() {
        List<Ambiente> resultado = new ArrayList<>();
        LS_CircularAmb lista = gestor.getAmbientes();
        if (lista.esVacia()) return resultado;
        NodoAmb nodo = lista.getA();
        do {
            resultado.add(nodo.getAm());
            nodo = nodo.getSig();
        } while (nodo != lista.getA());
        return resultado;
    }

    public List<Responsable> obtenerResponsables() {
        List<Responsable> resultado = new ArrayList<>();
        NodoResp nodo = gestor.getResponsables().getR();
        while (nodo != null) {
            resultado.add(nodo.getRe());
            nodo = nodo.getSig();
        }
        return resultado;
    }

    public List<Accion> obtenerHistorialReciente() {
        List<Accion> resultado = new ArrayList<>();
        PilaAcc pila = gestor.getHistorial();
        for (int i = pila.getTope(); i >= 0; i--) {
            Accion accion = pila.getV()[i];
            if (accion != null) resultado.add(accion);
        }
        return resultado;
    }

    public List<String> obtenerTipos() {
        List<String> tipos = new ArrayList<>();
        agregarTiposHoja(gestor.getTipos().getRaiz(), tipos);
        if (tipos.isEmpty()) {
            Collections.addAll(tipos, "Academico", "Comercial", "Cultural", "Deportivo");
        }
        return tipos;
    }

    public List<Evento> obtenerEventosPorTipo(String tipo) {
        reconstruirClasificacion();
        NodoTipo nodo = gestor.getTipos().buscar(gestor.getTipos().getRaiz(), tipo);
        if (nodo == null || nodo.getIzq() != null || nodo.getDer() != null) return new ArrayList<>();
        List<Evento> resultado = new ArrayList<>();
        NodoEvent actual = nodo.getTipo().getLE().getE();
        while (actual != null) {
            resultado.add(actual.getEv());
            actual = actual.getSig();
        }
        return resultado;
    }

    public ResultadoOperacion registrarSolicitud(Solicitud solicitud) {
        if (solicitud == null || solicitud.getE() == null) {
            return ResultadoOperacion.error("La solicitud no contiene un evento.");
        }
        Evento evento = solicitud.getE();
        String validacion = validarEvento(evento, solicitud.getSolicitante());
        if (validacion != null) return ResultadoOperacion.error(validacion);
        if (gestor.getTipos().buscar(gestor.getTipos().getRaiz(), evento.getTipo()) == null) {
            return ResultadoOperacion.error("El tipo seleccionado no está registrado en el árbol de tipos.");
        }
        if (gestor.getPendientes().getN() == 0) gestor.getPendientes().llenar(1);
        int colaElegida = colaMenosCargada();
        if (colaElegida < 0) return ResultadoOperacion.error("No hay una cola disponible para nuevas solicitudes.");
        evento.setEstado("Pendiente");
        solicitud.setEstado("Pendiente");
        if (!gestor.getPendientes().adicionar(colaElegida, solicitud)) {
            return ResultadoOperacion.error("No se pudo añadir la solicitud a la cola seleccionada.");
        }
        gestor.getHistorial().adi(new Accion("Registro de solicitud", evento));
        reconstruirClasificacion();
        return ResultadoOperacion.exito("Solicitud registrada correctamente.");
    }

    public ResultadoOperacion aprobarSolicitud(int idSolicitud) {
        Solicitud solicitud = buscarSolicitud(idSolicitud);
        if (solicitud == null) return ResultadoOperacion.error("No se encontró la solicitud pendiente.");
        Evento evento = solicitud.getE();
        Conflicto conflicto = encontrarConflicto(evento);
        if (conflicto != null) {
            return ResultadoOperacion.error("No se puede aprobar: el ambiente «" + conflicto.ambiente
                    + "» se cruza con «" + conflicto.evento.getNombre() + "» el " + conflicto.fecha
                    + " (" + conflicto.horaInicio + "–" + conflicto.horaFin + ").");
        }
        eliminarSolicitud(idSolicitud);
        evento.setEstado("Programado");
        solicitud.setEstado("Aprobado");
        gestor.getProgramados().adiFinal(evento);
        gestor.getHistorial().adi(new Accion("Cambio a Programado", evento));
        reconstruirClasificacion();
        return ResultadoOperacion.exito("Solicitud aprobada y evento programado.");
    }

    public ResultadoOperacion rechazarSolicitud(int idSolicitud) {
        Solicitud solicitud = buscarSolicitud(idSolicitud);
        if (solicitud == null) return ResultadoOperacion.error("No se encontró la solicitud pendiente.");
        eliminarSolicitud(idSolicitud);
        solicitud.setEstado("Rechazado");
        gestor.getHistorial().adi(new Accion("Solicitud rechazada", solicitud.getE()));
        reconstruirClasificacion();
        return ResultadoOperacion.exito("Solicitud rechazada.");
    }

    public List<Evento> actualizarEstados(LocalDateTime ahora) {
        List<Evento> finalizados = new ArrayList<>();
        if (ahora == null) return finalizados;
        NodoEvent nodo = gestor.getProgramados().getE();
        while (nodo != null) {
            Evento evento = nodo.getEv();
            if (estado(evento, "Programado")) {
                LocalDateTime fin = obtenerFinEvento(evento);
                if (fin != null && !ahora.isBefore(fin)) {
                    evento.setEstado("Finalizado");
                    finalizados.add(evento);
                    gestor.getHistorial().adi(new Accion("Cambio a Finalizado", evento));
                }
            }
            nodo = nodo.getSig();
        }
        if (!finalizados.isEmpty()) reconstruirClasificacion();
        return finalizados;
    }

    public ResultadoOperacion cancelarEvento(int idEvento) {
        for (Evento evento : obtenerEventosEnAgenda()) {
            if (evento.getId() == idEvento && estado(evento, "Programado")) {
                evento.setEstado("Cancelado");
                gestor.getHistorial().adi(new Accion("Cancelación de evento", evento));
                reconstruirClasificacion();
                return ResultadoOperacion.exito("Evento cancelado; sus ambientes quedan disponibles para nuevas reservas.");
            }
        }
        return ResultadoOperacion.error("No se encontró un evento programado con ese identificador.");
    }

    public List<Ambiente> buscarAmbientes(int capacidadMinima, String... caracteristicas) {
        List<Ambiente> resultado = new ArrayList<>();
        if (capacidadMinima < 0) return resultado;
        String[] requisitos = caracteristicas == null ? new String[0] : caracteristicas;
        for (Ambiente ambiente : obtenerAmbientes()) {
            if (ambiente.getCapacidad() < capacidadMinima) continue;
            String descripcion = ambiente.getCaracteristicas() == null
                    ? "" : ambiente.getCaracteristicas().toLowerCase(Locale.ROOT);
            boolean coincide = true;
            for (String requisito : requisitos) {
                if (requisito != null && !requisito.trim().isEmpty()
                        && !descripcion.contains(requisito.trim().toLowerCase(Locale.ROOT))) {
                    coincide = false;
                    break;
                }
            }
            if (coincide) resultado.add(ambiente);
        }
        return resultado;
    }

    public int siguienteIdEvento() {
        int maximo = 0;
        for (Evento evento : obtenerTodosLosEventos()) {
            maximo = Math.max(maximo, evento.getId());
        }
        for (Accion accion : obtenerHistorialReciente()) {
            if (accion.getEvento() != null) maximo = Math.max(maximo, accion.getEvento().getId());
        }
        return maximo + 1;
    }

    public int contarEstado(String estado) {
        int total = 0;
        for (Evento evento : obtenerTodosLosEventos()) {
            if (estado(evento, estado)) total++;
        }
        return total;
    }

    private String validarEvento(Evento evento, String solicitante) {
        if (!ReglasEvento.camposCompletos(solicitante, evento.getNombre(), evento.getTipo(), evento.getDescripcion())) {
            return "Completa todos los campos obligatorios del evento y del solicitante.";
        }
        List<Actividad> actividades = actividades(evento);
        if (actividades.isEmpty()) return "Agrega al menos una actividad al evento.";
        for (Actividad actividad : actividades) {
            if (actividad == null || !ReglasEvento.camposCompletos(actividad.getNombre(), actividad.getDescripcion())) {
                return "Cada actividad debe tener nombre y descripción.";
            }
            if (actividad.getAmbiente() == null || actividad.getResponsable() == null) {
                return "Selecciona un ambiente y un responsable para cada actividad.";
            }
            try {
                LocalDate.parse(actividad.getHorario().getFecha(), FORMATO_FECHA);
                LocalTime inicio = LocalTime.parse(actividad.getHorario().getHoraInicio());
                LocalTime fin = LocalTime.parse(actividad.getHorario().getHoraFin());
                if (!ReglasEvento.horasValidas(inicio, fin)) {
                    return "La hora final de cada actividad debe ser posterior a la hora inicial.";
                }
            } catch (DateTimeParseException | NullPointerException ex) {
                return "Revisa la fecha (dd/MM/aaaa) y las horas (HH:mm) de las actividades.";
            }
        }
        return null;
    }

    private int colaMenosCargada() {
        Mc_ColaSSoli colas = gestor.getPendientes();
        int indice = -1;
        int menor = Integer.MAX_VALUE;
        for (int i = 0; i < colas.getN(); i++) {
            ColaSSoli cola = colas.getC()[i];
            if (cola != null && !cola.esLlena() && cola.nroElem() < menor) {
                indice = i;
                menor = cola.nroElem();
            }
        }
        return indice;
    }

    private Solicitud buscarSolicitud(int id) {
        for (Solicitud solicitud : obtenerSolicitudesPendientes()) {
            if (solicitud.getId() == id) return solicitud;
        }
        return null;
    }

    private void eliminarSolicitud(int id) {
        Mc_ColaSSoli colas = gestor.getPendientes();
        for (int i = 0; i < colas.getN(); i++) {
            ColaSSoli cola = colas.getC()[i];
            if (cola == null || cola.esVacia()) continue;
            int cantidad = cola.nroElem();
            List<Solicitud> conservar = new ArrayList<>();
            for (int j = 0; j < cantidad; j++) {
                Solicitud solicitud = cola.eli();
                if (solicitud != null && solicitud.getId() != id) conservar.add(solicitud);
            }
            for (Solicitud solicitud : conservar) cola.adi(solicitud);
        }
    }

    private Conflicto encontrarConflicto(Evento nuevo) {
        List<Actividad> nuevas = actividades(nuevo);
        for (int i = 0; i < nuevas.size(); i++) {
            for (int j = i + 1; j < nuevas.size(); j++) {
                if (actividadesSeCruzan(nuevas.get(i), nuevas.get(j))) {
                    return conflictoDe(nuevo, nuevas.get(i), nuevas.get(j));
                }
            }
        }
        for (Evento existente : obtenerEventosProgramados()) {
            for (Actividad actividadNueva : nuevas) {
                for (Actividad actividadExistente : actividades(existente)) {
                    if (actividadesSeCruzan(actividadNueva, actividadExistente)) {
                        return conflictoDe(existente, actividadNueva, actividadExistente);
                    }
                }
            }
        }
        return null;
    }

    private boolean actividadesSeCruzan(Actividad a, Actividad b) {
        if (a.getAmbiente() == null || b.getAmbiente() == null
                || a.getAmbiente().getId() != b.getAmbiente().getId()) return false;
        try {
            LocalDate fechaA = LocalDate.parse(a.getHorario().getFecha(), FORMATO_FECHA);
            LocalDate fechaB = LocalDate.parse(b.getHorario().getFecha(), FORMATO_FECHA);
            if (!fechaA.equals(fechaB)) return false;
            return ReglasEvento.seTraslapan(LocalTime.parse(a.getHorario().getHoraInicio()),
                    LocalTime.parse(a.getHorario().getHoraFin()),
                    LocalTime.parse(b.getHorario().getHoraInicio()),
                    LocalTime.parse(b.getHorario().getHoraFin()));
        } catch (DateTimeParseException | NullPointerException ex) {
            return false;
        }
    }

    private Conflicto conflictoDe(Evento evento, Actividad solicitada, Actividad existente) {
        return new Conflicto(evento, solicitada.getAmbiente().getNombre(),
                solicitada.getHorario().getFecha(), existente.getHorario().getHoraInicio(),
                existente.getHorario().getHoraFin());
    }

    private LocalDateTime obtenerFinEvento(Evento evento) {
        LocalDateTime masTarde = null;
        for (Actividad actividad : actividades(evento)) {
            try {
                LocalDate fecha = LocalDate.parse(actividad.getHorario().getFecha(), FORMATO_FECHA);
                LocalTime hora = LocalTime.parse(actividad.getHorario().getHoraFin());
                LocalDateTime fin = LocalDateTime.of(fecha, hora);
                if (masTarde == null || fin.isAfter(masTarde)) masTarde = fin;
            } catch (DateTimeParseException | NullPointerException ex) {
                // Una actividad inválida no debe finalizar automáticamente el evento.
                return null;
            }
        }
        return masTarde;
    }

    private List<Actividad> actividades(Evento evento) {
        List<Actividad> resultado = new ArrayList<>();
        if (evento == null || evento.getLA() == null) return resultado;
        NodoAct nodo = evento.getLA().getA();
        while (nodo != null) {
            resultado.add(nodo.getAc());
            nodo = nodo.getSig();
        }
        return resultado;
    }

    private void reconstruirClasificacion() {
        NodoTipo raiz = gestor.getTipos().getRaiz();
        limpiarClasificacion(raiz);
        for (Evento evento : obtenerTodosLosEventos()) {
            NodoTipo tipo = gestor.getTipos().buscar(raiz, evento.getTipo());
            if (tipo != null && tipo.getIzq() == null && tipo.getDer() == null) {
                tipo.getTipo().getLE().adiFinal(evento);
            }
        }
    }

    private void limpiarClasificacion(NodoTipo nodo) {
        if (nodo == null) return;
        nodo.getTipo().setLE(new LD_NormalEvent());
        limpiarClasificacion(nodo.getIzq());
        limpiarClasificacion(nodo.getDer());
    }

    private void agregarTiposHoja(NodoTipo nodo, List<String> tipos) {
        if (nodo == null) return;
        if (nodo.getIzq() == null && nodo.getDer() == null) tipos.add(nodo.getTipo().getNombre());
        agregarTiposHoja(nodo.getIzq(), tipos);
        agregarTiposHoja(nodo.getDer(), tipos);
    }

    private boolean estado(Evento evento, String nombre) {
        return evento != null && evento.getEstado() != null && evento.getEstado().equalsIgnoreCase(nombre);
    }

    private static final class Conflicto {
        private final Evento evento;
        private final String ambiente;
        private final String fecha;
        private final String horaInicio;
        private final String horaFin;

        private Conflicto(Evento evento, String ambiente, String fecha, String horaInicio, String horaFin) {
            this.evento = evento;
            this.ambiente = ambiente;
            this.fecha = fecha;
            this.horaInicio = horaInicio;
            this.horaFin = horaFin;
        }
    }
}
