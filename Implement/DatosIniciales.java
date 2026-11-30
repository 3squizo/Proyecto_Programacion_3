package Implement;

/** Datos demostrativos usados al iniciar la aplicación de escritorio. */
public final class DatosIniciales {
    private DatosIniciales() {
    }

    public static GestorEventos crearGestor() {
        GestorEventos gestor = new GestorEventos();

        Responsable coordinador = new Responsable("1234567", "Carlos Pérez", "70011111", "Coordinador");
        Responsable organizadora = new Responsable("7654321", "María López", "70022222", "Organizadora");
        Responsable tecnico = new Responsable("4567890", "Juan Flores", "70033333", "Técnico");
        gestor.getResponsables().adiFinal(coordinador);
        gestor.getResponsables().adiFinal(organizadora);
        gestor.getResponsables().adiFinal(tecnico);

        Ambiente salon = new Ambiente(1, "Salón Principal", 500, "Proyector, escenario y sonido");
        Ambiente auditorio = new Ambiente(2, "Auditorio", 300, "Pantalla y sistema de audio");
        Ambiente sala = new Ambiente(3, "Sala de Conferencias", 100, "Mesas y sillas");
        gestor.getAmbientes().adiFinal(salon);
        gestor.getAmbientes().adiFinal(auditorio);
        gestor.getAmbientes().adiFinal(sala);

        Evento congreso = new Evento(1, "Congreso de Informática", "Academico",
                "Congreso universitario de tecnología", "Programado");
        congreso.getLA().adiFinal(new Actividad("Inauguración", "Acto de apertura", "05/12/2026",
                "08:00", "10:00", salon, coordinador));
        congreso.getLA().adiFinal(new Actividad("Conferencia", "Exposición principal", "05/12/2026",
                "10:30", "12:00", auditorio, organizadora));
        gestor.getProgramados().adiFinal(congreso);

        Evento feria = new Evento(2, "Feria Empresarial", "Comercial",
                "Exposición de empresas locales", "Programado");
        feria.getLA().adiFinal(new Actividad("Ronda de negocios", "Encuentros empresariales", "06/12/2026",
                "14:00", "16:00", sala, tecnico));
        gestor.getProgramados().adiFinal(feria);

        Evento seminario = new Evento(3, "Seminario de Seguridad", "Academico",
                "Seminario sobre seguridad de la información", "Programado");
        seminario.getLA().adiFinal(new Actividad("Charla principal", "Casos y recomendaciones", "10/11/2026",
                "09:00", "11:00", auditorio, coordinador));
        gestor.getProgramados().adiFinal(seminario);

        Evento festival = new Evento(4, "Festival Cultural", "Cultural",
                "Presentaciones y feria cultural", "Pendiente");
        festival.getLA().adiFinal(new Actividad("Muestra artística", "Presentación folklórica", "12/12/2026",
                "18:00", "20:00", salon, organizadora));
        festival.getLA().adiFinal(new Actividad("Feria de artesanías", "Exposición cultural", "13/12/2026",
                "10:00", "13:00", sala, tecnico));

        Evento jornada = new Evento(5, "Jornada Deportiva", "Deportivo",
                "Campeonato interfacultades", "Pendiente");
        jornada.getLA().adiFinal(new Actividad("Partidos de la jornada", "Campeonato de futsal", "05/12/2026",
                "09:00", "11:00", salon, tecnico));

        gestor.getPendientes().llenar(2);
        gestor.getPendientes().adicionar(0,
                new Solicitud(4, "28/11/2026", "Centro Cultural", festival, "Pendiente"));
        gestor.getPendientes().adicionar(1,
                new Solicitud(5, "29/11/2026", "Federación Deportiva", jornada, "Pendiente"));

        NodoTipo raiz = new NodoTipo(new TipoEvento("Eventos"));
        NodoTipo institucional = new NodoTipo(new TipoEvento("Institucional"));
        NodoTipo comunitario = new NodoTipo(new TipoEvento("Comunitario"));
        institucional.setIzq(new NodoTipo(new TipoEvento("Academico")));
        institucional.setDer(new NodoTipo(new TipoEvento("Comercial")));
        comunitario.setIzq(new NodoTipo(new TipoEvento("Cultural")));
        comunitario.setDer(new NodoTipo(new TipoEvento("Deportivo")));
        raiz.setIzq(institucional);
        raiz.setDer(comunitario);
        gestor.getTipos().setRaiz(raiz);

        gestor.getHistorial().adi(new Accion("Registro de evento", congreso));
        gestor.getHistorial().adi(new Accion("Programación de evento", congreso));
        gestor.getHistorial().adi(new Accion("Registro de evento", feria));
        gestor.getHistorial().adi(new Accion("Programación de evento", feria));
        gestor.getHistorial().adi(new Accion("Registro de solicitud", festival));
        gestor.getHistorial().adi(new Accion("Registro de solicitud", jornada));

        return gestor;
    }
}
