package ec.udla.refugio.modelo;

import java.time.LocalDate;

/**
 * Gato del refugio. Es senior desde los 10 años (120 meses).
 */
public class Gato extends Animal {
    public static final int EDAD_SENIOR_MESES = 120;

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
    protected String detalleEspecie() {
        return "Apto solo para interior: " + siNo(aptoSoloInterior).toLowerCase();
    }

    public boolean isAptoSoloInterior() {
        return aptoSoloInterior;
    }
}
