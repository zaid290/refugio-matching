package ec.udla.refugio.modelo;

import java.time.LocalDate;

/**
 * Gato del refugio. Es senior desde los 10 años (120 meses). El criterio de
 * tamaño no se usa con gatos.
 */
public class Gato extends Animal {
    public static final int EDAD_SENIOR_MESES = 120;
    /** Similitud de vivienda para un gato que necesita salir en un hogar sin patio. */
    public static final double VIVIENDA_SIN_PATIO = 0.5;

    private boolean aptoSoloInterior;

    public Gato(String nombre, int edadMeses, char sexo, String estadoSalud, boolean necesidadesEspeciales,
                LocalDate fechaIngreso, Temperamento temperamento, boolean aptoSoloInterior) {
        super(nombre, edadMeses, sexo, estadoSalud, necesidadesEspeciales, fechaIngreso, temperamento);
        this.aptoSoloInterior = aptoSoloInterior;
    }

    @Override
    public String getEspecie() {
        return "Gato";
    }

    @Override
    public boolean esSenior() {
        return getEdadMeses() >= EDAD_SENIOR_MESES;
    }

    /** Un gato que no es apto solo para interior necesita salir. */
    @Override
    public boolean requiereEspacioExterior() {
        return !aptoSoloInterior;
    }

    @Override
    public double similitudVivienda(boolean hogarConPatio) {
        if (!requiereEspacioExterior() || hogarConPatio) {
            return 1.0;
        }
        return VIVIENDA_SIN_PATIO;
    }

    @Override
    public double similitudTamano(Preferencia preferencia) {
        return NO_APLICA;
    }

    @Override
    protected String detalleEspecie() {
        return "Apto solo para interior: " + siNo(aptoSoloInterior).toLowerCase();
    }

    public boolean isAptoSoloInterior() {
        return aptoSoloInterior;
    }
}
