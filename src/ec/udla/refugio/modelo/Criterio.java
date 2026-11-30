package ec.udla.refugio.modelo;

/**
 * Los seis criterios del puntaje de afinidad. Su posición (ordinal) es la
 * posición que ocupan en el arreglo de pesos y en el arreglo de similitudes.
 */
public enum Criterio {
    EDAD("Edad", 4),
    TAMANO("Tamaño", 3),
    ENERGIA("Energía", 4),
    VIVIENDA("Vivienda", 4),
    CONVIVENCIA("Convivencia", 3),
    EXPERIENCIA("Experiencia", 2);

    private final String texto;
    private final int importanciaPorDefecto;

    Criterio(String texto, int importanciaPorDefecto) {
        this.texto = texto;
        this.importanciaPorDefecto = importanciaPorDefecto;
    }

    public String getTexto() {
        return texto;
    }

    /**
     * Importancia de 0 a 5. Con los valores por defecto (4, 3, 4, 4, 3, 2), que suman 20,
     * los pesos quedan en 0,20; 0,15; 0,20; 0,20; 0,15 y 0,10.
     */
    public int getImportanciaPorDefecto() {
        return importanciaPorDefecto;
    }

    @Override
    public String toString() {
        return texto;
    }
}
