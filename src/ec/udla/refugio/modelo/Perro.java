package ec.udla.refugio.modelo;

import java.time.LocalDate;

/**
 * Perro del refugio. Es senior desde los 7 años (84 meses).
 */
public class Perro extends Animal {
    public static final int EDAD_SENIOR_MESES = 84;

    private Tamano tamano;
    private boolean necesitaPaseosDiarios;

    public Perro(String nombre, int edadMeses, char sexo, String estadoSalud, boolean necesidadesEspeciales,
                 LocalDate fechaIngreso, Temperamento temperamento, Tamano tamano, boolean necesitaPaseosDiarios) {
        super(nombre, edadMeses, sexo, estadoSalud, necesidadesEspeciales, fechaIngreso, temperamento);
        if (tamano == null) {
            throw new IllegalArgumentException("Elige el tamaño del perro.");
        }
        this.tamano = tamano;
        this.necesitaPaseosDiarios = necesitaPaseosDiarios;
    }

    @Override
    public String getEspecie() {
        return "Perro";
    }

    @Override
    public boolean esSenior() {
        return getEdadMeses() >= EDAD_SENIOR_MESES;
    }

    /** Un perro grande o con energía 4 o 5 necesita espacio exterior. */
    @Override
    public boolean requiereEspacioExterior() {
        return tamano == Tamano.GRANDE || getTemperamento().getEnergia() >= 4;
    }

    @Override
    protected String detalleEspecie() {
        return "Tamaño: " + tamano + " · Paseos diarios: " + siNo(necesitaPaseosDiarios).toLowerCase();
    }

    public Tamano getTamano() {
        return tamano;
    }

    public boolean isNecesitaPaseosDiarios() {
        return necesitaPaseosDiarios;
    }
}
