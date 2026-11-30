package ec.udla.refugio.registro;

/**
 * Valida una cédula ecuatoriana de persona natural (10 dígitos).
 *
 * Algoritmo del dígito verificador (módulo 10): los 9 primeros dígitos se
 * multiplican por 2, 1, 2, 1, 2, 1, 2, 1, 2; si un producto es 10 o más se
 * le resta 9; se suman los productos y el verificador es
 * (10 - suma % 10) % 10, que debe ser igual al décimo dígito.
 */
public class ValidadorCedula {

    /** Lanza IllegalArgumentException con el motivo si la cédula no es válida. */
    public static void validar(String cedula) {
        if (cedula == null || cedula.trim().isEmpty()) {
            throw new IllegalArgumentException("Escribe la cédula del adoptante.");
        }
        String c = cedula.trim();
        if (c.length() != 10) {
            throw new IllegalArgumentException("La cédula debe tener 10 dígitos.");
        }
        for (int i = 0; i < c.length(); i++) {
            if (!Character.isDigit(c.charAt(i))) {
                throw new IllegalArgumentException("La cédula solo puede tener números.");
            }
        }
        int provincia = Integer.parseInt(c.substring(0, 2));
        if (provincia < 1 || (provincia > 24 && provincia != 30)) {
            throw new IllegalArgumentException("Los dos primeros dígitos de la cédula deben ser un código de provincia (01 a 24, o 30).");
        }
        int tercerDigito = c.charAt(2) - '0';
        if (tercerDigito > 5) {
            throw new IllegalArgumentException("El tercer dígito de una cédula de persona natural va de 0 a 5.");
        }
        int suma = 0;
        for (int i = 0; i < 9; i++) {
            int digito = c.charAt(i) - '0';
            int coeficiente;
            if (i % 2 == 0) {
                coeficiente = 2;
            } else {
                coeficiente = 1;
            }
            int producto = digito * coeficiente;
            if (producto >= 10) {
                producto = producto - 9;
            }
            suma = suma + producto;
        }
        int verificador = (10 - suma % 10) % 10;
        if (verificador != c.charAt(9) - '0') {
            throw new IllegalArgumentException("La cédula no es válida: el dígito verificador no coincide.");
        }
    }

    public static boolean esValida(String cedula) {
        try {
            validar(cedula);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
