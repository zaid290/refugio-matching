package ec.udla.refugio.recomendacion;

import ec.udla.refugio.modelo.Adoptante;
import ec.udla.refugio.modelo.Animal;
import ec.udla.refugio.modelo.Compatibilidad;
import ec.udla.refugio.modelo.Formato;
import ec.udla.refugio.modelo.Preferencia;
import ec.udla.refugio.modelo.Temperamento;
import ec.udla.refugio.prioridad.GestorPrioridad;
import ec.udla.refugio.registro.Refugio;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.PriorityQueue;

/**
 * Módulo 3: motor de recomendación (alternativa A del Progreso 1).
 *
 * 1. Recorre la lista de animales (búsqueda secuencial) y descarta a los que
 *    no pasan los filtros duros.
 * 2. Calcula la afinidad de cada candidato con la CalculadoraAfinidad.
 * 3. Si la afinidad es menor que 0,50, el animal no se recomienda.
 * 4. A los demás les suma el bono de prioridad:
 *    puntaje = 0,85 · afinidad + 0,15 · prioridad.
 * 5. Se queda con los N mejores usando una PriorityQueue (min-heap) de tamaño N.
 *
 * Tiempo: O(n · f + n log N), con n animales, f = 6 criterios y N recomendaciones.
 */
public class MotorRecomendacion {
    public static final double UMBRAL_AFINIDAD = 0.50;
    public static final double PESO_AFINIDAD = 0.85;
    public static final double PESO_PRIORIDAD = 0.15;
    public static final int N_MAXIMO = 10;

    private Refugio refugio;
    private CalculadoraAfinidad calculadora;
    private GestorPrioridad gestorPrioridad;
    private int revisados;
    private int descartadosPorFiltro;
    private int bajoUmbral;
    private int candidatos;

    public MotorRecomendacion(Refugio refugio, CalculadoraAfinidad calculadora, GestorPrioridad gestorPrioridad) {
        this.refugio = refugio;
        this.calculadora = calculadora;
        this.gestorPrioridad = gestorPrioridad;
    }

    /**
     * Devuelve los N animales más compatibles, del mejor al peor.
     */
    public ArrayList<Compatibilidad> recomendar(Adoptante adoptante, int n, LocalDate hoy) {
        if (adoptante == null) {
            throw new IllegalArgumentException("Primero completa el perfil del adoptante.");
        }
        if (n < 1 || n > N_MAXIMO) {
            throw new IllegalArgumentException("La cantidad de recomendaciones debe estar entre 1 y " + N_MAXIMO + ".");
        }
        revisados = 0;
        descartadosPorFiltro = 0;
        bajoUmbral = 0;
        candidatos = 0;
        // Min-heap: en la cabeza queda la peor de las N recomendaciones guardadas.
        PriorityQueue<Compatibilidad> cola = new PriorityQueue<Compatibilidad>();
        ArrayList<Animal> animales = refugio.getAnimales();
        for (int i = 0; i < animales.size(); i++) {
            Animal animal = animales.get(i);
            revisados++;
            if (motivoDescarte(animal, adoptante) != null) {
                descartadosPorFiltro++;
            } else {
                Compatibilidad c = evaluar(animal, adoptante, hoy);
                if (c.getAfinidad() < UMBRAL_AFINIDAD) {
                    bajoUmbral++;
                } else {
                    candidatos++;
                    if (cola.size() < n) {
                        cola.add(c);
                    } else if (c.compareTo(cola.peek()) > 0) {
                        cola.poll();
                        cola.add(c);
                    }
                }
            }
        }
        // poll() saca de menor a mayor puntaje; se invierte para mostrar primero al mejor.
        ArrayList<Compatibilidad> deMenorAMayor = new ArrayList<Compatibilidad>();
        while (!cola.isEmpty()) {
            deMenorAMayor.add(cola.poll());
        }
        ArrayList<Compatibilidad> resultado = new ArrayList<Compatibilidad>();
        for (int i = deMenorAMayor.size() - 1; i >= 0; i--) {
            resultado.add(deMenorAMayor.get(i));
        }
        return resultado;
    }

    /**
     * Filtros duros: devuelve el motivo por el que el animal no puede
     * recomendarse a este adoptante, o null si pasa todos.
     */
    public String motivoDescarte(Animal animal, Adoptante adoptante) {
        Preferencia preferencia = adoptante.getPreferencia();
        Temperamento temperamento = animal.getTemperamento();
        if (!animal.esRecomendable()) {
            return "está en estado " + animal.getEstado() + " y solo se recomiendan animales disponibles o devueltos.";
        }
        if (!preferencia.aceptaEspecie(animal.getEspecie())) {
            return "es " + animal.getEspecie().toLowerCase() + " y el adoptante no acepta esa especie.";
        }
        if (adoptante.isTieneNinos() && !temperamento.isSociableNinos()) {
            return "en el hogar hay niños y no es sociable con niños.";
        }
        if (adoptante.isTienePerros() && !temperamento.isSociablePerros()) {
            return "en el hogar hay perros y no es sociable con perros.";
        }
        if (adoptante.isTieneGatos() && !temperamento.isSociableGatos()) {
            return "en el hogar hay gatos y no es sociable con gatos.";
        }
        if (animal.isNecesidadesEspeciales() && !preferencia.isAceptaNecesidadesEspeciales()) {
            return "tiene necesidades especiales y el adoptante no las acepta.";
        }
        return null;
    }

    /** Calcula la compatibilidad de un animal con el adoptante (sin aplicar el umbral). */
    public Compatibilidad evaluar(Animal animal, Adoptante adoptante, LocalDate hoy) {
        double[] similitudes = calculadora.calcularSimilitudes(animal, adoptante);
        double[] pesos = adoptante.getPreferencia().getPesos();
        double afinidad = calculadora.calcularAfinidad(similitudes, pesos);
        double prioridad = gestorPrioridad.calcularIndice(animal, hoy);
        double puntaje = PESO_AFINIDAD * afinidad + PESO_PRIORIDAD * prioridad;
        return new Compatibilidad(animal, adoptante, similitudes, pesos, afinidad, prioridad, puntaje,
                animal.diasEnRefugio(hoy));
    }

    /** Explicación completa de una recomendación: criterios, prioridad y puntaje. */
    public String explicar(Compatibilidad c, LocalDate hoy) {
        Animal animal = c.getAnimal();
        String texto = animal.getId() + " · " + animal.getNombre() + " (" + animal.getEspecie() + ", "
                + animal.getEdadMeses() + " meses, " + c.getDiasEnRefugio() + " días en el refugio)\n\n";
        texto = texto + c.desglose() + "\n\n";
        texto = texto + gestorPrioridad.explicar(animal, hoy) + "\n";
        texto = texto + "Puntaje = 0,85·" + Formato.numero(c.getAfinidad(), 3) + " + 0,15·"
                + Formato.numero(c.getPrioridad(), 3) + " = " + Formato.numero(c.getPuntajeFinal(), 3);
        return texto;
    }

    /**
     * Explica por qué un animal aparece o no en las recomendaciones de este adoptante.
     */
    public String explicarAnimal(String id, Adoptante adoptante, ArrayList<Compatibilidad> recomendados, LocalDate hoy) {
        Animal animal = refugio.obtenerPorId(id);
        String nombre = animal.getNombre() + " (" + animal.getId() + ")";
        String motivo = motivoDescarte(animal, adoptante);
        if (motivo != null) {
            return nombre + " no se recomienda porque " + motivo;
        }
        Compatibilidad c = evaluar(animal, adoptante, hoy);
        if (c.getAfinidad() < UMBRAL_AFINIDAD) {
            return nombre + " pasa los filtros, pero su afinidad (" + Formato.numero(c.getAfinidad(), 3)
                    + ") es menor que el mínimo de " + Formato.numero(UMBRAL_AFINIDAD, 2)
                    + ". No se recomienda aunque su prioridad sea " + Formato.numero(c.getPrioridad(), 3)
                    + ".\n\n" + c.desglose();
        }
        for (int i = 0; i < recomendados.size(); i++) {
            if (recomendados.get(i).getAnimal() == animal) {
                return nombre + " está en el puesto " + (i + 1) + ".\n\n" + explicar(recomendados.get(i), hoy);
            }
        }
        String texto = nombre + " pasa los filtros y la afinidad mínima (puntaje "
                + Formato.numero(c.getPuntajeFinal(), 3) + "), pero no entra entre los mejores";
        if (!recomendados.isEmpty()) {
            Compatibilidad ultimo = recomendados.get(recomendados.size() - 1);
            texto = texto + ": el último puesto tiene " + Formato.numero(ultimo.getPuntajeFinal(), 3);
        }
        return texto + ".\n\n" + explicar(c, hoy);
    }

    public int getRevisados() {
        return revisados;
    }

    public int getDescartadosPorFiltro() {
        return descartadosPorFiltro;
    }

    public int getBajoUmbral() {
        return bajoUmbral;
    }

    public int getCandidatos() {
        return candidatos;
    }
}
