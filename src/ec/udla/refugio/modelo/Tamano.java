package ec.udla.refugio.modelo;

/**
 * Tamaño de un perro. El orden (pequeño, mediano, grande) sirve para saber
 * si dos tamaños son vecinos.
 */
public enum Tamano {
    PEQUENO("Pequeño"),
    MEDIANO("Mediano"),
    GRANDE("Grande");

    private final String texto;

    Tamano(String texto) {
        this.texto = texto;
    }

    public String getTexto() {
        return texto;
    }

    /**
     * Dos tamaños son vecinos si están uno junto al otro: pequeño-mediano o mediano-grande.
     */
    public boolean esVecino(Tamano otro) {
        return Math.abs(this.ordinal() - otro.ordinal()) == 1;
    }

    /**
     * Busca el tamaño a partir de su texto o de su nombre ("Pequeño" o "PEQUENO").
     */
    public static Tamano desdeTexto(String texto) {
        Tamano[] tamanos = values();
        for (int i = 0; i < tamanos.length; i++) {
            if (tamanos[i].texto.equalsIgnoreCase(texto.trim()) || tamanos[i].name().equalsIgnoreCase(texto.trim())) {
                return tamanos[i];
            }
        }
        throw new IllegalArgumentException("Tamaño desconocido: " + texto);
    }

    @Override
    public String toString() {
        return texto;
    }
}
