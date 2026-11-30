package Implement;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;

@SuppressWarnings("serial")
public final class VentanaPrincipal extends JFrame {
    private static final Color MOONLIGHT = new Color(0xF0ECDD);
    private static final Color FROST_BLUE = new Color(0x8BA3C5);
    private static final Color STEEL = new Color(0x495B7D);
    private static final Color STORM = new Color(0x23354D);
    private static final Color OXFORD_BLUE = new Color(0x02122F);
    private static final Color WHITE = Color.WHITE;
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu");

    private final ServicioGestorEventos servicio;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final List<Actividad> actividadesNuevas = new ArrayList<>();
    private final List<JButton> botonesMenu = new ArrayList<>();

    private DefaultTableModel inicioModel;
    private DefaultTableModel pendientesModel;
    private DefaultTableModel actividadesModel;
    private DefaultTableModel programacionModel;
    private DefaultTableModel ambientesModel;
    private DefaultTableModel tipoEventosModel;
    private DefaultTableModel historialModel;
    private JTable inicioTable;
    private JTable pendientesTable;
    private JTable actividadesNuevaTable;
    private JTable programacionTable;
    private JTable ambientesTable;
    private JTable tipoEventosTable;
    private JTable historialTable;
    private JTextArea detalleSolicitud;
    private JLabel[] metricValues;
    private JLabel programacionDetalle;
    private JButton anteriorButton;
    private JButton siguienteButton;
    private JSpinner capacidadMinima;
    private JTextField caracteristicasFiltro;
    private JComboBox<String> tipoEventoCombo;
    private JTextField solicitanteField;
    private JTextField nombreEventoField;
    private JTextField descripcionEventoField;
    private JTree arbolTipos;
    private JLabel tipoSeleccionado;
    private int indiceProgramacion;

    public VentanaPrincipal(ServicioGestorEventos servicio) {
        super("Centro de Convenciones | Gestor de eventos");
        this.servicio = servicio;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 720));
        setSize(1440, 900);
        setLocationRelativeTo(null);
        getContentPane().setBackground(MOONLIGHT);
        construirInterfaz();
        refrescarTodo();
        mostrarPagina("Inicio");
        new javax.swing.Timer(30_000, e -> refrescarTodo()).start();
    }

    private void construirInterfaz() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(MOONLIGHT);
        raiz.add(crearMenuLateral(), BorderLayout.WEST);
        cards.setBackground(MOONLIGHT);
        cards.add(crearPaginaInicio(), "Inicio");
        cards.add(crearPaginaNuevaSolicitud(), "Nueva solicitud");
        cards.add(crearPaginaPendientes(), "Pendientes");
        cards.add(crearPaginaProgramacion(), "Programación");
        cards.add(crearPaginaAmbientes(), "Ambientes");
        cards.add(crearPaginaTipos(), "Por tipo");
        cards.add(crearPaginaHistorial(), "Historial");
        raiz.add(cards, BorderLayout.CENTER);
        setContentPane(raiz);
    }

    private JPanel crearMenuLateral() {
        JPanel menu = new JPanel(new BorderLayout());
        menu.setPreferredSize(new Dimension(248, 0));
        menu.setBackground(STORM);
        menu.setBorder(new EmptyBorder(22, 15, 18, 15));

        JPanel marca = new JPanel(new BorderLayout(10, 0));
        marca.setOpaque(false);
        JLabel monograma = new JLabel("CC", SwingConstants.CENTER);
        monograma.setOpaque(true);
        monograma.setBackground(FROST_BLUE);
        monograma.setForeground(OXFORD_BLUE);
        monograma.setFont(new Font("SansSerif", Font.BOLD, 20));
        monograma.setPreferredSize(new Dimension(48, 48));
        monograma.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 70)));
        JPanel marcaTexto = new JPanel(new GridLayout(2, 1));
        marcaTexto.setOpaque(false);
        JLabel titulo = new JLabel("CENTRO DE CONVENCIONES");
        titulo.setForeground(WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 12));
        JLabel subtitulo = new JLabel("Gestor de eventos");
        subtitulo.setForeground(new Color(206, 216, 232));
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        marcaTexto.add(titulo);
        marcaTexto.add(subtitulo);
        marca.add(monograma, BorderLayout.WEST);
        marca.add(marcaTexto, BorderLayout.CENTER);
        menu.add(marca, BorderLayout.NORTH);

        JPanel enlaces = new JPanel(new GridLayout(0, 1, 0, 7));
        enlaces.setOpaque(false);
        enlaces.setBorder(new EmptyBorder(34, 0, 0, 0));
        String[] opciones = {"Inicio", "Nueva solicitud", "Pendientes", "Programación", "Ambientes", "Por tipo", "Historial"};
        String[] iconos = {"⌂", "+", "◷", "▦", "▤", "⌘", "↶"};
        for (int i = 0; i < opciones.length; i++) {
            JButton boton = botonMenu(iconos[i] + "   " + opciones[i], opciones[i]);
            botonesMenu.add(boton);
            enlaces.add(boton);
        }
        menu.add(enlaces, BorderLayout.CENTER);

        JLabel pie = new JLabel("PROGRAMACIÓN III", SwingConstants.CENTER);
        pie.setForeground(new Color(175, 191, 214));
        pie.setFont(new Font("SansSerif", Font.BOLD, 10));
        pie.setBorder(new EmptyBorder(16, 0, 0, 0));
        menu.add(pie, BorderLayout.SOUTH);
        return menu;
    }

    private JButton botonMenu(String texto, String pagina) {
        JButton boton = new JButton(texto);
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setForeground(WHITE);
        boton.setBackground(STORM);
        boton.setFont(new Font("SansSerif", Font.PLAIN, 14));
        boton.setFocusPainted(false);
        boton.setBorder(new EmptyBorder(13, 13, 13, 8));
        boton.setOpaque(true);
        boton.addActionListener(e -> mostrarPagina(pagina));
        return boton;
    }

    private void mostrarPagina(String pagina) {
        cardLayout.show(cards, pagina);
        for (JButton boton : botonesMenu) {
            boolean activo = boton.getText().endsWith(pagina);
            boton.setBackground(activo ? STEEL : STORM);
            boton.setForeground(WHITE);
        }
        if ("Programación".equals(pagina)) refrescarProgramacion();
        if ("Por tipo".equals(pagina)) refrescarArbolTipos();
    }

    private JPanel pagina(String titulo, String descripcion, Component contenido) {
        JPanel pagina = new JPanel(new BorderLayout(0, 18));
        pagina.setBackground(MOONLIGHT);
        pagina.setBorder(new EmptyBorder(30, 34, 30, 34));
        JPanel encabezado = new JPanel(new GridLayout(2, 1, 0, 5));
        encabezado.setOpaque(false);
        JLabel h1 = new JLabel(titulo);
        h1.setFont(new Font("SansSerif", Font.BOLD, 28));
        h1.setForeground(OXFORD_BLUE);
        JLabel h2 = new JLabel(descripcion);
        h2.setFont(new Font("SansSerif", Font.PLAIN, 14));
        h2.setForeground(STEEL);
        encabezado.add(h1);
        encabezado.add(h2);
        pagina.add(encabezado, BorderLayout.NORTH);
        pagina.add(contenido, BorderLayout.CENTER);
        return pagina;
    }

    private JPanel panelBlanco(String titulo) {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 227, 232)), new EmptyBorder(18, 20, 18, 20)));
        if (titulo != null && !titulo.isBlank()) {
            JLabel encabezado = new JLabel(titulo);
            encabezado.setFont(new Font("SansSerif", Font.BOLD, 16));
            encabezado.setForeground(OXFORD_BLUE);
            panel.add(encabezado, BorderLayout.NORTH);
        }
        return panel;
    }

    private JPanel crearPaginaInicio() {
        JPanel cuerpo = new JPanel(new BorderLayout(0, 18));
        cuerpo.setOpaque(false);
        JPanel metricas = new JPanel(new GridLayout(1, 3, 14, 0));
        metricas.setOpaque(false);
        metricValues = new JLabel[3];
        metricas.add(tarjetaMetrica("Solicitudes pendientes", "0", new Color(0xF2D675), 0));
        metricas.add(tarjetaMetrica("Eventos programados", "0", new Color(0x88B89A), 1));
        metricas.add(tarjetaMetrica("Eventos finalizados", "0", new Color(0xBFC5CD), 2));
        cuerpo.add(metricas, BorderLayout.NORTH);

        JPanel tablaPanel = panelBlanco("Actividad reciente");
        inicioModel = modelo("ID", "Evento", "Tipo", "Estado");
        inicioTable = tabla(inicioModel);
        inicioTable.getColumnModel().getColumn(3).setCellRenderer(new RenderizadorEstado());
        tablaPanel.add(new JScrollPane(inicioTable), BorderLayout.CENTER);
        cuerpo.add(tablaPanel, BorderLayout.CENTER);
        return pagina("Inicio", "Resumen del centro y estado actual de los eventos.", cuerpo);
    }

    private JPanel tarjetaMetrica(String titulo, String valor, Color color, int indice) {
        JPanel panel = new JPanel(new BorderLayout(0, 9));
        panel.setBackground(color);
        panel.setBorder(new EmptyBorder(19, 20, 17, 20));
        JLabel etiqueta = new JLabel(titulo);
        etiqueta.setForeground(OXFORD_BLUE);
        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 13));
        JLabel numero = new JLabel(valor);
        numero.setForeground(OXFORD_BLUE);
        numero.setFont(new Font("SansSerif", Font.BOLD, 30));
        metricValues[indice] = numero;
        panel.add(etiqueta, BorderLayout.NORTH);
        panel.add(numero, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPaginaNuevaSolicitud() {
        JPanel cuerpo = new JPanel(new BorderLayout(0, 14));
        cuerpo.setOpaque(false);
        JPanel formulario = panelBlanco("Datos del evento");
        JPanel campos = new JPanel(new GridLayout(0, 2, 12, 10));
        campos.setOpaque(false);
        solicitanteField = campo("Nombre de quien solicita");
        nombreEventoField = campo("Nombre del evento");
        tipoEventoCombo = new JComboBox<>(servicio.obtenerTipos().toArray(new String[0]));
        estiloCombo(tipoEventoCombo);
        descripcionEventoField = campo("Descripción y características");
        campos.add(etiquetaCampo("Solicitante"));
        campos.add(solicitanteField);
        campos.add(etiquetaCampo("Nombre del evento"));
        campos.add(nombreEventoField);
        campos.add(etiquetaCampo("Tipo de evento"));
        campos.add(tipoEventoCombo);
        campos.add(etiquetaCampo("Descripción"));
        campos.add(descripcionEventoField);
        formulario.add(campos, BorderLayout.CENTER);

        JPanel actividadesPanel = panelBlanco("Actividades del evento");
        actividadesModel = modelo("Actividad", "Fecha", "Horario", "Ambiente", "Responsable");
        actividadesNuevaTable = tabla(actividadesModel);
        actividadesPanel.add(new JScrollPane(actividadesNuevaTable), BorderLayout.CENTER);
        JPanel botonesAct = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botonesAct.setOpaque(false);
        botonesAct.add(botonSecundario("+ Agregar actividad", e -> dialogoActividad()));
        botonesAct.add(botonSecundario("Quitar seleccionada", e -> quitarActividadNueva()));
        actividadesPanel.add(botonesAct, BorderLayout.SOUTH);

        JPanel centro = new JPanel(new GridLayout(2, 1, 0, 14));
        centro.setOpaque(false);
        centro.add(formulario);
        centro.add(actividadesPanel);
        cuerpo.add(centro, BorderLayout.CENTER);
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pie.setOpaque(false);
        pie.add(botonPrincipal("Registrar solicitud", e -> registrarNuevaSolicitud()));
        cuerpo.add(pie, BorderLayout.SOUTH);
        return pagina("Nueva solicitud", "Registra un evento y sus actividades antes de enviarlo a revisión.", cuerpo);
    }

    private JPanel crearPaginaPendientes() {
        JPanel cuerpo = new JPanel(new BorderLayout(0, 14));
        cuerpo.setOpaque(false);
        JPanel panel = panelBlanco("Solicitudes en orden de llegada");
        pendientesModel = modelo("ID", "Fecha", "Solicitante", "Evento", "Tipo", "Estado");
        pendientesTable = tabla(pendientesModel);
        pendientesTable.getColumnModel().getColumn(5).setCellRenderer(new RenderizadorEstado());
        pendientesTable.getSelectionModel().addListSelectionListener(this::seleccionarSolicitud);
        panel.add(new JScrollPane(pendientesTable), BorderLayout.CENTER);

        JPanel abajo = new JPanel(new BorderLayout(12, 0));
        abajo.setOpaque(false);
        detalleSolicitud = new JTextArea(4, 30);
        detalleSolicitud.setEditable(false);
        detalleSolicitud.setLineWrap(true);
        detalleSolicitud.setWrapStyleWord(true);
        detalleSolicitud.setFont(new Font("SansSerif", Font.PLAIN, 13));
        detalleSolicitud.setForeground(OXFORD_BLUE);
        detalleSolicitud.setBackground(WHITE);
        detalleSolicitud.setBorder(new EmptyBorder(10, 10, 10, 10));
        abajo.add(new JScrollPane(detalleSolicitud), BorderLayout.CENTER);
        JPanel acciones = new JPanel(new GridLayout(2, 1, 0, 8));
        acciones.setOpaque(false);
        acciones.add(botonPrincipal("Aprobar", e -> aprobarSeleccionada()));
        acciones.add(botonSecundario("Rechazar", e -> rechazarSeleccionada()));
        abajo.add(acciones, BorderLayout.EAST);
        panel.add(abajo, BorderLayout.SOUTH);
        cuerpo.add(panel, BorderLayout.CENTER);
        return pagina("Pendientes", "Revisa las solicitudes por orden de llegada y valida los conflictos antes de aprobar.", cuerpo);
    }

    private JPanel crearPaginaProgramacion() {
        JPanel cuerpo = new JPanel(new BorderLayout(0, 14));
        cuerpo.setOpaque(false);
        JPanel detalle = panelBlanco("Evento seleccionado");
        programacionDetalle = new JLabel("No hay eventos programados.");
        programacionDetalle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        programacionDetalle.setForeground(OXFORD_BLUE);
        detalle.add(programacionDetalle, BorderLayout.CENTER);
        programacionModel = modelo("Actividad", "Descripción", "Fecha", "Inicio", "Fin", "Ambiente", "Responsable");
        programacionTable = tabla(programacionModel);
        detalle.add(new JScrollPane(programacionTable), BorderLayout.SOUTH);
        JPanel navegacion = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        navegacion.setOpaque(false);
        anteriorButton = botonSecundario("◀ Anterior", e -> moverProgramacion(-1));
        siguienteButton = botonSecundario("Siguiente ▶", e -> moverProgramacion(1));
        JButton cancelar = botonPeligro("Cancelar evento", e -> cancelarEventoSeleccionado());
        navegacion.add(anteriorButton);
        navegacion.add(siguienteButton);
        navegacion.add(cancelar);
        cuerpo.add(detalle, BorderLayout.CENTER);
        cuerpo.add(navegacion, BorderLayout.SOUTH);
        return pagina("Programación", "Consulta los eventos aprobados y navega por sus actividades.", cuerpo);
    }

    private JPanel crearPaginaAmbientes() {
        JPanel cuerpo = new JPanel(new BorderLayout(0, 14));
        cuerpo.setOpaque(false);
        JPanel panel = panelBlanco("Disponibilidad de ambientes");
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filtros.setOpaque(false);
        capacidadMinima = new JSpinner(new SpinnerNumberModel(0, 0, 100000, 10));
        capacidadMinima.setPreferredSize(new Dimension(110, 34));
        caracteristicasFiltro = new JTextField(24);
        estiloCampo(caracteristicasFiltro);
        filtros.add(etiquetaCampo("Capacidad mínima"));
        filtros.add(capacidadMinima);
        filtros.add(etiquetaCampo("Características (separadas por coma)"));
        filtros.add(caracteristicasFiltro);
        filtros.add(botonPrincipal("Buscar", e -> buscarAmbientes()));
        panel.add(filtros, BorderLayout.NORTH);
        ambientesModel = modelo("ID", "Ambiente", "Capacidad", "Características");
        ambientesTable = tabla(ambientesModel);
        panel.add(new JScrollPane(ambientesTable), BorderLayout.CENTER);
        cuerpo.add(panel, BorderLayout.CENTER);
        return pagina("Ambientes", "Filtra la lista circular por capacidad y equipos requeridos.", cuerpo);
    }

    private JPanel crearPaginaTipos() {
        JPanel cuerpo = new JPanel(new BorderLayout(12, 0));
        cuerpo.setOpaque(false);
        JPanel panelArbol = panelBlanco("Categorías de eventos");
        arbolTipos = new JTree(new DefaultMutableTreeNode("Eventos"));
        arbolTipos.setBackground(WHITE);
        arbolTipos.setFont(new Font("SansSerif", Font.PLAIN, 13));
        arbolTipos.addTreeSelectionListener(e -> seleccionarTipo());
        panelArbol.add(new JScrollPane(arbolTipos), BorderLayout.CENTER);
        panelArbol.setPreferredSize(new Dimension(280, 400));

        JPanel panelEventos = panelBlanco("Eventos de la categoría");
        tipoSeleccionado = new JLabel("Selecciona un tipo en el árbol.");
        tipoSeleccionado.setForeground(STEEL);
        tipoSeleccionado.setFont(new Font("SansSerif", Font.BOLD, 14));
        panelEventos.add(tipoSeleccionado, BorderLayout.NORTH);
        tipoEventosModel = modelo("ID", "Evento", "Tipo", "Estado");
        tipoEventosTable = tabla(tipoEventosModel);
        tipoEventosTable.getColumnModel().getColumn(3).setCellRenderer(new RenderizadorEstado());
        panelEventos.add(new JScrollPane(tipoEventosTable), BorderLayout.CENTER);
        cuerpo.add(panelArbol, BorderLayout.WEST);
        cuerpo.add(panelEventos, BorderLayout.CENTER);
        return pagina("Por tipo", "Explora las categorías del árbol y consulta sus eventos.", cuerpo);
    }

    private JPanel crearPaginaHistorial() {
        JPanel cuerpo = new JPanel(new BorderLayout());
        cuerpo.setOpaque(false);
        JPanel panel = panelBlanco("Acciones recientes (más reciente primero)");
        historialModel = modelo("Orden", "Acción", "Evento", "Estado actual");
        historialTable = tabla(historialModel);
        historialTable.getColumnModel().getColumn(3).setCellRenderer(new RenderizadorEstado());
        panel.add(new JScrollPane(historialTable), BorderLayout.CENTER);
        cuerpo.add(panel, BorderLayout.CENTER);
        return pagina("Historial", "Consulta los cambios de estado, aprobaciones y cancelaciones.", cuerpo);
    }

    private JTextField campo(String nombre) {
        JTextField campo = new JTextField();
        campo.setToolTipText(nombre);
        estiloCampo(campo);
        return campo;
    }

    private JLabel etiquetaCampo(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setForeground(OXFORD_BLUE);
        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 12));
        return etiqueta;
    }

    private void estiloCampo(JTextField campo) {
        campo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        campo.setForeground(OXFORD_BLUE);
        campo.setBackground(WHITE);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(205, 211, 221)), new EmptyBorder(7, 9, 7, 9)));
        campo.setPreferredSize(new Dimension(220, 36));
    }

    private void estiloCombo(JComboBox<?> combo) {
        combo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        combo.setBackground(WHITE);
        combo.setForeground(OXFORD_BLUE);
        combo.setPreferredSize(new Dimension(220, 36));
    }

    private DefaultTableModel modelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    private JTable tabla(DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(32);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabla.setForeground(OXFORD_BLUE);
        tabla.setBackground(WHITE);
        tabla.setGridColor(new Color(230, 232, 236));
        tabla.setSelectionBackground(new Color(0xDCE5F1));
        tabla.setSelectionForeground(OXFORD_BLUE);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setBackground(STORM);
        tabla.getTableHeader().setForeground(WHITE);
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tabla.getTableHeader().setPreferredSize(new Dimension(0, 36));
        tabla.setDefaultEditor(Object.class, new DefaultCellEditor(new JTextField()) {
            @Override public boolean isCellEditable(java.util.EventObject event) { return false; }
        });
        return tabla;
    }

    private JButton botonPrincipal(String texto, java.awt.event.ActionListener accion) {
        return boton(texto, STEEL, WHITE, accion);
    }

    private JButton botonSecundario(String texto, java.awt.event.ActionListener accion) {
        return boton(texto, FROST_BLUE, OXFORD_BLUE, accion);
    }

    private JButton botonPeligro(String texto, java.awt.event.ActionListener accion) {
        return boton(texto, new Color(0xA95056), WHITE, accion);
    }

    private JButton boton(String texto, Color fondo, Color frente, java.awt.event.ActionListener accion) {
        JButton boton = new JButton(texto);
        boton.setBackground(fondo);
        boton.setForeground(frente);
        boton.setFont(new Font("SansSerif", Font.BOLD, 12));
        boton.setFocusPainted(false);
        boton.setBorder(new EmptyBorder(10, 15, 10, 15));
        boton.addActionListener(accion);
        return boton;
    }

    private void refrescarTodo() {
        servicio.actualizarEstados(java.time.LocalDateTime.now());
        refrescarInicio();
        refrescarPendientes();
        refrescarActividadesNueva();
        refrescarProgramacion();
        refrescarAmbientes();
        refrescarArbolTipos();
        refrescarHistorial();
    }

    private void refrescarInicio() {
        metricValues[0].setText(String.valueOf(servicio.contarEstado("Pendiente")));
        metricValues[1].setText(String.valueOf(servicio.contarEstado("Programado")));
        metricValues[2].setText(String.valueOf(servicio.contarEstado("Finalizado")));
        limpiar(inicioModel);
        List<Evento> eventos = servicio.obtenerTodosLosEventos();
        for (Evento evento : eventos) {
            inicioModel.addRow(new Object[]{evento.getId(), evento.getNombre(), evento.getTipo(), evento.getEstado()});
        }
    }

    private void refrescarPendientes() {
        limpiar(pendientesModel);
        for (Solicitud solicitud : servicio.obtenerSolicitudesPendientes()) {
            Evento evento = solicitud.getE();
            pendientesModel.addRow(new Object[]{solicitud.getId(), solicitud.getFechaSolicitud(),
                solicitud.getSolicitante(), evento.getNombre(), evento.getTipo(), evento.getEstado()});
        }
        detalleSolicitud.setText("Selecciona una solicitud para ver el detalle de su evento y actividades.");
    }

    private void refrescarActividadesNueva() {
        if (actividadesModel == null) return;
        limpiar(actividadesModel);
        for (Actividad actividad : actividadesNuevas) {
            Horario horario = actividad.getHorario();
            actividadesModel.addRow(new Object[]{actividad.getNombre(), horario.getFecha(),
                horario.getHoraInicio() + "–" + horario.getHoraFin(), actividad.getAmbiente().getNombre(),
                actividad.getResponsable().getNombre()});
        }
    }

    private void refrescarProgramacion() {
        if (programacionModel == null) return;
        List<Evento> eventos = servicio.obtenerEventosProgramados();
        if (eventos.isEmpty()) {
            indiceProgramacion = 0;
            programacionDetalle.setText("No hay eventos programados actualmente.");
            anteriorButton.setEnabled(false);
            siguienteButton.setEnabled(false);
            limpiar(programacionModel);
            return;
        }
        indiceProgramacion = Math.max(0, Math.min(indiceProgramacion, eventos.size() - 1));
        Evento evento = eventos.get(indiceProgramacion);
        programacionDetalle.setText("<html><b>" + escapar(evento.getNombre()) + "</b> &nbsp; · &nbsp; Tipo: "
                + escapar(evento.getTipo()) + " &nbsp; · &nbsp; Estado: <b>Programado</b> &nbsp; · &nbsp; "
                + escapar(evento.getDescripcion()) + "</html>");
        anteriorButton.setEnabled(indiceProgramacion > 0);
        siguienteButton.setEnabled(indiceProgramacion < eventos.size() - 1);
        limpiar(programacionModel);
        for (Actividad actividad : actividadesDe(evento)) {
            Horario horario = actividad.getHorario();
            programacionModel.addRow(new Object[]{actividad.getNombre(), actividad.getDescripcion(), horario.getFecha(),
                horario.getHoraInicio(), horario.getHoraFin(), actividad.getAmbiente().getNombre(),
                actividad.getResponsable().getNombre()});
        }
    }

    private void refrescarAmbientes() {
        if (ambientesModel == null) return;
        limpiar(ambientesModel);
        for (Ambiente ambiente : servicio.obtenerAmbientes()) {
            ambientesModel.addRow(new Object[]{ambiente.getId(), ambiente.getNombre(), ambiente.getCapacidad(), ambiente.getCaracteristicas()});
        }
    }

    private void refrescarArbolTipos() {
        if (arbolTipos == null) return;
        NodoTipo raiz = servicio.getGestor().getTipos().getRaiz();
        DefaultMutableTreeNode nodoRaiz = raiz == null
                ? new DefaultMutableTreeNode("Eventos") : crearNodoTipo(raiz);
        arbolTipos.setModel(new DefaultTreeModel(nodoRaiz));
        for (int i = 0; i < arbolTipos.getRowCount(); i++) arbolTipos.expandRow(i);
    }

    private DefaultMutableTreeNode crearNodoTipo(NodoTipo nodo) {
        boolean hoja = nodo.getIzq() == null && nodo.getDer() == null;
        DefaultMutableTreeNode visual = new DefaultMutableTreeNode(hoja
                ? new ElementoTipo(nodo.getTipo().getNombre()) : nodo.getTipo().getNombre());
        if (hoja) {
            for (Evento evento : servicio.obtenerEventosPorTipo(nodo.getTipo().getNombre())) {
                visual.add(new DefaultMutableTreeNode("#" + evento.getId() + " · " + evento.getNombre() + " · " + evento.getEstado()));
            }
        } else {
            if (nodo.getIzq() != null) visual.add(crearNodoTipo(nodo.getIzq()));
            if (nodo.getDer() != null) visual.add(crearNodoTipo(nodo.getDer()));
        }
        return visual;
    }

    private void refrescarHistorial() {
        if (historialModel == null) return;
        limpiar(historialModel);
        int orden = 1;
        for (Accion accion : servicio.obtenerHistorialReciente()) {
            Evento evento = accion.getEvento();
            historialModel.addRow(new Object[]{orden++, accion.getTipo(),
                evento == null ? "—" : evento.getNombre(), evento == null ? "—" : evento.getEstado()});
        }
    }

    private void seleccionarSolicitud(ListSelectionEvent eventoSeleccion) {
        if (eventoSeleccion.getValueIsAdjusting() || detalleSolicitud == null) return;
        int fila = pendientesTable.getSelectedRow();
        if (fila < 0) return;
        int id = Integer.parseInt(pendientesModel.getValueAt(fila, 0).toString());
        for (Solicitud solicitud : servicio.obtenerSolicitudesPendientes()) {
            if (solicitud.getId() == id) {
                detalleSolicitud.setText(detalleDeEvento(solicitud.getE(), "Solicitante: " + solicitud.getSolicitante()
                        + "\nRecibida: " + solicitud.getFechaSolicitud()));
                return;
            }
        }
    }

    private String detalleDeEvento(Evento evento, String prefijo) {
        StringBuilder texto = new StringBuilder(prefijo).append("\nEvento: ").append(evento.getNombre())
                .append(" (").append(evento.getTipo()).append(" — ").append(evento.getEstado()).append(")\n");
        for (Actividad actividad : actividadesDe(evento)) {
            Horario horario = actividad.getHorario();
            texto.append("• ").append(actividad.getNombre()).append(" | ").append(horario.getFecha())
                    .append(" ").append(horario.getHoraInicio()).append("–").append(horario.getHoraFin())
                    .append(" | ").append(actividad.getAmbiente().getNombre()).append("\n");
        }
        return texto.toString();
    }

    private void aprobarSeleccionada() {
        int id = idSeleccionado(pendientesTable, pendientesModel);
        if (id < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una solicitud primero.", "Pendientes", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        ResultadoOperacion resultado = servicio.aprobarSolicitud(id);
        JOptionPane.showMessageDialog(this, resultado.getMensaje(), resultado.isExitoso() ? "Solicitud aprobada" : "No se puede aprobar",
                resultado.isExitoso() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
        refrescarTodo();
    }

    private void rechazarSeleccionada() {
        int id = idSeleccionado(pendientesTable, pendientesModel);
        if (id < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una solicitud primero.", "Pendientes", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirmar = JOptionPane.showConfirmDialog(this, "¿Rechazar esta solicitud?", "Confirmar rechazo",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirmar != JOptionPane.YES_OPTION) return;
        ResultadoOperacion resultado = servicio.rechazarSolicitud(id);
        JOptionPane.showMessageDialog(this, resultado.getMensaje(), "Pendientes", JOptionPane.INFORMATION_MESSAGE);
        refrescarTodo();
    }

    private void moverProgramacion(int desplazamiento) {
        indiceProgramacion += desplazamiento;
        refrescarProgramacion();
    }

    private void cancelarEventoSeleccionado() {
        List<Evento> eventos = servicio.obtenerEventosProgramados();
        if (eventos.isEmpty()) return;
        Evento seleccionado = eventos.get(Math.max(0, Math.min(indiceProgramacion, eventos.size() - 1)));
        int confirmar = JOptionPane.showConfirmDialog(this,
                "¿Cancelar «" + seleccionado.getNombre() + "» y liberar sus ambientes?",
                "Confirmar cancelación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirmar != JOptionPane.YES_OPTION) return;
        ResultadoOperacion resultado = servicio.cancelarEvento(seleccionado.getId());
        JOptionPane.showMessageDialog(this, resultado.getMensaje(), "Programación",
                resultado.isExitoso() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
        refrescarTodo();
    }

    private void buscarAmbientes() {
        int capacidad = ((Number) capacidadMinima.getValue()).intValue();
        String texto = caracteristicasFiltro.getText().trim();
        String[] requisitos = texto.isEmpty() ? new String[0] : Arrays.stream(texto.split(","))
                .map(String::trim).filter(s -> !s.isEmpty()).toArray(String[]::new);
        List<Ambiente> resultados = servicio.buscarAmbientes(capacidad, requisitos);
        limpiar(ambientesModel);
        for (Ambiente ambiente : resultados) {
            ambientesModel.addRow(new Object[]{ambiente.getId(), ambiente.getNombre(), ambiente.getCapacidad(), ambiente.getCaracteristicas()});
        }
    }

    private void dialogoActividad() {
        JTextField nombre = campo("Nombre de actividad");
        JTextField descripcion = campo("Descripción");
        JTextField fecha = campo("dd/MM/aaaa");
        JTextField inicio = campo("HH:mm");
        JTextField fin = campo("HH:mm");
        JComboBox<Ambiente> ambiente = new JComboBox<>(servicio.obtenerAmbientes().toArray(new Ambiente[0]));
        JComboBox<Responsable> responsable = new JComboBox<>(servicio.obtenerResponsables().toArray(new Responsable[0]));
        estiloCombo(ambiente);
        estiloCombo(responsable);
        ambiente.setRenderer(new RenderizadorObjeto());
        responsable.setRenderer(new RenderizadorObjeto());
        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 7));
        formulario.setPreferredSize(new Dimension(470, 270));
        formulario.add(etiquetaCampo("Nombre")); formulario.add(nombre);
        formulario.add(etiquetaCampo("Descripción")); formulario.add(descripcion);
        formulario.add(etiquetaCampo("Fecha (dd/MM/aaaa)")); formulario.add(fecha);
        formulario.add(etiquetaCampo("Hora de inicio (HH:mm)")); formulario.add(inicio);
        formulario.add(etiquetaCampo("Hora de fin (HH:mm)")); formulario.add(fin);
        formulario.add(etiquetaCampo("Ambiente")); formulario.add(ambiente);
        formulario.add(etiquetaCampo("Responsable")); formulario.add(responsable);
        if (servicio.obtenerAmbientes().isEmpty() || servicio.obtenerResponsables().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Registra ambientes y responsables antes de crear actividades.",
                    "Datos incompletos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int opcion = JOptionPane.showConfirmDialog(this, formulario, "Agregar actividad", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (opcion != JOptionPane.OK_OPTION) return;
        if (!ReglasEvento.camposCompletos(nombre.getText(), descripcion.getText(), fecha.getText(), inicio.getText(), fin.getText())) {
            JOptionPane.showMessageDialog(this, "Completa todos los campos de la actividad.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            LocalDate.parse(fecha.getText().trim(), FECHA);
            LocalTime horaInicio = LocalTime.parse(inicio.getText().trim());
            LocalTime horaFin = LocalTime.parse(fin.getText().trim());
            if (!ReglasEvento.horasValidas(horaInicio, horaFin)) {
                JOptionPane.showMessageDialog(this, "La hora final debe ser posterior a la hora inicial.", "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Usa fecha dd/MM/aaaa y hora HH:mm (por ejemplo, 05/12/2026 y 09:30).",
                    "Formato incorrecto", JOptionPane.WARNING_MESSAGE);
            return;
        }
        actividadesNuevas.add(new Actividad(nombre.getText().trim(), descripcion.getText().trim(), fecha.getText().trim(),
                inicio.getText().trim(), fin.getText().trim(), (Ambiente) ambiente.getSelectedItem(),
                (Responsable) responsable.getSelectedItem()));
        refrescarActividadesNueva();
    }

    private void quitarActividadNueva() {
        int fila = actividadesNuevaTable.getSelectedRow();
        if (fila >= 0 && fila < actividadesNuevas.size()) {
            actividadesNuevas.remove(fila);
            refrescarActividadesNueva();
        }
    }

    private void registrarNuevaSolicitud() {
        if (!ReglasEvento.camposCompletos(solicitanteField.getText(), nombreEventoField.getText(), descripcionEventoField.getText())) {
            JOptionPane.showMessageDialog(this, "Completa solicitante, nombre y descripción del evento.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (actividadesNuevas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Agrega al menos una actividad.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = servicio.siguienteIdEvento();
        Evento evento = new Evento(id, nombreEventoField.getText().trim(),
                String.valueOf(tipoEventoCombo.getSelectedItem()), descripcionEventoField.getText().trim(), "Pendiente");
        for (Actividad actividad : actividadesNuevas) evento.getLA().adiFinal(actividad);
        Solicitud solicitud = new Solicitud(id, LocalDate.now().format(FECHA), solicitanteField.getText().trim(), evento, "Pendiente");
        ResultadoOperacion resultado = servicio.registrarSolicitud(solicitud);
        JOptionPane.showMessageDialog(this, resultado.getMensaje(), "Nueva solicitud",
                resultado.isExitoso() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
        if (resultado.isExitoso()) {
            solicitanteField.setText("");
            nombreEventoField.setText("");
            descripcionEventoField.setText("");
            actividadesNuevas.clear();
            refrescarTodo();
            mostrarPagina("Pendientes");
        }
    }

    private void seleccionarTipo() {
        if (arbolTipos == null || tipoEventosModel == null) return;
        Object seleccionado = arbolTipos.getLastSelectedPathComponent();
        if (!(seleccionado instanceof DefaultMutableTreeNode)) return;
        Object valor = ((DefaultMutableTreeNode) seleccionado).getUserObject();
        if (!(valor instanceof ElementoTipo)) return;
        String tipo = ((ElementoTipo) valor).nombre;
        tipoSeleccionado.setText("Tipo: " + tipo);
        limpiar(tipoEventosModel);
        for (Evento evento : servicio.obtenerEventosPorTipo(tipo)) {
            tipoEventosModel.addRow(new Object[]{evento.getId(), evento.getNombre(), evento.getTipo(), evento.getEstado()});
        }
    }

    private int idSeleccionado(JTable tabla, DefaultTableModel modelo) {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return -1;
        return Integer.parseInt(modelo.getValueAt(fila, 0).toString());
    }

    private List<Actividad> actividadesDe(Evento evento) {
        List<Actividad> resultado = new ArrayList<>();
        if (evento == null || evento.getLA() == null) return resultado;
        NodoAct nodo = evento.getLA().getA();
        while (nodo != null) {
            resultado.add(nodo.getAc());
            nodo = nodo.getSig();
        }
        return resultado;
    }

    private void limpiar(DefaultTableModel modelo) {
        if (modelo != null) modelo.setRowCount(0);
    }

    private String escapar(String valor) {
        return valor == null ? "" : valor.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private final class RenderizadorEstado extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                        boolean focus, int row, int column) {
            JLabel celda = (JLabel) super.getTableCellRendererComponent(table, value, selected, focus, row, column);
            celda.setHorizontalAlignment(SwingConstants.CENTER);
            celda.setFont(new Font("SansSerif", Font.BOLD, 11));
            if (!selected) {
                String estado = value == null ? "" : value.toString();
                if ("Pendiente".equalsIgnoreCase(estado)) celda.setBackground(new Color(0xF6E3A0));
                else if ("Programado".equalsIgnoreCase(estado)) celda.setBackground(new Color(0xC5E0CC));
                else if ("Finalizado".equalsIgnoreCase(estado)) celda.setBackground(new Color(0xD9DDE2));
                else if ("Cancelado".equalsIgnoreCase(estado) || "Rechazado".equalsIgnoreCase(estado)) celda.setBackground(new Color(0xF0C4C4));
                else celda.setBackground(WHITE);
                celda.setForeground(OXFORD_BLUE);
            }
            return celda;
        }
    }

    private final class RenderizadorObjeto extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(javax.swing.JList<?> lista, Object valor, int indice,
                                                       boolean seleccionado, boolean foco) {
            super.getListCellRendererComponent(lista, valor, indice, seleccionado, foco);
            if (valor instanceof Ambiente) setText(((Ambiente) valor).getNombre());
            else if (valor instanceof Responsable) setText(((Responsable) valor).getNombre());
            return this;
        }
    }

    private static final class ElementoTipo {
        private final String nombre;
        private ElementoTipo(String nombre) { this.nombre = nombre; }
        @Override public String toString() { return nombre; }
    }
}
