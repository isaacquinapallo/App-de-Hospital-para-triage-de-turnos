package ec.udla.triage.ui;

import ec.udla.triage.servicio.ColaAtencion;
import ec.udla.triage.servicio.GestorPacientes;
import ec.udla.triage.servicio.Reloj;
import ec.udla.triage.servicio.SistemaTriage;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** Ventana principal: una pestaña por módulo funcional. */
public class VentanaPrincipal extends JFrame {
    private final PanelTriage panelTriage;
    private final PanelCola panelCola;

    public VentanaPrincipal() {
        super("Centro de Salud de Pifo - Turnos con priorizacion por triage");
        Reloj reloj = new Reloj();
        ColaAtencion cola = new ColaAtencion(reloj);
        SistemaTriage sistema = new SistemaTriage(cola);
        GestorPacientes gestor = new GestorPacientes();

        panelCola = new PanelCola(cola);
        panelTriage = new PanelTriage(gestor, sistema, panelCola::refrescar);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Modulo 1: Registro y Triage", panelTriage);
        pestanas.addTab("Modulo 2: Cola de atencion", panelCola);
        pestanas.addChangeListener(e -> panelCola.refrescar());
        setContentPane(pestanas);
        setJMenuBar(crearMenu());

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                panelCola.detener();
            }
        });
        setMinimumSize(new Dimension(1050, 680));
        setLocationRelativeTo(null);
    }

    private JMenuBar crearMenu() {
        JMenuBar barra = new JMenuBar();
        JMenu ayuda = new JMenu("Ayuda");
        JMenuItem acerca = new JMenuItem("Acerca de");
        acerca.addActionListener(e -> UiUtil.mostrarInfo(this,
                "ISWZ2102 Programacion III - UDLA\nGrupo 1 - Progreso 2\n"
                        + "Modulos: Registro y Triage, Cola de atencion."));
        ayuda.add(acerca);
        barra.add(ayuda);
        return barra;
    }
}
