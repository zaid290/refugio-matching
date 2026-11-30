package ec.udla.refugio.persistencia;

import ec.udla.refugio.modelo.Adoptante;
import ec.udla.refugio.modelo.Animal;
import ec.udla.refugio.modelo.Criterio;
import ec.udla.refugio.modelo.EstadoAnimal;
import ec.udla.refugio.modelo.Gato;
import ec.udla.refugio.modelo.Perro;
import ec.udla.refugio.modelo.Preferencia;
import ec.udla.refugio.modelo.Tamano;
import ec.udla.refugio.modelo.Temperamento;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

/**
 * Lee y guarda los datos en archivos CSV separados por punto y coma.
 * Si una línea tiene errores, la salta y anota una advertencia, para que un
 * dato mal escrito no impida abrir el programa.
 */
public class ArchivoCSV {
    public static final String SEPARADOR = ";";
    public static final String CABECERA_ANIMALES = "id;especie;nombre;edad_meses;sexo;estado_salud;"
            + "necesidades_especiales;fecha_ingreso;estado;devoluciones;tamano;paseos_diarios;apto_solo_interior;"
            + "energia;ansiedad;sociable_ninos;sociable_perros;sociable_gatos";
    private static final int COLUMNAS_ANIMALES = 18;
    private static final int COLUMNAS_ADOPTANTES = 25;

    private ArrayList<String> advertencias;

    public ArchivoCSV() {
        advertencias = new ArrayList<String>();
    }

    public ArrayList<Animal> leerAnimales(String ruta) throws IOException {
        ArrayList<Animal> animales = new ArrayList<Animal>();
        Path archivo = Paths.get(ruta);
        if (!Files.exists(archivo)) {
            advertencias.add("No se encontró " + ruta + ". El refugio empieza vacío.");
            return animales;
        }
        BufferedReader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8);
        try {
            String linea = lector.readLine();
            int numero = 1;
            linea = lector.readLine();
            while (linea != null) {
                numero++;
                if (!linea.trim().isEmpty()) {
                    try {
                        animales.add(leerAnimal(linea));
                    } catch (IllegalArgumentException e) {
                        advertencias.add(ruta + ", línea " + numero + ": " + e.getMessage());
                    } catch (DateTimeParseException e) {
                        advertencias.add(ruta + ", línea " + numero + ": la fecha debe tener el formato aaaa-mm-dd.");
                    }
                }
                linea = lector.readLine();
            }
        } finally {
            lector.close();
        }
        return animales;
    }

    private Animal leerAnimal(String linea) {
        String[] c = linea.split(SEPARADOR, -1);
        if (c.length != COLUMNAS_ANIMALES) {
            throw new IllegalArgumentException("tiene " + c.length + " columnas y se esperaban " + COLUMNAS_ANIMALES + ".");
        }
        Temperamento temperamento = new Temperamento(leerEntero(c[13], "energía"), leerEntero(c[14], "ansiedad"),
                leerSiNo(c[15]), leerSiNo(c[16]), leerSiNo(c[17]));
        String nombre = c[2];
        int edad = leerEntero(c[3], "edad");
        if (c[4].trim().length() != 1) {
            throw new IllegalArgumentException("el sexo debe ser M o H.");
        }
        char sexo = c[4].trim().toUpperCase().charAt(0);
        LocalDate fecha = LocalDate.parse(c[7].trim());
        Animal animal;
        if (c[1].trim().equalsIgnoreCase("Perro")) {
            animal = new Perro(nombre, edad, sexo, c[5], leerSiNo(c[6]), fecha, temperamento,
                    Tamano.desdeTexto(c[10]), leerSiNo(c[11]));
        } else if (c[1].trim().equalsIgnoreCase("Gato")) {
            animal = new Gato(nombre, edad, sexo, c[5], leerSiNo(c[6]), fecha, temperamento, leerSiNo(c[12]));
        } else {
            throw new IllegalArgumentException("la especie debe ser Perro o Gato.");
        }
        animal.cargarDatosGuardados(c[0].trim(), EstadoAnimal.desdeTexto(c[8]), leerEntero(c[9], "devoluciones"));
        return animal;
    }

    public void guardarAnimales(String ruta, ArrayList<Animal> animales) throws IOException {
        Path archivo = Paths.get(ruta);
        if (archivo.getParent() != null) {
            Files.createDirectories(archivo.getParent());
        }
        BufferedWriter escritor = Files.newBufferedWriter(archivo, StandardCharsets.UTF_8);
        try {
            escritor.write(CABECERA_ANIMALES);
            escritor.newLine();
            for (int i = 0; i < animales.size(); i++) {
                escritor.write(lineaAnimal(animales.get(i)));
                escritor.newLine();
            }
        } finally {
            escritor.close();
        }
    }

    private String lineaAnimal(Animal a) {
        String tamano = "";
        String paseos = "";
        String interior = "";
        if (a instanceof Perro) {
            Perro p = (Perro) a;
            tamano = p.getTamano().name();
            paseos = siNo(p.isNecesitaPaseosDiarios());
        } else {
            interior = siNo(((Gato) a).isAptoSoloInterior());
        }
        return a.getId() + SEPARADOR + a.getEspecie() + SEPARADOR + a.getNombre() + SEPARADOR + a.getEdadMeses()
                + SEPARADOR + a.getSexo() + SEPARADOR + a.getEstadoSalud() + SEPARADOR + siNo(a.isNecesidadesEspeciales())
                + SEPARADOR + a.getFechaIngreso() + SEPARADOR + a.getEstado().name() + SEPARADOR + a.getNumDevoluciones()
                + SEPARADOR + tamano + SEPARADOR + paseos + SEPARADOR + interior
                + SEPARADOR + a.getTemperamento().getEnergia() + SEPARADOR + a.getTemperamento().getAnsiedad()
                + SEPARADOR + siNo(a.getTemperamento().isSociableNinos())
                + SEPARADOR + siNo(a.getTemperamento().isSociablePerros())
                + SEPARADOR + siNo(a.getTemperamento().isSociableGatos());
    }

    /** Lee los adoptantes de ejemplo que se usan para probar las recomendaciones. */
    public ArrayList<Adoptante> leerAdoptantes(String ruta) throws IOException {
        ArrayList<Adoptante> adoptantes = new ArrayList<Adoptante>();
        Path archivo = Paths.get(ruta);
        if (!Files.exists(archivo)) {
            advertencias.add("No se encontró " + ruta + ". No habrá adoptantes de ejemplo.");
            return adoptantes;
        }
        BufferedReader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8);
        try {
            String linea = lector.readLine();
            int numero = 1;
            linea = lector.readLine();
            while (linea != null) {
                numero++;
                if (!linea.trim().isEmpty()) {
                    try {
                        adoptantes.add(leerAdoptante(linea));
                    } catch (IllegalArgumentException e) {
                        advertencias.add(ruta + ", línea " + numero + ": " + e.getMessage());
                    }
                }
                linea = lector.readLine();
            }
        } finally {
            lector.close();
        }
        return adoptantes;
    }

    private Adoptante leerAdoptante(String linea) {
        String[] c = linea.split(SEPARADOR, -1);
        if (c.length != COLUMNAS_ADOPTANTES) {
            throw new IllegalArgumentException("tiene " + c.length + " columnas y se esperaban " + COLUMNAS_ADOPTANTES + ".");
        }
        int[] importancias = new int[Criterio.values().length];
        for (int i = 0; i < importancias.length; i++) {
            importancias[i] = leerEntero(c[19 + i], "importancia");
        }
        Preferencia preferencia = new Preferencia(leerSiNo(c[10]), leerSiNo(c[11]), leerEntero(c[12], "edad mínima"),
                leerEntero(c[13], "edad máxima"), leerSiNo(c[14]), leerSiNo(c[15]), leerSiNo(c[16]),
                leerEntero(c[17], "energía deseada"), leerSiNo(c[18]), importancias);
        return new Adoptante(c[0], c[1], c[2], c[3], leerSiNo(c[4]), leerEntero(c[5], "horas fuera de casa"),
                leerSiNo(c[6]), leerSiNo(c[7]), leerSiNo(c[8]), leerSiNo(c[9]), preferencia);
    }

    private int leerEntero(String texto, String campo) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("el campo " + campo + " debe ser un número entero.");
        }
    }

    private boolean leerSiNo(String texto) {
        String t = texto.trim().toLowerCase();
        if (t.equals("si") || t.equals("sí")) {
            return true;
        } else if (t.equals("no")) {
            return false;
        }
        throw new IllegalArgumentException("se esperaba si o no y se encontró \"" + texto + "\".");
    }

    private String siNo(boolean valor) {
        if (valor) {
            return "si";
        }
        return "no";
    }

    public ArrayList<String> getAdvertencias() {
        return advertencias;
    }
}
