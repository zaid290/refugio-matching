package ec.udla.refugio.interfaz;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Métodos de apoyo que usan todos los paneles: crear etiquetas y campos,
 * leer números y fechas de los campos de texto y mostrar mensajes.
 */
public class Componentes {
    public static final Font FUENTE_TITULO = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FUENTE_NORMAL = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FUENTE_MONO = new Font("Monospaced", Font.PLAIN, 13);
    public static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    public static JLabel titulo(JPanel panel, String texto, int x, int y, int ancho) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(FUENTE_TITULO);
        etiqueta.setBounds(x, y, ancho, 24);
        panel.add(etiqueta);
        return etiqueta;
    }

    public static JLabel etiqueta(JPanel panel, String texto, int x, int y, int ancho) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(FUENTE_NORMAL);
        etiqueta.setBounds(x, y, ancho, 26);
        panel.add(etiqueta);
        return etiqueta;
    }

    public static JTextField campo(JPanel panel, int x, int y, int ancho) {
        JTextField campo = new JTextField();
        campo.setFont(FUENTE_NORMAL);
        campo.setBounds(x, y, ancho, 26);
        panel.add(campo);
        return campo;
    }

    /** Área de texto de solo lectura dentro de una barra de desplazamiento. */
    public static JTextArea areaTexto(JPanel panel, int x, int y, int ancho, int alto, boolean monoespaciada) {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        if (monoespaciada) {
            area.setFont(FUENTE_MONO);
        } else {
            area.setFont(FUENTE_NORMAL);
        }
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBounds(x, y, ancho, alto);
        panel.add(scroll);
        return area;
    }

    public static int leerEntero(String texto, String nombreCampo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("Escribe " + nombreCampo + ".");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(primeraMayuscula(nombreCampo) + " debe ser un número entero.");
        }
    }

    public static LocalDate leerFecha(String texto) {
        try {
            return LocalDate.parse(texto.trim(), FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("La fecha debe tener el formato dd/mm/aaaa, por ejemplo 29/11/2026.");
        }
    }

    public static void mostrarError(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "No se pudo completar", JOptionPane.ERROR_MESSAGE);
    }

    private static String primeraMayuscula(String texto) {
        return texto.substring(0, 1).toUpperCase() + texto.substring(1);
    }
}
