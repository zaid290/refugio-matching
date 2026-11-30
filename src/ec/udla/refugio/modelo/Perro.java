package ec.udla.refugio.modelo;

import java.time.LocalDate;

/**
 * Perro del refugio. Es senior desde los 7 años (84 meses).
 */
public class Perro extends Animal {
    public static final int EDAD_SENIOR_MESES = 84;
    /** Similitud de vivienda para un perro que necesita espacio exterior en un hogar sin patio. */
    public static final double VIVIENDA_SIN_PATIO = 0.3;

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
    public double similitudVivienda(boolean hogarConPatio) {
        if (!requiereEspacioExterior() || hogarConPatio) {
            return 1.0;
        }
        return VIVIENDA_SIN_PATIO;
    }

    /** 1 si el tamaño está entre los aceptados, 0,5 si es vecino de uno aceptado y 0 si no. */
    @Override
    public double similitudTamano(Preferencia preferencia) {
        if (preferencia.aceptaTamano(tamano)) {
            return 1.0;
        }
        Tamano[] tamanos = Tamano.values();
        for (int i = 0; i < tamanos.length; i++) {
            if (preferencia.aceptaTamano(tamanos[i]) && tamano.esVecino(tamanos[i])) {
                return 0.5;
            }
        }
        return 0.0;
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
