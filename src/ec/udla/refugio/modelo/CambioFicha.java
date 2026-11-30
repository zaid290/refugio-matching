package ec.udla.refugio.modelo;

/**
 * Una edición de la ficha de un animal. Se guarda en la pila de cambios del
 * Refugio para poder deshacerla.
 */
public class CambioFicha {
    private Animal animal;
    private String campo;
    private String valorAnterior;
    private String valorNuevo;

    public CambioFicha(Animal animal, String campo, String valorAnterior, String valorNuevo) {
        this.animal = animal;
        this.campo = campo;
        this.valorAnterior = valorAnterior;
        this.valorNuevo = valorNuevo;
    }

    public Animal getAnimal() {
        return animal;
    }

    public String getCampo() {
        return campo;
    }

    public String getValorAnterior() {
        return valorAnterior;
    }

    public String getValorNuevo() {
        return valorNuevo;
    }

    @Override
    public String toString() {
        return animal.getId() + " · " + campo + ": " + valorAnterior + " → " + valorNuevo;
    }
}
