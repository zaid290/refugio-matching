package ec.udla.refugio.modelo;

/**
 * Evaluación de temperamento de un animal. Energía y ansiedad van de 1 (baja) a 5 (alta).
 * No existe sin su animal (composición).
 */
public class Temperamento {
    private int energia;
    private int ansiedad;
    private boolean sociableNinos;
    private boolean sociablePerros;
    private boolean sociableGatos;

    public Temperamento(int energia, int ansiedad, boolean sociableNinos,
                        boolean sociablePerros, boolean sociableGatos) {
        setEnergia(energia);
        setAnsiedad(ansiedad);
        this.sociableNinos = sociableNinos;
        this.sociablePerros = sociablePerros;
        this.sociableGatos = sociableGatos;
    }

    public int getEnergia() {
        return energia;
    }

    public void setEnergia(int energia) {
        if (energia < 1 || energia > 5) {
            throw new IllegalArgumentException("La energía debe estar entre 1 y 5.");
        }
        this.energia = energia;
    }

    public int getAnsiedad() {
        return ansiedad;
    }

    public void setAnsiedad(int ansiedad) {
        if (ansiedad < 1 || ansiedad > 5) {
            throw new IllegalArgumentException("La ansiedad debe estar entre 1 y 5.");
        }
        this.ansiedad = ansiedad;
    }

    public boolean isSociableNinos() {
        return sociableNinos;
    }

    public void setSociableNinos(boolean sociableNinos) {
        this.sociableNinos = sociableNinos;
    }

    public boolean isSociablePerros() {
        return sociablePerros;
    }

    public void setSociablePerros(boolean sociablePerros) {
        this.sociablePerros = sociablePerros;
    }

    public boolean isSociableGatos() {
        return sociableGatos;
    }

    public void setSociableGatos(boolean sociableGatos) {
        this.sociableGatos = sociableGatos;
    }
}
