package ec.udla.refugio.registro;

import ec.udla.refugio.modelo.Animal;
import ec.udla.refugio.modelo.CambioFicha;
import ec.udla.refugio.modelo.EstadoAnimal;
import ec.udla.refugio.modelo.Tamano;
import ec.udla.refugio.modelo.Perro;

import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;

/**
 * Módulo 1: registro de animales.
 *
 * Los animales se guardan en una lista (ArrayList) ordenada por id. Como el id
 * es correlativo (A0001, A0002, ...) y cada animal nuevo se agrega al final,
 * la lista queda ordenada sola y se puede buscar con búsqueda binaria. Los
 * animales no se borran: cambian de estado, así la lista nunca se desordena.
 *
 * Las ediciones de las fichas se guardan en una pila (ArrayDeque) para poder
 * deshacer la última. La pila guarda como máximo 20 cambios.
 */
public class Refugio {
    public static final int MAX_CAMBIOS = 20;

    private String nombre;
    private int capacidadMaxima;
    private ArrayList<Animal> animales;
    private ArrayDeque<CambioFicha> cambios;
    private int siguienteNumero;
    private int ultimasComparaciones;
    private int ultimosRevisados;

    public Refugio(String nombre, int capacidadMaxima) {
        if (capacidadMaxima < 1) {
            throw new IllegalArgumentException("La capacidad del refugio debe ser al menos 1.");
        }
        this.nombre = nombre;
        this.capacidadMaxima = capacidadMaxima;
        this.animales = new ArrayList<Animal>();
        this.cambios = new ArrayDeque<CambioFicha>();
        this.siguienteNumero = 1;
    }

    /**
     * Carga los animales leídos del CSV. Comprueba que vengan ordenados por id,
     * porque la búsqueda binaria lo necesita.
     */
    public void cargarAnimales(ArrayList<Animal> lista) {
        for (int i = 1; i < lista.size(); i++) {
            if (lista.get(i - 1).getId().compareTo(lista.get(i).getId()) >= 0) {
                throw new IllegalArgumentException("Los animales del archivo no están ordenados por id: "
                        + lista.get(i - 1).getId() + " está antes de " + lista.get(i).getId() + ".");
            }
        }
        animales = new ArrayList<Animal>(lista);
        cambios.clear();
        siguienteNumero = 1;
        if (!animales.isEmpty()) {
            String ultimo = animales.get(animales.size() - 1).getId();
            siguienteNumero = Integer.parseInt(ultimo.substring(1)) + 1;
        }
    }

    /**
     * Registra un animal nuevo: valida la capacidad y la fecha, le asigna el
     * siguiente id y lo agrega al final de la lista. O(1).
     */
    public Animal registrarAnimal(Animal animal, LocalDate hoy) {
        if (ocupacionActual() >= capacidadMaxima) {
            throw new IllegalStateException("El refugio está lleno (" + ocupacionActual() + " de "
                    + capacidadMaxima + " lugares ocupados). No se puede registrar otro animal.");
        }
        if (animal.getFechaIngreso().isAfter(hoy)) {
            throw new IllegalArgumentException("La fecha de ingreso no puede ser posterior a hoy.");
        }
        animal.asignarId(String.format("A%04d", siguienteNumero));
        siguienteNumero++;
        animales.add(animal);
        return animal;
    }

    /**
     * Búsqueda binaria por id sobre la lista ordenada. O(log n).
     * Devuelve null si no existe. Guarda cuántas comparaciones hizo.
     */
    public Animal buscarPorId(String id) {
        String buscado = normalizarId(id);
        ultimasComparaciones = 0;
        int inicio = 0;
        int fin = animales.size() - 1;
        while (inicio <= fin) {
            int medio = (inicio + fin) / 2;
            ultimasComparaciones++;
            int comparacion = animales.get(medio).getId().compareTo(buscado);
            if (comparacion == 0) {
                return animales.get(medio);
            } else if (comparacion < 0) {
                inicio = medio + 1;
            } else {
                fin = medio - 1;
            }
        }
        return null;
    }

    /** Igual que buscarPorId, pero lanza un error si el animal no existe. */
    public Animal obtenerPorId(String id) {
        Animal animal = buscarPorId(id);
        if (animal == null) {
            throw new IllegalArgumentException("No existe un animal con id " + normalizarId(id) + ".");
        }
        return animal;
    }

    /**
     * Búsqueda secuencial con filtros. O(n): revisa todos los animales.
     * especie: "Perro", "Gato" o null para todas; tamano y estado: null para todos.
     */
    public ArrayList<Animal> filtrar(String especie, int edadMin, int edadMax, Tamano tamano, EstadoAnimal estado) {
        if (edadMin < 0 || edadMax < edadMin) {
            throw new IllegalArgumentException("Revisa el rango de edad: el mínimo no puede ser negativo ni mayor que el máximo.");
        }
        ArrayList<Animal> resultado = new ArrayList<Animal>();
        ultimosRevisados = 0;
        for (int i = 0; i < animales.size(); i++) {
            Animal a = animales.get(i);
            ultimosRevisados++;
            boolean cumple = true;
            if (especie != null && !a.getEspecie().equals(especie)) {
                cumple = false;
            }
            if (a.getEdadMeses() < edadMin || a.getEdadMeses() > edadMax) {
                cumple = false;
            }
            if (tamano != null) {
                if (!(a instanceof Perro) || ((Perro) a).getTamano() != tamano) {
                    cumple = false;
                }
            }
            if (estado != null && a.getEstado() != estado) {
                cumple = false;
            }
            if (cumple) {
                resultado.add(a);
            }
        }
        return resultado;
    }

    /**
     * Edita un campo de la ficha y apila el valor anterior. O(1).
     */
    public CambioFicha editarFicha(String id, String campo, String nuevoValor) {
        Animal animal = obtenerPorId(id);
        String anterior = animal.leerCampo(campo);
        animal.escribirCampo(campo, nuevoValor);
        String nuevo = animal.leerCampo(campo);
        if (nuevo.equals(anterior)) {
            throw new IllegalArgumentException("El campo " + campo + " ya tiene el valor " + anterior + ".");
        }
        CambioFicha cambio = new CambioFicha(animal, campo, anterior, nuevo);
        cambios.push(cambio);
        if (cambios.size() > MAX_CAMBIOS) {
            cambios.removeLast();
        }
        return cambio;
    }

    /**
     * Deshace la última edición: desapila el cambio (LIFO) y restaura el valor anterior. O(1).
     */
    public CambioFicha deshacerUltimoCambio() {
        if (cambios.isEmpty()) {
            throw new IllegalStateException("No hay cambios para deshacer.");
        }
        CambioFicha cambio = cambios.pop();
        cambio.getAnimal().escribirCampo(cambio.getCampo(), cambio.getValorAnterior());
        return cambio;
    }

    /**
     * Cambia el estado de adopción. No se guarda en la pila: en el Progreso 3
     * estos cambios los hará el Módulo 5 al resolver las solicitudes.
     */
    public void cambiarEstado(String id, EstadoAnimal nuevo) {
        Animal animal = obtenerPorId(id);
        if (nuevo != EstadoAnimal.ADOPTADO && animal.getEstado() == EstadoAnimal.ADOPTADO
                && ocupacionActual() >= capacidadMaxima) {
            throw new IllegalStateException("El refugio está lleno: no hay lugar para recibir de vuelta a "
                    + animal.getNombre() + ".");
        }
        animal.cambiarEstado(nuevo);
    }

    /** Animales que están físicamente en el refugio (todos menos los adoptados). */
    public int ocupacionActual() {
        int ocupados = 0;
        for (int i = 0; i < animales.size(); i++) {
            if (animales.get(i).getEstado() != EstadoAnimal.ADOPTADO) {
                ocupados++;
            }
        }
        return ocupados;
    }

    /** Cambios de la pila, del más reciente al más antiguo. */
    public ArrayList<CambioFicha> verCambios() {
        ArrayList<CambioFicha> lista = new ArrayList<CambioFicha>();
        Iterator<CambioFicha> it = cambios.iterator();
        while (it.hasNext()) {
            lista.add(it.next());
        }
        return lista;
    }

    private String normalizarId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Escribe el id del animal, por ejemplo A0003.");
        }
        String limpio = id.trim().toUpperCase();
        boolean formatoValido = limpio.length() == 5 && limpio.charAt(0) == 'A';
        for (int i = 1; i < limpio.length() && formatoValido; i++) {
            if (!Character.isDigit(limpio.charAt(i))) {
                formatoValido = false;
            }
        }
        if (!formatoValido) {
            throw new IllegalArgumentException("El id debe tener el formato A0001 (una A y cuatro dígitos).");
        }
        return limpio;
    }

    /** Copia de la lista de animales, ordenada por id. */
    public ArrayList<Animal> getAnimales() {
        return new ArrayList<Animal>(animales);
    }

    public int cantidadAnimales() {
        return animales.size();
    }

    public int cantidadCambios() {
        return cambios.size();
    }

    public String getNombre() {
        return nombre;
    }

    public int getCapacidadMaxima() {
        return capacidadMaxima;
    }

    public int getUltimasComparaciones() {
        return ultimasComparaciones;
    }

    public int getUltimosRevisados() {
        return ultimosRevisados;
    }
}
