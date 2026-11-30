package ec.udla.refugio.modelo;

/**
 * Estados de un animal dentro del ciclo de adopción.
 *
 * Cambios permitidos:
 * DISPONIBLE -> EN_PROCESO
 * EN_PROCESO -> ADOPTADO o DISPONIBLE (si la solicitud se rechaza)
 * ADOPTADO   -> DEVUELTO
 * DEVUELTO   -> EN_PROCESO o DISPONIBLE
 */
public enum EstadoAnimal {
    DISPONIBLE("Disponible"),
    EN_PROCESO("En proceso"),
    ADOPTADO("Adoptado"),
    DEVUELTO("Devuelto");

    private final String texto;

    EstadoAnimal(String texto) {
        this.texto = texto;
    }

    public String getTexto() {
        return texto;
    }

    /**
     * Indica si se puede pasar de este estado al estado nuevo.
     */
    public boolean puedeCambiarA(EstadoAnimal nuevo) {
        if (this == DISPONIBLE) {
            return nuevo == EN_PROCESO;
        } else if (this == EN_PROCESO) {
            return nuevo == ADOPTADO || nuevo == DISPONIBLE;
        } else if (this == ADOPTADO) {
            return nuevo == DEVUELTO;
        } else {
            return nuevo == EN_PROCESO || nuevo == DISPONIBLE;
        }
    }

    /**
     * Solo los animales disponibles o devueltos pueden recomendarse.
     */
    public boolean esRecomendable() {
        return this == DISPONIBLE || this == DEVUELTO;
    }

    /**
     * Busca el estado a partir de su texto o de su nombre ("En proceso" o "EN_PROCESO").
     */
    public static EstadoAnimal desdeTexto(String texto) {
        EstadoAnimal[] estados = values();
        for (int i = 0; i < estados.length; i++) {
            if (estados[i].texto.equalsIgnoreCase(texto.trim()) || estados[i].name().equalsIgnoreCase(texto.trim())) {
                return estados[i];
            }
        }
        throw new IllegalArgumentException("Estado desconocido: " + texto);
    }

    @Override
    public String toString() {
        return texto;
    }
}
