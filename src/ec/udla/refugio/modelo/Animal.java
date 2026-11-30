package ec.udla.refugio.modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Ficha de un animal del refugio. Es abstracta porque algunas reglas cambian
 * según la especie (Perro o Gato): cuándo es senior, si necesita espacio
 * exterior y cómo se calculan los criterios de vivienda y tamaño.
 */
public abstract class Animal {
    /** Valor que devuelve un criterio que no aplica a la especie. */
    public static final double NO_APLICA = -1;
    public static final int EDAD_MAXIMA_MESES = 300;
    public static final int LARGO_MAXIMO_NOMBRE = 30;

    public static final String CAMPO_SALUD = "Estado de salud";
    public static final String CAMPO_NECESIDADES = "Necesidades especiales";
    public static final String CAMPO_ENERGIA = "Energía";
    public static final String CAMPO_ANSIEDAD = "Ansiedad";
    public static final String CAMPO_SOCIABLE_NINOS = "Sociable con niños";
    public static final String CAMPO_SOCIABLE_PERROS = "Sociable con perros";
    public static final String CAMPO_SOCIABLE_GATOS = "Sociable con gatos";
    public static final String[] CAMPOS_EDITABLES = {CAMPO_SALUD, CAMPO_NECESIDADES, CAMPO_ENERGIA,
            CAMPO_ANSIEDAD, CAMPO_SOCIABLE_NINOS, CAMPO_SOCIABLE_PERROS, CAMPO_SOCIABLE_GATOS};
    public static final String[] ESTADOS_SALUD = {"Sano", "En tratamiento", "Crónico"};

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private String id;
    private String nombre;
    private int edadMeses;
    private char sexo;
    private String estadoSalud;
    private boolean necesidadesEspeciales;
    private LocalDate fechaIngreso;
    private EstadoAnimal estado;
    private int numDevoluciones;
    private Temperamento temperamento;

    public Animal(String nombre, int edadMeses, char sexo, String estadoSalud,
                  boolean necesidadesEspeciales, LocalDate fechaIngreso, Temperamento temperamento) {
        setNombre(nombre);
        setEdadMeses(edadMeses);
        setSexo(sexo);
        setEstadoSalud(estadoSalud);
        this.necesidadesEspeciales = necesidadesEspeciales;
        if (fechaIngreso == null) {
            throw new IllegalArgumentException("Falta la fecha de ingreso.");
        }
        this.fechaIngreso = fechaIngreso;
        if (temperamento == null) {
            throw new IllegalArgumentException("Falta la evaluación de temperamento.");
        }
        this.temperamento = temperamento;
        this.estado = EstadoAnimal.DISPONIBLE;
        this.numDevoluciones = 0;
    }

    public abstract String getEspecie();

    public abstract boolean esSenior();

    public abstract boolean requiereEspacioExterior();

    /** Similitud del criterio vivienda (0 a 1) según si el hogar tiene patio. */
    public abstract double similitudVivienda(boolean hogarConPatio);

    /** Similitud del criterio tamaño (0 a 1), o NO_APLICA si la especie no lo usa. */
    public abstract double similitudTamano(Preferencia preferencia);

    /** Líneas de la ficha que solo tiene cada especie. */
    protected abstract String detalleEspecie();

    public long diasEnRefugio(LocalDate hoy) {
        long dias = ChronoUnit.DAYS.between(fechaIngreso, hoy);
        if (dias < 0) {
            return 0;
        }
        return dias;
    }

    public boolean esRecomendable() {
        return estado.esRecomendable();
    }

    /**
     * Cambia el estado si la transición es válida. Una devolución suma 1 al contador.
     */
    public void cambiarEstado(EstadoAnimal nuevo) {
        if (nuevo == estado) {
            throw new IllegalStateException("El animal ya está en estado " + estado + ".");
        }
        if (!estado.puedeCambiarA(nuevo)) {
            throw new IllegalStateException("No se puede pasar de " + estado + " a " + nuevo + ".");
        }
        if (nuevo == EstadoAnimal.DEVUELTO) {
            numDevoluciones++;
        }
        estado = nuevo;
    }

    /** Lo usa el Refugio al registrar el animal. El id se asigna una sola vez. */
    public void asignarId(String id) {
        if (this.id != null) {
            throw new IllegalStateException("El animal ya tiene id.");
        }
        this.id = id;
    }

    /** Lo usa la lectura del CSV para recuperar un animal ya registrado. */
    public void cargarDatosGuardados(String id, EstadoAnimal estado, int numDevoluciones) {
        asignarId(id);
        if (numDevoluciones < 0) {
            throw new IllegalArgumentException("Las devoluciones no pueden ser negativas.");
        }
        this.estado = estado;
        this.numDevoluciones = numDevoluciones;
    }

    /** Valor actual de un campo editable, como texto. */
    public String leerCampo(String campo) {
        if (campo.equals(CAMPO_SALUD)) {
            return estadoSalud;
        } else if (campo.equals(CAMPO_NECESIDADES)) {
            return siNo(necesidadesEspeciales);
        } else if (campo.equals(CAMPO_ENERGIA)) {
            return String.valueOf(temperamento.getEnergia());
        } else if (campo.equals(CAMPO_ANSIEDAD)) {
            return String.valueOf(temperamento.getAnsiedad());
        } else if (campo.equals(CAMPO_SOCIABLE_NINOS)) {
            return siNo(temperamento.isSociableNinos());
        } else if (campo.equals(CAMPO_SOCIABLE_PERROS)) {
            return siNo(temperamento.isSociablePerros());
        } else if (campo.equals(CAMPO_SOCIABLE_GATOS)) {
            return siNo(temperamento.isSociableGatos());
        }
        throw new IllegalArgumentException("El campo " + campo + " no se puede editar.");
    }

    /** Cambia un campo editable a partir de un texto. Valida el valor antes de cambiarlo. */
    public void escribirCampo(String campo, String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("Escribe el nuevo valor.");
        }
        if (campo.equals(CAMPO_SALUD)) {
            setEstadoSalud(valor);
        } else if (campo.equals(CAMPO_NECESIDADES)) {
            necesidadesEspeciales = leerSiNo(valor);
        } else if (campo.equals(CAMPO_ENERGIA)) {
            temperamento.setEnergia(leerEntero(valor, "La energía"));
        } else if (campo.equals(CAMPO_ANSIEDAD)) {
            temperamento.setAnsiedad(leerEntero(valor, "La ansiedad"));
        } else if (campo.equals(CAMPO_SOCIABLE_NINOS)) {
            temperamento.setSociableNinos(leerSiNo(valor));
        } else if (campo.equals(CAMPO_SOCIABLE_PERROS)) {
            temperamento.setSociablePerros(leerSiNo(valor));
        } else if (campo.equals(CAMPO_SOCIABLE_GATOS)) {
            temperamento.setSociableGatos(leerSiNo(valor));
        } else {
            throw new IllegalArgumentException("El campo " + campo + " no se puede editar.");
        }
    }

    /** Texto de ayuda con los valores que acepta cada campo editable. */
    public static String valoresPermitidos(String campo) {
        if (campo.equals(CAMPO_SALUD)) {
            return "Sano, En tratamiento o Crónico";
        } else if (campo.equals(CAMPO_ENERGIA) || campo.equals(CAMPO_ANSIEDAD)) {
            return "Un número del 1 al 5";
        }
        return "Sí o No";
    }

    /** Ficha completa para mostrar en pantalla. */
    public String describir(LocalDate hoy) {
        String texto = id + " · " + nombre + " (" + getEspecie() + ", " + (sexo == 'M' ? "macho" : "hembra") + ")\n";
        texto = texto + "Edad: " + edadMeses + " meses · Senior: " + siNo(esSenior()).toLowerCase() + "\n";
        texto = texto + detalleEspecie() + "\n";
        texto = texto + "Estado de salud: " + estadoSalud + " · Necesidades especiales: "
                + siNo(necesidadesEspeciales).toLowerCase() + "\n";
        texto = texto + "Ingreso: " + fechaIngreso.format(FORMATO_FECHA) + " · Días en el refugio: "
                + diasEnRefugio(hoy) + "\n";
        texto = texto + "Estado: " + estado + " · Devoluciones: " + numDevoluciones + "\n";
        texto = texto + "Temperamento: energía " + temperamento.getEnergia() + ", ansiedad "
                + temperamento.getAnsiedad() + "\n";
        texto = texto + "Sociable con niños: " + siNo(temperamento.isSociableNinos()).toLowerCase()
                + " · con perros: " + siNo(temperamento.isSociablePerros()).toLowerCase()
                + " · con gatos: " + siNo(temperamento.isSociableGatos()).toLowerCase();
        return texto;
    }

    protected static String siNo(boolean valor) {
        if (valor) {
            return "Sí";
        }
        return "No";
    }

    private static boolean leerSiNo(String valor) {
        String v = valor.trim().toLowerCase();
        if (v.equals("sí") || v.equals("si")) {
            return true;
        } else if (v.equals("no")) {
            return false;
        }
        throw new IllegalArgumentException("Escribe Sí o No.");
    }

    private static int leerEntero(String valor, String nombreCampo) {
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombreCampo + " debe ser un número entero del 1 al 5.");
        }
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("Escribe el nombre del animal.");
        }
        String limpio = nombre.trim();
        if (limpio.length() > LARGO_MAXIMO_NOMBRE) {
            throw new IllegalArgumentException("El nombre puede tener máximo " + LARGO_MAXIMO_NOMBRE + " caracteres.");
        }
        for (int i = 0; i < limpio.length(); i++) {
            char c = limpio.charAt(i);
            if (!Character.isLetter(c) && c != ' ') {
                throw new IllegalArgumentException("El nombre solo puede tener letras y espacios.");
            }
        }
        this.nombre = limpio;
    }

    public int getEdadMeses() {
        return edadMeses;
    }

    public void setEdadMeses(int edadMeses) {
        if (edadMeses < 0 || edadMeses > EDAD_MAXIMA_MESES) {
            throw new IllegalArgumentException("La edad debe estar entre 0 y " + EDAD_MAXIMA_MESES + " meses.");
        }
        this.edadMeses = edadMeses;
    }

    public char getSexo() {
        return sexo;
    }

    public void setSexo(char sexo) {
        if (sexo != 'M' && sexo != 'H') {
            throw new IllegalArgumentException("El sexo debe ser M (macho) o H (hembra).");
        }
        this.sexo = sexo;
    }

    public String getEstadoSalud() {
        return estadoSalud;
    }

    public void setEstadoSalud(String estadoSalud) {
        if (estadoSalud != null) {
            for (int i = 0; i < ESTADOS_SALUD.length; i++) {
                if (ESTADOS_SALUD[i].equalsIgnoreCase(estadoSalud.trim())) {
                    this.estadoSalud = ESTADOS_SALUD[i];
                    return;
                }
            }
        }
        throw new IllegalArgumentException("El estado de salud debe ser Sano, En tratamiento o Crónico.");
    }

    public boolean isNecesidadesEspeciales() {
        return necesidadesEspeciales;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public EstadoAnimal getEstado() {
        return estado;
    }

    public int getNumDevoluciones() {
        return numDevoluciones;
    }

    public Temperamento getTemperamento() {
        return temperamento;
    }
}
