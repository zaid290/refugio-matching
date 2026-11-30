package ec.udla.refugio.modelo;

/**
 * Lo que el adoptante busca en un animal y cuánto le importa cada criterio.
 * No existe sin su adoptante (composición).
 *
 * Las importancias (0 a 5) se convierten en pesos que suman 1. Como siempre
 * son seis criterios, se guardan en arreglos de tamaño fijo y se accede a
 * cada uno con Criterio.ordinal().
 */
public class Preferencia {
    public static final int IMPORTANCIA_MAXIMA = 5;

    private boolean aceptaPerros;
    private boolean aceptaGatos;
    private int edadMinMeses;
    private int edadMaxMeses;
    private boolean[] tamanosAceptados;
    private int energiaDeseada;
    private boolean aceptaNecesidadesEspeciales;
    private int[] importancias;
    private double[] pesos;

    public Preferencia(boolean aceptaPerros, boolean aceptaGatos, int edadMinMeses, int edadMaxMeses,
                       boolean aceptaPequeno, boolean aceptaMediano, boolean aceptaGrande,
                       int energiaDeseada, boolean aceptaNecesidadesEspeciales, int[] importancias) {
        if (!aceptaPerros && !aceptaGatos) {
            throw new IllegalArgumentException("Elige al menos una especie: perros o gatos.");
        }
        if (edadMinMeses < 0) {
            throw new IllegalArgumentException("La edad mínima no puede ser negativa.");
        }
        if (edadMaxMeses > Animal.EDAD_MAXIMA_MESES) {
            throw new IllegalArgumentException("La edad máxima puede ser de hasta " + Animal.EDAD_MAXIMA_MESES + " meses.");
        }
        if (edadMinMeses > edadMaxMeses) {
            throw new IllegalArgumentException("La edad mínima no puede ser mayor que la máxima.");
        }
        if (aceptaPerros && !aceptaPequeno && !aceptaMediano && !aceptaGrande) {
            throw new IllegalArgumentException("Si acepta perros, elige al menos un tamaño.");
        }
        if (energiaDeseada < 1 || energiaDeseada > 5) {
            throw new IllegalArgumentException("La energía deseada debe estar entre 1 y 5.");
        }
        this.aceptaPerros = aceptaPerros;
        this.aceptaGatos = aceptaGatos;
        this.edadMinMeses = edadMinMeses;
        this.edadMaxMeses = edadMaxMeses;
        this.tamanosAceptados = new boolean[Tamano.values().length];
        this.tamanosAceptados[Tamano.PEQUENO.ordinal()] = aceptaPequeno;
        this.tamanosAceptados[Tamano.MEDIANO.ordinal()] = aceptaMediano;
        this.tamanosAceptados[Tamano.GRANDE.ordinal()] = aceptaGrande;
        this.energiaDeseada = energiaDeseada;
        this.aceptaNecesidadesEspeciales = aceptaNecesidadesEspeciales;
        setImportancias(importancias);
    }

    /** Guarda las importancias y recalcula los pesos para que sumen 1. */
    public void setImportancias(int[] importancias) {
        int cantidad = Criterio.values().length;
        if (importancias == null || importancias.length != cantidad) {
            throw new IllegalArgumentException("Se necesitan las importancias de los " + cantidad + " criterios.");
        }
        int suma = 0;
        for (int i = 0; i < cantidad; i++) {
            if (importancias[i] < 0 || importancias[i] > IMPORTANCIA_MAXIMA) {
                throw new IllegalArgumentException("Cada importancia va de 0 a " + IMPORTANCIA_MAXIMA + ".");
            }
            suma = suma + importancias[i];
        }
        if (suma == 0) {
            throw new IllegalArgumentException("Al menos un criterio debe tener importancia mayor que 0.");
        }
        this.importancias = new int[cantidad];
        this.pesos = new double[cantidad];
        for (int i = 0; i < cantidad; i++) {
            this.importancias[i] = importancias[i];
            this.pesos[i] = (double) importancias[i] / suma;
        }
    }

    public boolean aceptaEspecie(String especie) {
        if (especie.equals("Perro")) {
            return aceptaPerros;
        }
        return aceptaGatos;
    }

    public boolean aceptaTamano(Tamano tamano) {
        return tamanosAceptados[tamano.ordinal()];
    }

    public double getPeso(Criterio criterio) {
        return pesos[criterio.ordinal()];
    }

    /** Copia del arreglo de pesos, en el orden de Criterio. */
    public double[] getPesos() {
        double[] copia = new double[pesos.length];
        for (int i = 0; i < pesos.length; i++) {
            copia[i] = pesos[i];
        }
        return copia;
    }

    public int getImportancia(Criterio criterio) {
        return importancias[criterio.ordinal()];
    }

    public boolean isAceptaPerros() {
        return aceptaPerros;
    }

    public boolean isAceptaGatos() {
        return aceptaGatos;
    }

    public int getEdadMinMeses() {
        return edadMinMeses;
    }

    public int getEdadMaxMeses() {
        return edadMaxMeses;
    }

    public int getEnergiaDeseada() {
        return energiaDeseada;
    }

    public boolean isAceptaNecesidadesEspeciales() {
        return aceptaNecesidadesEspeciales;
    }
}
