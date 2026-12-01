package ec.udla.triage.ui;

import ec.udla.triage.excepciones.DatoInvalidoException;
import ec.udla.triage.excepciones.RecursoNoEncontradoException;
import ec.udla.triage.modelo.NivelTriage;
import ec.udla.triage.modelo.Paciente;
import ec.udla.triage.modelo.ResultadoTriage;
import ec.udla.triage.modelo.SignosVitales;
import ec.udla.triage.modelo.Turno;
import ec.udla.triage.servicio.GestorPacientes;
import ec.udla.triage.servicio.SistemaTriage;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Interfaz del Módulo 1: registro de pacientes y clasificación de triage.
 *
 * Flujo: se ingresan los datos del paciente (o se busca por cédula si ya
 * está registrado), se ingresan los cuatro signos vitales, se pulsa
 * "Clasificar" para ver el nivel y "Registrar turno" para enviarlo a la cola.
 *
 * Los campos numéricos se validan aquí antes de llegar al modelo:
 * que no estén vacíos, que sean números y que estén en un rango posible.
 */
public class PanelTriage extends JPanel {

    // ===== Rangos aceptados para los signos vitales =====
    private static final int FC_MIN = 0, FC_MAX = 300;          // lpm
    private static final int PAS_MIN = 0, PAS_MAX = 300;        // mmHg
    private static final double TEMP_MIN = 30.0, TEMP_MAX = 45.0; // °C
    private static final int SPO2_MIN = 0, SPO2_MAX = 100;      // %

    private static final Color COLOR_ERROR = new Color(198, 40, 40);
    private static final Color COLOR_OK = new Color(46, 125, 50);
    private static final Color FONDO_CAMPO_ERROR = new Color(255, 235, 238);

    // ===== Servicios =====
    private final GestorPacientes gestor;
    private final SistemaTriage sistema;
    private final Runnable alRegistrarTurno;

    // ===== Datos del paciente =====
    private final JTextField txtCedula = new JTextField(12);
    private final JTextField txtNombre = new JTextField(15);
    private final JTextField txtApellido = new JTextField(15);
    private final JTextField txtFechaNac = new JTextField(10);
    private final JComboBox<Paciente.Sexo> cmbSexo = new JComboBox<>(Paciente.Sexo.values());
    private final JTextField txtTelefono = new JTextField(12);
    private final JTextField txtAlergias = new JTextField(15);

    // ===== Signos vitales =====
    private final JTextField txtFc = new JTextField(6);
    private final JTextField txtPas = new JTextField(6);
    private final JTextField txtTemp = new JTextField(6);
    private final JTextField txtSpo2 = new JTextField(6);

    // ===== Resultado y mensajes =====
    private final JLabel lblNivel = UiUtil.etiquetaNivel(null);
    private final DefaultListModel<String> modeloMotivos = new DefaultListModel<>();
    private final JLabel lblMensaje = new JLabel(" ");

    private final JButton btnBuscar = new JButton("Buscar");
    private final JButton btnClasificar = new JButton("Clasificar");
    private final JButton btnRegistrar = new JButton("Registrar turno");
    private final JButton btnLimpiar = new JButton("Limpiar");

    /** Paciente cargado con "Buscar"; si es null se registra uno nuevo. */
    private Paciente pacienteActual;

    public PanelTriage(GestorPacientes gestor, SistemaTriage sistema, Runnable alRegistrarTurno) {
        if (gestor == null || sistema == null) {
            throw new IllegalArgumentException("El gestor de pacientes y el sistema de triage son obligatorios.");
        }
        this.gestor = gestor;
        this.sistema = sistema;
        this.alRegistrarTurno = alRegistrarTurno;

        setLayout(new BorderLayout(10, 10));
        UiUtil.aplicarMargen(this, 12);

        JLabel titulo = new JLabel("Registro de pacientes y triage");
        titulo.setFont(UiUtil.FUENTE_TITULO);
        add(titulo, BorderLayout.NORTH);

        JPanel centro = new JPanel(new GridLayout(1, 2, 12, 0));
        centro.add(crearPanelPaciente());
        centro.add(crearPanelSignosYResultado());
        add(centro, BorderLayout.CENTER);
        add(crearPanelInferior(), BorderLayout.SOUTH);

        configurarAcciones();
        txtFechaNac.setToolTipText("Formato dd/MM/yyyy, por ejemplo 15/03/1990");
    }

    private JPanel crearPanelPaciente() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Datos del paciente"));
        JPanel filaCedula = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filaCedula.add(txtCedula);
        filaCedula.add(Box.createHorizontalStrut(6));
        filaCedula.add(btnBuscar);

        int fila = 0;
        agregarFila(p, fila++, "Cédula:", filaCedula);
        agregarFila(p, fila++, "Nombre:", txtNombre);
        agregarFila(p, fila++, "Apellido:", txtApellido);
        agregarFila(p, fila++, "Nacimiento (dd/MM/yyyy):", txtFechaNac);
        agregarFila(p, fila++, "Sexo:", cmbSexo);
        agregarFila(p, fila++, "Teléfono:", txtTelefono);
        agregarFila(p, fila++, "Alergias:", txtAlergias);
        agregarRelleno(p, fila);
        return p;
    }

    private JPanel crearPanelSignosYResultado() {
        JPanel contenedor = new JPanel(new BorderLayout(0, 10));

        JPanel signos = new JPanel(new GridBagLayout());
        signos.setBorder(BorderFactory.createTitledBorder("Signos vitales"));
        agregarFila(signos, 0, "Frecuencia cardíaca (lpm):", txtFc);
        agregarFila(signos, 1, "Presión sistólica (mmHg):", txtPas);
        agregarFila(signos, 2, "Temperatura (°C):", txtTemp);
        agregarFila(signos, 3, "Saturación O2 (%):", txtSpo2);
        contenedor.add(signos, BorderLayout.NORTH);

        JPanel resultado = new JPanel(new BorderLayout(0, 6));
        resultado.setBorder(BorderFactory.createTitledBorder("Resultado del triage"));
        lblNivel.setHorizontalAlignment(SwingConstants.CENTER);
        lblNivel.setFont(UiUtil.FUENTE_TITULO);
        resultado.add(lblNivel, BorderLayout.NORTH);
        JList<String> listaMotivos = new JList<>(modeloMotivos);
        listaMotivos.setFont(UiUtil.FUENTE_NORMAL);
        resultado.add(new JScrollPane(listaMotivos), BorderLayout.CENTER);
        contenedor.add(resultado, BorderLayout.CENTER);
        return contenedor;
    }

    private JPanel crearPanelInferior() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(btnLimpiar);
        botones.add(btnClasificar);
        botones.add(btnRegistrar);
        lblMensaje.setFont(UiUtil.FUENTE_NORMAL.deriveFont(Font.BOLD));
        p.add(lblMensaje, BorderLayout.CENTER);
        p.add(botones, BorderLayout.EAST);
        return p;
    }

    private void agregarFila(JPanel p, int fila, String texto, JComponent campo) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.gridy = fila;
        c.gridx = 0;
        c.anchor = GridBagConstraints.LINE_END;
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(UiUtil.FUENTE_NORMAL);
        p.add(etiqueta, c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.LINE_START;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        p.add(campo, c);
    }

    private void agregarRelleno(JPanel p, int fila) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = fila;
        c.weighty = 1;
        p.add(Box.createGlue(), c);
    }

    private void configurarAcciones() {
        btnBuscar.addActionListener(e -> buscarPaciente());
        txtCedula.addActionListener(e -> buscarPaciente());
        btnClasificar.addActionListener(e -> clasificar());
        btnRegistrar.addActionListener(e -> registrarTurno());
        btnLimpiar.addActionListener(e -> limpiar());
    }

    /** Si la cédula ya está registrada, carga sus datos y bloquea la edición. */
    private void buscarPaciente() {
        limpiarErrores();
        try {
            Paciente p = gestor.buscar(txtCedula.getText());
            pacienteActual = p;
            txtNombre.setText(p.getNombre());
            txtApellido.setText(p.getApellido());
            txtFechaNac.setText(p.getFechaNacimiento().format(UiUtil.FORMATO_FECHA));
            cmbSexo.setSelectedItem(p.getSexo());
            txtTelefono.setText(p.getTelefono());
            txtAlergias.setText(p.getAlergias());
            habilitarDatosPaciente(false);
            mostrarOk("Paciente encontrado: " + p.getNombreCompleto() + ", " + p.getEdad() + " años.");
        } catch (RecursoNoEncontradoException ex) {
            pacienteActual = null;
            habilitarDatosPaciente(true);
            mostrarOk("Cédula sin registro: complete los datos del paciente nuevo.");
        }
    }

    /** Muestra el nivel sugerido sin generar turno. */
    private void clasificar() {
        limpiarErrores();
        try {
            SignosVitales signos = leerSignos();
            ResultadoTriage r = sistema.clasificar(signos);
            mostrarResultado(r.getNivel(), r);
            mostrarOk("Clasificación calculada. Revise y pulse \"Registrar turno\".");
        } catch (DatoInvalidoException ex) {
            mostrarResultado(null, null);
            mostrarError(ex.getMessage());
        }
    }

    /** Registra al paciente (si es nuevo), clasifica y lo envía a la cola. */
    private void registrarTurno() {
        limpiarErrores();
        try {
            SignosVitales signos = leerSignos();
            if (pacienteActual != null && !pacienteActual.getCedula().equals(txtCedula.getText().trim())) {
                pacienteActual = null; // cambiaron la cédula después de buscar
                habilitarDatosPaciente(true);
            }
            if (pacienteActual == null) {
                pacienteActual = registrarPacienteNuevo();
                habilitarDatosPaciente(false);
            }
            Paciente p = pacienteActual;
            Turno turno = sistema.registrarTurno(p, signos);
            mostrarResultado(turno.getNivel(), sistema.clasificar(signos));
            mostrarOk("Turno " + turno.getId() + " generado para " + p.getNombreCompleto()
                    + " (" + turno.getNivel().getDescripcion() + ").");
            if (alRegistrarTurno != null) {
                alRegistrarTurno.run();
            }
        } catch (DatoInvalidoException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private Paciente registrarPacienteNuevo() throws DatoInvalidoException {
        LocalDate nacimiento = leerFecha();
        return gestor.registrar(txtCedula.getText(), txtNombre.getText(), txtApellido.getText(),
                nacimiento, (Paciente.Sexo) cmbSexo.getSelectedItem(),
                txtTelefono.getText(), txtAlergias.getText());
    }

    private void limpiar() {
        for (JTextField t : new JTextField[]{txtCedula, txtNombre, txtApellido, txtFechaNac,
                txtTelefono, txtAlergias, txtFc, txtPas, txtTemp, txtSpo2}) {
            t.setText("");
        }
        cmbSexo.setSelectedIndex(0);
        pacienteActual = null;
        habilitarDatosPaciente(true);
        limpiarErrores();
        mostrarResultado(null, null);
        lblMensaje.setText(" ");
        txtCedula.requestFocusInWindow();
    }

    private SignosVitales leerSignos() throws DatoInvalidoException {
        int fc = (int) leerNumero(txtFc, "frecuencia cardíaca", FC_MIN, FC_MAX, true);
        int pas = (int) leerNumero(txtPas, "presión sistólica", PAS_MIN, PAS_MAX, true);
        double temp = leerNumero(txtTemp, "temperatura", TEMP_MIN, TEMP_MAX, false);
        int spo2 = (int) leerNumero(txtSpo2, "saturación de oxígeno", SPO2_MIN, SPO2_MAX, true);
        return new SignosVitales(fc, pas, temp, spo2);
    }

    /**
     * Valida un campo numérico en tres pasos: que no esté vacío, que sea un
     * número (entero, o decimal con punto o coma) y que esté dentro del rango.
     */
    private double leerNumero(JTextField campo, String nombre, double min, double max, boolean entero)
            throws DatoInvalidoException {
        String texto = campo.getText().trim().replace(',', '.');
        if (texto.isEmpty()) {
            throw errorEn(campo, "Ingrese la " + nombre + ".");
        }
        String formato = entero ? "-?\\d+" : "-?\\d+(?:\\.\\d+)?";
        if (!texto.matches(formato)) {
            throw errorEn(campo, "La " + nombre + (entero
                    ? " debe ser un número entero."
                    : " debe ser un número decimal válido (ej. 37.5)."));
        }
        double valor;
        try {
            valor = entero ? Integer.parseInt(texto) : Double.parseDouble(texto);
        } catch (NumberFormatException ex) {
            throw errorEn(campo, "La " + nombre + (entero ? " debe ser un número entero." : " debe ser un número (ej. 37.5)."));
        }
        if (!Double.isFinite(valor) || valor < min || valor > max) {
            String rango = entero ? (int) min + " y " + (int) max : min + " y " + max;
            throw errorEn(campo, "La " + nombre + " debe estar entre " + rango + ".");
        }
        return valor;
    }

    private LocalDate leerFecha() throws DatoInvalidoException {
        String texto = txtFechaNac.getText().trim();
        if (texto.isEmpty()) {
            throw errorEn(txtFechaNac, "Ingrese la fecha de nacimiento.");
        }
        try {
            return LocalDate.parse(texto, UiUtil.FORMATO_FECHA);
        } catch (DateTimeParseException ex) {
            throw errorEn(txtFechaNac, "La fecha debe tener el formato dd/MM/yyyy.");
        }
    }

    /** Marca el campo en rojo, le pasa el foco y devuelve la excepción para lanzarla. */
    private DatoInvalidoException errorEn(JTextField campo, String mensaje) {
        campo.setBackground(FONDO_CAMPO_ERROR);
        campo.requestFocusInWindow();
        return new DatoInvalidoException(mensaje);
    }

    private void limpiarErrores() {
        for (JTextField t : new JTextField[]{txtFc, txtPas, txtTemp, txtSpo2, txtFechaNac}) {
            t.setBackground(Color.WHITE);
        }
    }

    private void mostrarResultado(NivelTriage nivel, ResultadoTriage r) {
        lblNivel.setText(nivel == null ? "Sin clasificar" : nivel.getDescripcion());
        lblNivel.setBackground(UiUtil.colorNivel(nivel));
        lblNivel.setForeground(UiUtil.colorTexto(nivel));
        modeloMotivos.clear();
        if (r != null) {
            for (String m : r.getMotivos()) {
                modeloMotivos.addElement("• " + m);
            }
        }
    }

    private void habilitarDatosPaciente(boolean editable) {
        for (JTextField t : new JTextField[]{txtNombre, txtApellido, txtFechaNac, txtTelefono, txtAlergias}) {
            t.setEditable(editable);
        }
        cmbSexo.setEnabled(editable);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setForeground(COLOR_ERROR);
        lblMensaje.setText(mensaje);
    }

    private void mostrarOk(String mensaje) {
        lblMensaje.setForeground(COLOR_OK);
        lblMensaje.setText(mensaje);
    }
}