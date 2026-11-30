package Implement;

import java.time.LocalDateTime;
import java.util.List;

public final class PruebaServicioGestorEventos {
    public static void main(String[] args) {
        testAprobacionBloqueadaPorConflicto();
        testAprobacionTrasLiberarAmbiente();
        testFinalizacionAutomaticaRegistraHistorial();
        testBusquedaCircularFiltraCapacidadYCaracteristicas();
        testIdentificadorNoSeReutilizaTrasRechazo();
        testDatosInicialesYFinalizacionVencida();
        testColeccionesDevuelvenResultadoSinPedirConsola();
        System.out.println("Pruebas de servicio de eventos: OK");
    }

    private static void testAprobacionBloqueadaPorConflicto() {
        GestorEventos gestor = gestorVacio();
        agregarProgramado(gestor, evento(1, "Conferencia existente", "05/12/2026", "09:00", "11:00", "Programado"));
        agregarPendiente(gestor, evento(2, "Conferencia nueva", "05/12/2026", "10:00", "12:00", "Pendiente"));

        ResultadoOperacion resultado = new ServicioGestorEventos(gestor).aprobarSolicitud(2);

        assert !resultado.isExitoso();
        assert resultado.getMensaje().contains("Conferencia existente");
        assert contarSolicitudes(gestor) == 1;
        assert "Pendiente".equals(eventoPendiente(gestor, 2).getEstado());
    }

    private static void testAprobacionTrasLiberarAmbiente() {
        GestorEventos gestor = gestorVacio();
        agregarProgramado(gestor, evento(1, "Evento cancelado", "05/12/2026", "09:00", "11:00", "Programado"));
        ServicioGestorEventos servicio = new ServicioGestorEventos(gestor);
        assert servicio.cancelarEvento(1).isExitoso();
        agregarPendiente(gestor, evento(2, "Evento nuevo", "05/12/2026", "09:30", "10:30", "Pendiente"));

        ResultadoOperacion resultado = servicio.aprobarSolicitud(2);

        assert resultado.isExitoso() : resultado.getMensaje();
        assert "Programado".equals(eventoProgramado(gestor, 2).getEstado());
        assert contarSolicitudes(gestor) == 0;
    }

    private static void testFinalizacionAutomaticaRegistraHistorial() {
        GestorEventos gestor = gestorVacio();
        Evento vencido = evento(1, "Evento vencido", "05/12/2026", "09:00", "10:00", "Programado");
        Actividad primera = vencido.getLA().getA().getAc();
        vencido.getLA().adiFinal(new Actividad("Cierre", "Última actividad", "05/12/2026", "11:00", "12:00",
                primera.getAmbiente(), primera.getResponsable()));
        agregarProgramado(gestor, vencido);
        ServicioGestorEventos servicio = new ServicioGestorEventos(gestor);

        List<Evento> antesDelFin = servicio.actualizarEstados(LocalDateTime.of(2026, 12, 5, 10, 30));
        assert antesDelFin.isEmpty();
        assert "Programado".equals(vencido.getEstado());
        List<Evento> finalizados = servicio.actualizarEstados(LocalDateTime.of(2026, 12, 5, 12, 0));

        assert finalizados.size() == 1;
        assert "Finalizado".equals(finalizados.get(0).getEstado());
        assert servicio.obtenerHistorialReciente().get(0).getTipo().contains("Finalizado");
    }

    private static void testBusquedaCircularFiltraCapacidadYCaracteristicas() {
        GestorEventos gestor = new GestorEventos();
        gestor.getAmbientes().adiFinal(new Ambiente(2, "Auditorio", 300, "Proyector, sonido"));
        gestor.getAmbientes().adiFinal(new Ambiente(3, "Sala", 100, "Mesas"));

        List<Ambiente> resultado = new ServicioGestorEventos(gestor).buscarAmbientes(200, "proyector", "SONIDO");

        assert resultado.size() == 1;
        assert "Auditorio".equals(resultado.get(0).getNombre());
    }

    private static void testIdentificadorNoSeReutilizaTrasRechazo() {
        GestorEventos gestor = gestorVacio();
        Evento rechazado = evento(7, "Evento rechazado", "05/12/2026", "13:00", "14:00", "Pendiente");
        gestor.getHistorial().adi(new Accion("Solicitud rechazada", rechazado));

        assert new ServicioGestorEventos(gestor).siguienteIdEvento() == 8;
    }

    private static void testDatosInicialesYFinalizacionVencida() {
        ServicioGestorEventos servicio = new ServicioGestorEventos(DatosIniciales.crearGestor());
        assert servicio.obtenerAmbientes().size() == 3;
        assert servicio.obtenerResponsables().size() == 3;
        assert servicio.obtenerSolicitudesPendientes().size() == 2;
        assert servicio.siguienteIdEvento() == 6;

        List<Evento> finalizados = servicio.actualizarEstados(LocalDateTime.of(2026, 11, 30, 12, 0));

        assert finalizados.size() == 1;
        assert "Finalizado".equals(finalizados.get(0).getEstado());
        assert servicio.contarEstado("Programado") == 2;
    }

    private static void testColeccionesDevuelvenResultadoSinPedirConsola() {
        ColaSSoli cola = new ColaSSoli(3);
        assert cola.adi(new Solicitud());
        assert cola.adi(new Solicitud());
        assert !cola.adi(new Solicitud());

        PilaAcc pila = new PilaAcc(1);
        assert pila.adi(new Accion("Prueba", new Evento()));
        assert !pila.adi(new Accion("Extra", new Evento()));
    }

    private static GestorEventos gestorVacio() {
        GestorEventos gestor = new GestorEventos();
        gestor.getPendientes().llenar(1);
        gestor.getAmbientes().adiFinal(new Ambiente(1, "Salon", 500, "Proyector y sonido"));
        gestor.getResponsables().adiFinal(new Responsable("1", "Responsable", "70000000", "Coordinador"));
        return gestor;
    }

    private static Evento evento(int id, String nombre, String fecha, String inicio, String fin, String estado) {
        GestorEventos temporal = gestorVacio();
        Ambiente ambiente = temporal.getAmbientes().getA().getAm();
        Responsable responsable = temporal.getResponsables().getR().getRe();
        Evento evento = new Evento(id, nombre, "Academico", "Prueba", estado);
        evento.getLA().adiFinal(new Actividad("Actividad", "Detalle", fecha, inicio, fin, ambiente, responsable));
        return evento;
    }

    private static void agregarProgramado(GestorEventos gestor, Evento evento) {
        gestor.getProgramados().adiFinal(evento);
    }

    private static void agregarPendiente(GestorEventos gestor, Evento evento) {
        gestor.getPendientes().adicionar(0, new Solicitud(evento.getId(), "01/12/2026", "Solicitante", evento, "Pendiente"));
    }

    private static int contarSolicitudes(GestorEventos gestor) {
        int total = 0;
        for (int i = 0; i < gestor.getPendientes().getN(); i++) total += gestor.getPendientes().nroElem(i);
        return total;
    }

    private static Evento eventoPendiente(GestorEventos gestor, int id) {
        for (Solicitud solicitud : new ServicioGestorEventos(gestor).obtenerSolicitudesPendientes()) {
            if (solicitud.getId() == id) return solicitud.getE();
        }
        return null;
    }

    private static Evento eventoProgramado(GestorEventos gestor, int id) {
        NodoEvent nodo = gestor.getProgramados().getE();
        while (nodo != null) {
            if (nodo.getEv().getId() == id) return nodo.getEv();
            nodo = nodo.getSig();
        }
        return null;
    }
}
