package ec.udla.refugio;

import ec.udla.refugio.interfaz.VentanaPrincipal;

/**
 * Punto de entrada de Refugio Matching, sistema de recomendación y matching
 * para la adopción de mascotas en un refugio de Quito.
 *
 * Progreso 2: Módulo 1 (registro de animales) y Módulo 3 (motor de
 * recomendación, con el índice de prioridad del Módulo 4), con interfaz
 * gráfica en Swing.
 *
 * Se ejecuta desde la carpeta del proyecto para que encuentre data/animales.csv
 * y data/adoptantes.csv.
 */
public class App {
    public static void main(String[] args) {
        VentanaPrincipal ventana = new VentanaPrincipal();
        ventana.setVisible(true);
    }
}
