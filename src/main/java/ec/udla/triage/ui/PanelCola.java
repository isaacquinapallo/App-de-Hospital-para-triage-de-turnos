package ec.udla.triage.ui;

import ec.udla.triage.modelo.NivelTriage;
import ec.udla.triage.modelo.Turno;
import ec.udla.triage.servicio.ColaAtencion;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Interfaz del Módulo 2: cola de atención priorizada.
 * Muestra la PriorityQueue en orden de atención, el historial de atendidos
 * y permite atender, reclasificar, aplicar envejecimiento y simular tiempo.
 *
 * La interfaz se construye en código Swing (construirInterfaz), por lo que
 * funciona en cualquier IDE. Colores, fuentes y mensajes vienen de UiUtil.
 */
public class PanelCola extends JPanel {

    // ===== Componentes de la interfaz =====
    private JPanel panelRaiz;
    private JLabel lblTitulo;
    private JLabel lblSiguiente;
    private JLabel lblHora;
    private JLabel lblN1;
    private JLabel lblN2;
    private JLabel lblN3;
    private JLabel lblN4;
    private JLabel lblN5;
    private JScrollPane scrollCola;
    private JTable tablaCola;
    private JScrollPane scrollHistorial;
    private JTable tablaHistorial;
    private JLabel lblHistorial;
    private JButton btnAtender;
    private JComboBox<NivelTriage> cmbNivel;
    private JButton btnReclasificar;
    private JLabel lblUmbral;
    private JSpinner spnUmbral;
    private JButton btnEnvejecer;
    private JButton btnActualizar;
    private JLabel lblMinutos;
    private JSpinner spnMinutos;
    private JButton btnSimular;
    private JLabel lblMensaje;

    // ===== Constantes =====
    private static final int INTERVALO_REFRESCO_MS = 5000;
    private static final int UMBRAL_INICIAL_MIN = 30;
    private static final int MINUTOS_INICIALES = 15;
    private static final Color COLOR_ERROR = new Color(198, 40, 40);
    private static final Color COLOR_OK = new Color(46, 125, 50);
    private static final String[] COLUMNAS_COLA = {"Pos.", "Turno", "Paciente", "Cédula",
            "Nivel actual", "Nivel inicial", "Llegada", "Espera (min)", "Ascensos"};
    private static final String[] COLUMNAS_HISTORIAL = {"Turno", "Paciente", "Nivel final",
            "Llegada", "Atención", "Espera (min)"};

    // ===== Estado =====
    private final ColaAtencion cola;
    private final DefaultTableModel modeloCola = crearModelo(COLUMNAS_COLA);
    private final DefaultTableModel modeloHistorial = crearModelo(COLUMNAS_HISTORIAL);
    private final List<Turno> turnosMostrados = new ArrayList<>();
    private final JLabel[] etiquetasNivel;
    private final Timer temporizador;

    public PanelCola(ColaAtencion cola) {
        this.cola = cola;

        construirInterfaz();
        setLayout(new BorderLayout());
        add(panelRaiz, BorderLayout.CENTER);
        lblTitulo.setFont(UiUtil.FUENTE_TITULO);
        etiquetasNivel = new JLabel[]{lblN1, lblN2, lblN3, lblN4, lblN5};

        configurarTablaCola();
        configurarTablaHistorial();
        configurarEtiquetasNivel();
        configurarControles();

        refrescar();

        temporizador = new Timer(INTERVALO_REFRESCO_MS, e -> refrescar());
        temporizador.start();
    }

    // ------------------------------------------------------------------
    // Construcción de la interfaz
    // ------------------------------------------------------------------

    /** Crea los componentes y los ubica en una grilla de 8 filas. */
    private void construirInterfaz() {
        lblTitulo = new JLabel("Cola de atención");
        lblSiguiente = new JLabel("Siguiente: -");
        lblHora = new JLabel("Hora: -");
        lblN1 = new JLabel("1");
        lblN2 = new JLabel("2");
        lblN3 = new JLabel("3");
        lblN4 = new JLabel("4");
        lblN5 = new JLabel("5");
        tablaCola = new JTable();
        scrollCola = new JScrollPane(tablaCola);
        tablaHistorial = new JTable();
        scrollHistorial = new JScrollPane(tablaHistorial);
        lblHistorial = new JLabel("Atendidos: 0");
        btnAtender = new JButton("Atender siguiente");
        cmbNivel = new JComboBox<>();
        btnReclasificar = new JButton("Reclasificar seleccionado");
        lblUmbral = new JLabel("Umbral (min):");
        spnUmbral = new JSpinner();
        btnEnvejecer = new JButton("Aplicar envejecimiento");
        btnActualizar = new JButton("Actualizar");
        lblMinutos = new JLabel("Minutos a simular:");
        spnMinutos = new JSpinner();
        btnSimular = new JButton("Simular paso del tiempo");
        lblMensaje = new JLabel(" ");

        JPanel filaSiguiente = new JPanel(new BorderLayout());
        filaSiguiente.add(lblSiguiente, BorderLayout.CENTER);
        filaSiguiente.add(lblHora, BorderLayout.EAST);

        JPanel filaNiveles = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        for (JLabel l : new JLabel[]{lblN1, lblN2, lblN3, lblN4, lblN5}) {
            filaNiveles.add(l);
        }

        JPanel controles = new JPanel(new GridBagLayout());
        agregar(controles, btnAtender, 0, 0);
        agregar(controles, cmbNivel, 1, 0);
        agregar(controles, btnReclasificar, 2, 0);
        agregar(controles, lblUmbral, 3, 0);
        agregar(controles, spnUmbral, 4, 0);
        agregar(controles, btnEnvejecer, 5, 0);
        agregar(controles, btnActualizar, 0, 1);
        agregar(controles, lblMinutos, 3, 1);
        agregar(controles, spnMinutos, 4, 1);
        agregar(controles, btnSimular, 5, 1);

        panelRaiz = new JPanel(new GridBagLayout());
        panelRaiz.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        agregarFila(lblTitulo, 0, 0);
        agregarFila(filaSiguiente, 1, 0);
        agregarFila(filaNiveles, 2, 0);
        agregarFila(scrollCola, 3, 0.65);
        agregarFila(scrollHistorial, 4, 0.35);
        agregarFila(lblHistorial, 5, 0);
        agregarFila(controles, 6, 0);
        agregarFila(lblMensaje, 7, 0);
    }

    private void agregarFila(JComponent componente, int fila, double pesoVertical) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = fila;
        c.weightx = 1;
        c.weighty = pesoVertical;
        c.fill = pesoVertical > 0 ? GridBagConstraints.BOTH : GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(3, 0, 3, 0);
        panelRaiz.add(componente, c);
    }

    private static void agregar(JPanel panel, JComponent componente, int columna, int fila) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = columna;
        c.gridy = fila;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(3, 4, 3, 4);
        panel.add(componente, c);
    }

    // ------------------------------------------------------------------
    // Configuración inicial
    // ------------------------------------------------------------------

    private static DefaultTableModel crearModelo(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false; // tablas de solo lectura
            }
        };
    }

    private void prepararTabla(JTable tabla, DefaultTableModel modelo, int[] anchos,
                               int[] centradas, int[] columnasNivel) {
        tabla.setModel(modelo);
        tabla.setFont(UiUtil.FUENTE_NORMAL);
        tabla.setRowHeight(24);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getTableHeader().setReorderingAllowed(false);
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        DefaultTableCellRenderer centrado = new DefaultTableCellRenderer();
        centrado.setHorizontalAlignment(SwingConstants.CENTER);
        for (int col : centradas) {
            tabla.getColumnModel().getColumn(col).setCellRenderer(centrado);
        }
        for (int col : columnasNivel) {
            tabla.getColumnModel().getColumn(col).setCellRenderer(new RenderizadorNivel());
        }
    }

    private void configurarTablaCola() {
        prepararTabla(tablaCola, modeloCola,
                new int[]{45, 65, 200, 105, 150, 150, 80, 90, 75},
                new int[]{0, 1, 3, 6, 7, 8}, new int[]{4, 5});
        scrollCola.setBorder(BorderFactory.createTitledBorder(
                "Orden de atención (PriorityQueue: nivel → orden de llegada)"));

        // Al elegir un turno, el combo propone su nivel actual
        tablaCola.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Turno t = obtenerTurnoSeleccionado();
                if (t != null) {
                    cmbNivel.setSelectedItem(t.getNivel());
                }
            }
        });
    }

    private void configurarTablaHistorial() {
        prepararTabla(tablaHistorial, modeloHistorial,
                new int[]{65, 200, 150, 90, 90, 90},
                new int[]{0, 3, 4, 5}, new int[]{2});
        scrollHistorial.setBorder(BorderFactory.createTitledBorder(
                "Pacientes atendidos (historial ArrayList)"));
    }

    private void configurarEtiquetasNivel() {
        for (NivelTriage nivel : NivelTriage.values()) {
            JLabel etiqueta = etiquetasNivel[nivel.ordinal()];
            etiqueta.setOpaque(true);
            etiqueta.setBackground(UiUtil.colorNivel(nivel));
            etiqueta.setForeground(UiUtil.colorTexto(nivel));
            etiqueta.setFont(UiUtil.FUENTE_NORMAL.deriveFont(Font.BOLD));
            etiqueta.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        }
    }

    private void configurarControles() {
        cmbNivel.setModel(new DefaultComboBoxModel<>(NivelTriage.values()));
        cmbNivel.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor,
                                                          int indice, boolean seleccionado, boolean foco) {
                super.getListCellRendererComponent(lista, valor, indice, seleccionado, foco);
                if (valor instanceof NivelTriage) {
                    setText(((NivelTriage) valor).getDescripcion());
                }
                return this;
            }
        });
        spnUmbral.setModel(new SpinnerNumberModel(UMBRAL_INICIAL_MIN, 1, 1440, 5));
        spnMinutos.setModel(new SpinnerNumberModel(MINUTOS_INICIALES, 1, 1440, 5));

        btnAtender.addActionListener(e -> atender());
        btnReclasificar.addActionListener(e -> reclasificar());
        btnEnvejecer.addActionListener(e -> envejecer());
        btnSimular.addActionListener(e -> simularTiempo());
        btnActualizar.addActionListener(e -> refrescar());
    }

    // ------------------------------------------------------------------
    // Acciones
    // ------------------------------------------------------------------

    void atender() {
        try {
            Turno t = cola.atenderSiguiente();
            mostrarOk("Atendiendo " + t.getId() + " - " + t.getPaciente().getNombre()
                    + " (" + minusculaInicial(t.getNivel()) + "), esperó "
                    + t.minutosEspera(t.getHoraAtencion()) + " min.");
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
        refrescar();
    }

    void reclasificar() {
        Turno turno = obtenerTurnoSeleccionado();
        if (turno == null) {
            mostrarError("Seleccione un turno de la tabla.");
            return;
        }
        NivelTriage anterior = turno.getNivel();
        try {
            // ColaAtencion retira el turno del heap, cambia el nivel y lo reinserta
            Turno t = cola.reclasificar(turno.getId(), (NivelTriage) cmbNivel.getSelectedItem());
            mostrarOk("Turno " + t.getId() + " reclasificado de "
                    + anterior.getDescripcion() + " a " + t.getNivel().getDescripcion() + ".");
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
        refrescar();
    }

    void envejecer() {
        int umbral = ((Number) spnUmbral.getValue()).intValue();
        try {
            List<Turno> ascendidos = cola.aplicarEnvejecimiento(umbral);
            if (ascendidos.isEmpty()) {
                mostrarOk("Ningún turno alcanzó el umbral de " + umbral + " min.");
            } else {
                StringBuilder sb = new StringBuilder("Subieron de nivel: ");
                for (Turno t : ascendidos) {
                    sb.append(t.getId()).append(" → ").append(t.getNivel().getCodigo()).append("   ");
                }
                mostrarOk(sb.toString().trim());
            }
        } catch (Exception ex) {
            mostrarError(ex.getMessage());
        }
        refrescar();
    }

    void simularTiempo() {
        long minutos = ((Number) spnMinutos.getValue()).longValue();
        cola.getReloj().avanzar(minutos);
        mostrarOk("Se avanzaron " + minutos + " minutos en el reloj simulado.");
        refrescar();
    }

    // ------------------------------------------------------------------
    // Actualización de la vista
    // ------------------------------------------------------------------

    /** Vuelve a leer la cola y el historial y reconstruye las tablas. */
    public void refrescar() {
        String idSeleccionado = null;
        Turno seleccionado = obtenerTurnoSeleccionado();
        if (seleccionado != null) {
            idSeleccionado = seleccionado.getId();
        }

        LocalDateTime ahora = cola.getReloj().ahora();
        llenarTablaCola(ahora);
        llenarTablaHistorial();
        restaurarSeleccion(idSeleccionado);

        lblHora.setText("Hora: " + ahora.format(UiUtil.FORMATO_HORA));
        actualizarSiguiente();
        actualizarConteo();
        lblHistorial.setText(String.format("Atendidos: %d   |   Espera promedio: %.1f min",
                cola.getAtendidos().size(), cola.promedioEsperaAtendidos()));
    }

    private void llenarTablaCola(LocalDateTime ahora) {
        turnosMostrados.clear();
        turnosMostrados.addAll(cola.listarEnOrden());
        modeloCola.setRowCount(0);
        int posicion = 1;
        for (Turno t : turnosMostrados) {
            modeloCola.addRow(new Object[]{
                    posicion++, t.getId(), t.getPaciente().getNombre(),
                    t.getPaciente().getCedula(), t.getNivel(), t.getNivelInicial(),
                    t.getHoraIngreso().format(UiUtil.FORMATO_HORA),
                    t.minutosEspera(ahora), t.getAscensos()
            });
        }
    }

    private void llenarTablaHistorial() {
        modeloHistorial.setRowCount(0);
        for (Turno t : cola.getAtendidos()) {
            modeloHistorial.addRow(new Object[]{
                    t.getId(), t.getPaciente().getNombre(), t.getNivel(),
                    t.getHoraIngreso().format(UiUtil.FORMATO_HORA),
                    t.getHoraAtencion().format(UiUtil.FORMATO_HORA),
                    t.minutosEspera(t.getHoraAtencion())
            });
        }
    }

    private void actualizarSiguiente() {
        if (turnosMostrados.isEmpty()) {
            lblSiguiente.setText("Cola vacía: no hay pacientes en espera");
            lblSiguiente.setForeground(Color.DARK_GRAY);
        } else {
            Turno s = turnosMostrados.get(0);
            lblSiguiente.setText("Siguiente: " + s.getId() + " - "
                    + s.getPaciente().getNombre() + "  [" + s.getNivel().getCodigo()
                    + " - " + nombreCorto(s.getNivel()) + "]");
            lblSiguiente.setForeground(UiUtil.colorNivel(s.getNivel()).darker());
        }
        lblSiguiente.setFont(UiUtil.FUENTE_NORMAL.deriveFont(Font.BOLD));
    }

    private void actualizarConteo() {
        Map<NivelTriage, Integer> conteo = cola.conteoPorNivel();
        for (NivelTriage nivel : NivelTriage.values()) {
            etiquetasNivel[nivel.ordinal()].setText(
                    nivel.getCodigo() + " " + nombreCorto(nivel) + ": " + conteo.get(nivel));
        }
    }

    private void restaurarSeleccion(String idTurno) {
        for (int i = 0; idTurno != null && i < turnosMostrados.size(); i++) {
            if (idTurno.equals(turnosMostrados.get(i).getId())) {
                tablaCola.setRowSelectionInterval(i, i);
                return;
            }
        }
    }

    private Turno obtenerTurnoSeleccionado() {
        int fila = tablaCola.getSelectedRow();
        return (fila < 0 || fila >= turnosMostrados.size()) ? null : turnosMostrados.get(fila);
    }

    /** Detiene el refresco automático (llamar al cerrar la ventana). */
    public void detener() {
        temporizador.stop();
    }

    // ------------------------------------------------------------------
    // Mensajes y textos
    // ------------------------------------------------------------------

    private void mostrarOk(String mensaje) {
        lblMensaje.setForeground(COLOR_OK);
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setForeground(COLOR_ERROR);
        lblMensaje.setText("Error: " + mensaje);
        UiUtil.mostrarError(this, mensaje);
    }

    /** "Nivel 2 - Emergencia" → "Emergencia". */
    private static String nombreCorto(NivelTriage nivel) {
        String d = nivel.getDescripcion();
        int i = d.indexOf(" - ");
        return i >= 0 ? d.substring(i + 3) : d;
    }

    /** "Nivel 2 - Emergencia" → "nivel 2 - Emergencia". */
    private static String minusculaInicial(NivelTriage nivel) {
        String d = nivel.getDescripcion();
        return Character.toLowerCase(d.charAt(0)) + d.substring(1);
    }

    // ------------------------------------------------------------------
    // Renderizador de columnas de nivel
    // ------------------------------------------------------------------

    private static class RenderizadorNivel extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor,
                                                       boolean seleccionada, boolean foco, int fila, int columna) {
            super.getTableCellRendererComponent(tabla, valor, seleccionada, foco, fila, columna);
            setHorizontalAlignment(SwingConstants.CENTER);
            if (valor instanceof NivelTriage) {
                NivelTriage nivel = (NivelTriage) valor;
                setText(nivel.getDescripcion());
                setBackground(UiUtil.colorNivel(nivel));
                setForeground(UiUtil.colorTexto(nivel));
                setFont(getFont().deriveFont(Font.BOLD));
            }
            return this;
        }
    }
}
