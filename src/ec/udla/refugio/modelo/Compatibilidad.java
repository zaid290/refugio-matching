package ec.udla.refugio.modelo;

/**
 * Resultado de comparar un animal con un adoptante: la similitud de cada
 * criterio, la afinidad, la prioridad y el puntaje final.
 *
 * Implementa Comparable para que la PriorityQueue del motor sepa cuál es la
 * peor de las recomendaciones guardadas. Se compara por puntaje final
 * (redondeado a 3 decimales, como se muestra); si hay empate, gana el animal
 * con más días en el refugio, y si sigue el empate, el de id menor.
 */
public class Compatibilidad implements Comparable<Compatibilidad> {
    private Animal animal;
    private Adoptante adoptante;
    private double[] similitudes;
    private double[] pesos;
    private double afinidad;
    private double prioridad;
    private double puntajeFinal;
    private long diasEnRefugio;

    public Compatibilidad(Animal animal, Adoptante adoptante, double[] similitudes, double[] pesos,
                          double afinidad, double prioridad, double puntajeFinal, long diasEnRefugio) {
        this.animal = animal;
        this.adoptante = adoptante;
        this.similitudes = similitudes;
        this.pesos = pesos;
        this.afinidad = afinidad;
        this.prioridad = prioridad;
        this.puntajeFinal = puntajeFinal;
        this.diasEnRefugio = diasEnRefugio;
    }

    @Override
    public int compareTo(Compatibilidad otra) {
        long esta = Math.round(puntajeFinal * 1000);
        long laOtra = Math.round(otra.puntajeFinal * 1000);
        if (esta != laOtra) {
            return Long.compare(esta, laOtra);
        }
        if (diasEnRefugio != otra.diasEnRefugio) {
            return Long.compare(diasEnRefugio, otra.diasEnRefugio);
        }
        return otra.animal.getId().compareTo(animal.getId());
    }

    /** Tabla con la similitud, el peso y el aporte de cada criterio. */
    public String desglose() {
        String texto = String.format("%-12s %9s %6s %8s%n", "Criterio", "Similitud", "Peso", "Aporte");
        double sumaPesos = 0;
        Criterio[] criterios = Criterio.values();
        for (int i = 0; i < criterios.length; i++) {
            if (similitudes[i] == Animal.NO_APLICA) {
                texto = texto + String.format("%-12s %s%n", criterios[i].getTexto(), "no aplica a gatos");
            } else {
                double aporte = similitudes[i] * pesos[i];
                sumaPesos = sumaPesos + pesos[i];
                texto = texto + String.format("%-12s %9s %6s %8s%n", criterios[i].getTexto(),
                        Formato.numero(similitudes[i], 2), Formato.numero(pesos[i], 2), Formato.numero(aporte, 3));
            }
        }
        texto = texto + "Afinidad = suma de aportes / " + Formato.numero(sumaPesos, 2) + " = "
                + Formato.numero(afinidad, 3);
        return texto;
    }

    public Animal getAnimal() {
        return animal;
    }

    public Adoptante getAdoptante() {
        return adoptante;
    }

    public double getSimilitud(Criterio criterio) {
        return similitudes[criterio.ordinal()];
    }

    public double getAfinidad() {
        return afinidad;
    }

    public double getPrioridad() {
        return prioridad;
    }

    public double getPuntajeFinal() {
        return puntajeFinal;
    }

    public long getDiasEnRefugio() {
        return diasEnRefugio;
    }
}
