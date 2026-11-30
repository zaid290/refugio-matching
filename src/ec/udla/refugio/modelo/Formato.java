package ec.udla.refugio.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Da formato a los números con coma decimal (0,923), igual en cualquier computadora.
 */
public class Formato {

    /**
     * Redondea hacia arriba desde la mitad (0,1125 -> 0,113). Se suma un número muy
     * pequeño porque los double no guardan exacto algunos decimales: 0,75 · 0,15 da
     * 0,11249999..., y sin esa corrección se mostraría 0,112.
     */
    public static String numero(double valor, int decimales) {
        BigDecimal redondeado = BigDecimal.valueOf(valor + 1e-9).setScale(decimales, RoundingMode.HALF_UP);
        return redondeado.toPlainString().replace('.', ',');
    }
}
