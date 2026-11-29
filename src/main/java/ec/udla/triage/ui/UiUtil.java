package ec.udla.triage.ui;

import ec.udla.triage.modelo.NivelTriage;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.time.format.DateTimeFormatter;

/**
 * Utilidades de interfaz compartidas por los paneles:
 * colores por nivel de triage (sistema Manchester), fuentes y mensajes.
 */
public final class UiUtil {
    public static final Font FUENTE_TITULO = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FUENTE_NORMAL = new Font("SansSerif", Font.PLAIN, 13);
    public static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");
    public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private UiUtil() {
    }

    /** Color de fondo de cada nivel: rojo, naranja, amarillo, verde y azul. */
    public static Color colorNivel(NivelTriage nivel) {
        if (nivel == null) {
            return Color.LIGHT_GRAY;
        }
        switch (nivel) {
            case RESUCITACION: return new Color(211, 47, 47);
            case EMERGENCIA:   return new Color(245, 124, 0);
            case URGENCIA:     return new Color(251, 192, 45);
            case MENOR:        return new Color(56, 142, 60);
            case NO_URGENTE:   return new Color(25, 118, 210);
            default:           return Color.LIGHT_GRAY;
        }
    }

    /** Texto negro sobre amarillo para que se lea; blanco sobre los demás. */
    public static Color colorTexto(NivelTriage nivel) {
        return nivel == NivelTriage.URGENCIA ? Color.BLACK : Color.WHITE;
    }

    /** Etiqueta con el color del nivel, lista para poner en un panel. */
    public static JLabel etiquetaNivel(NivelTriage nivel) {
        JLabel etiqueta = new JLabel(nivel == null ? "Sin clasificar" : nivel.getDescripcion());
        etiqueta.setOpaque(true);
        etiqueta.setBackground(colorNivel(nivel));
        etiqueta.setForeground(colorTexto(nivel));
        etiqueta.setFont(FUENTE_NORMAL.deriveFont(Font.BOLD));
        etiqueta.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        return etiqueta;
    }

    public static void aplicarMargen(JComponent componente, int margen) {
        componente.setBorder(BorderFactory.createEmptyBorder(margen, margen, margen, margen));
    }

    public static void mostrarError(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void mostrarInfo(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Informacion", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component padre, String mensaje) {
        return JOptionPane.showConfirmDialog(padre, mensaje, "Confirmar",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
