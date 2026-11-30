package ec.udla.refugio.prioridad;

import ec.udla.refugio.modelo.Animal;
import ec.udla.refugio.modelo.Formato;

import java.time.LocalDate;

/**
 * Módulo 4 (parte implementada en el Progreso 2): índice de prioridad de un
 * animal, de 0 a 1. El motor de recomendación lo suma como bono a los
 * animales que ya son compatibles.
 *
 * Índice = 0,7 · min(1, días / 180) + 0,2 · senior + 0,1 · min(1, devoluciones)
 *
 * Los días pesan más porque el objetivo del módulo es acortar las estadías
 * largas. Ser senior suma porque los animales mayores esperan más para ser
 * adoptados. Una devolución suma poco: el animal ya tuvo un intento fallido,
 * pero la compatibilidad la decide la afinidad, no la prioridad. Desde los
 * 180 días el factor de días ya vale 1, para que un animal con 400 días no
 * deje en cero a todos los demás.
 */
public class GestorPrioridad {
    public static final double PESO_DIAS = 0.7;
    public static final double PESO_SENIOR = 0.2;
    public static final double PESO_DEVOLUCIONES = 0.1;
    public static final int DIAS_TOPE = 180;

    public double calcularIndice(Animal animal, LocalDate hoy) {
        double factorDias = Math.min(1.0, animal.diasEnRefugio(hoy) / (double) DIAS_TOPE);
        double factorSenior = 0;
        if (animal.esSenior()) {
            factorSenior = 1;
        }
        double factorDevoluciones = Math.min(1, animal.getNumDevoluciones());
        return PESO_DIAS * factorDias + PESO_SENIOR * factorSenior + PESO_DEVOLUCIONES * factorDevoluciones;
    }

    /** Cálculo del índice paso a paso, para mostrarlo en pantalla. */
    public String explicar(Animal animal, LocalDate hoy) {
        int senior = 0;
        if (animal.esSenior()) {
            senior = 1;
        }
        return "Prioridad = 0,7·min(1; " + animal.diasEnRefugio(hoy) + "/" + DIAS_TOPE + ") + 0,2·" + senior
                + " + 0,1·min(1; " + animal.getNumDevoluciones() + ")\n          = "
                + Formato.numero(calcularIndice(animal, hoy), 3);
    }
}
