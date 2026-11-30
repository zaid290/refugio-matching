package ec.udla.refugio.modelo;

import ec.udla.refugio.registro.ValidadorCedula;

/**
 * Perfil del hogar de una persona que quiere adoptar. En el Progreso 2 solo se
 * usa para pedir recomendaciones; el registro completo con árbol binario de
 * búsqueda y la precalificación quedan para el Progreso 3.
 */
public class Adoptante {
    public static final int LARGO_MAXIMO_NOMBRE = 60;
    public static final String[] TIPOS_VIVIENDA = {"Casa", "Departamento"};

    private String cedula;
    private String nombre;
    private String parroquia;
    private String tipoVivienda;
    private boolean tienePatio;
    private int horasFueraDeCasa;
    private boolean tieneNinos;
    private boolean tienePerros;
    private boolean tieneGatos;
    private boolean experienciaPrevia;
    private Preferencia preferencia;

    public Adoptante(String cedula, String nombre, String parroquia, String tipoVivienda, boolean tienePatio,
                     int horasFueraDeCasa, boolean tieneNinos, boolean tienePerros, boolean tieneGatos,
                     boolean experienciaPrevia, Preferencia preferencia) {
        ValidadorCedula.validar(cedula);
        this.cedula = cedula.trim();
        setNombre(nombre);
        if (parroquia == null || parroquia.trim().isEmpty()) {
            throw new IllegalArgumentException("Escribe la parroquia donde vive el adoptante.");
        }
        this.parroquia = parroquia.trim();
        setTipoVivienda(tipoVivienda);
        this.tienePatio = tienePatio;
        if (horasFueraDeCasa < 0 || horasFueraDeCasa > 24) {
            throw new IllegalArgumentException("Las horas fuera de casa deben estar entre 0 y 24.");
        }
        this.horasFueraDeCasa = horasFueraDeCasa;
        this.tieneNinos = tieneNinos;
        this.tienePerros = tienePerros;
        this.tieneGatos = tieneGatos;
        this.experienciaPrevia = experienciaPrevia;
        if (preferencia == null) {
            throw new IllegalArgumentException("Faltan las preferencias del adoptante.");
        }
        this.preferencia = preferencia;
    }

    /** Si en el hogar hay niños u otras mascotas, un animal tranquilo se adapta mejor. */
    public boolean hayNinosOMascotas() {
        return tieneNinos || tienePerros || tieneGatos;
    }

    private void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("Escribe el nombre del adoptante.");
        }
        String limpio = nombre.trim();
        if (limpio.length() > LARGO_MAXIMO_NOMBRE) {
            throw new IllegalArgumentException("El nombre puede tener máximo " + LARGO_MAXIMO_NOMBRE + " caracteres.");
        }
        for (int i = 0; i < limpio.length(); i++) {
            char c = limpio.charAt(i);
            if (!Character.isLetter(c) && c != ' ') {
                throw new IllegalArgumentException("El nombre del adoptante solo puede tener letras y espacios.");
            }
        }
        this.nombre = limpio;
    }

    private void setTipoVivienda(String tipoVivienda) {
        for (int i = 0; i < TIPOS_VIVIENDA.length; i++) {
            if (TIPOS_VIVIENDA[i].equalsIgnoreCase(tipoVivienda)) {
                this.tipoVivienda = TIPOS_VIVIENDA[i];
                return;
            }
        }
        throw new IllegalArgumentException("La vivienda debe ser Casa o Departamento.");
    }

    public String getCedula() {
        return cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public String getParroquia() {
        return parroquia;
    }

    public String getTipoVivienda() {
        return tipoVivienda;
    }

    public boolean isTienePatio() {
        return tienePatio;
    }

    public int getHorasFueraDeCasa() {
        return horasFueraDeCasa;
    }

    public boolean isTieneNinos() {
        return tieneNinos;
    }

    public boolean isTienePerros() {
        return tienePerros;
    }

    public boolean isTieneGatos() {
        return tieneGatos;
    }

    public boolean isExperienciaPrevia() {
        return experienciaPrevia;
    }

    public Preferencia getPreferencia() {
        return preferencia;
    }
}
