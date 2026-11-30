package ec.udla.refugio.recomendacion;

import ec.udla.refugio.modelo.Adoptante;
import ec.udla.refugio.modelo.Animal;
import ec.udla.refugio.modelo.Criterio;
import ec.udla.refugio.modelo.Preferencia;
import ec.udla.refugio.modelo.Temperamento;

/**
 * Calcula la similitud (0 a 1) de cada uno de los seis criterios y la
 * afinidad, que es el promedio ponderado de las similitudes:
 *
 * afinidad = suma(peso · similitud) / suma(pesos), solo con los criterios que aplican.
 *
 * Si un criterio no aplica a la especie (el tamaño en gatos), no se cuenta.
 */
public class CalculadoraAfinidad {
    /** Meses fuera del rango preferido en los que la similitud de edad llega a 0. */
    public static final int MESES_TOLERANCIA_EDAD = 12;
    /** Similitud de experiencia para un animal exigente con un adoptante sin experiencia. */
    public static final double SIN_EXPERIENCIA = 0.4;

    /** Similitudes de los seis criterios, en el orden de Criterio. */
    public double[] calcularSimilitudes(Animal animal, Adoptante adoptante) {
        Preferencia preferencia = adoptante.getPreferencia();
        Temperamento temperamento = animal.getTemperamento();
        double[] similitudes = new double[Criterio.values().length];
        similitudes[Criterio.EDAD.ordinal()] = similitudEdad(animal.getEdadMeses(),
                preferencia.getEdadMinMeses(), preferencia.getEdadMaxMeses());
        similitudes[Criterio.TAMANO.ordinal()] = animal.similitudTamano(preferencia);
        similitudes[Criterio.ENERGIA.ordinal()] = similitudEnergia(temperamento.getEnergia(),
                preferencia.getEnergiaDeseada());
        similitudes[Criterio.VIVIENDA.ordinal()] = animal.similitudVivienda(adoptante.isTienePatio());
        similitudes[Criterio.CONVIVENCIA.ordinal()] = similitudConvivencia(temperamento.getAnsiedad(),
                adoptante.hayNinosOMascotas());
        similitudes[Criterio.EXPERIENCIA.ordinal()] = similitudExperiencia(temperamento.getEnergia(),
                temperamento.getAnsiedad(), adoptante.isExperienciaPrevia());
        return similitudes;
    }

    public double calcularAfinidad(double[] similitudes, double[] pesos) {
        double suma = 0;
        double sumaPesos = 0;
        for (int i = 0; i < similitudes.length; i++) {
            if (similitudes[i] != Animal.NO_APLICA) {
                suma = suma + pesos[i] * similitudes[i];
                sumaPesos = sumaPesos + pesos[i];
            }
        }
        if (sumaPesos == 0) {
            return 0;
        }
        return suma / sumaPesos;
    }

    /** 1 dentro del rango; fuera, baja 1/12 por cada mes de diferencia hasta llegar a 0. */
    public double similitudEdad(int edadMeses, int edadMin, int edadMax) {
        if (edadMeses >= edadMin && edadMeses <= edadMax) {
            return 1.0;
        }
        int distancia;
        if (edadMeses < edadMin) {
            distancia = edadMin - edadMeses;
        } else {
            distancia = edadMeses - edadMax;
        }
        double similitud = 1.0 - (double) distancia / MESES_TOLERANCIA_EDAD;
        if (similitud < 0) {
            return 0;
        }
        return similitud;
    }

    /** 1 - |energía del animal - energía deseada| / 4. */
    public double similitudEnergia(int energia, int energiaDeseada) {
        return 1.0 - Math.abs(energia - energiaDeseada) / 4.0;
    }

    /** Con niños u otras mascotas en casa, cuanto más tranquilo el animal, mejor: 1 - (ansiedad - 1) / 4. */
    public double similitudConvivencia(int ansiedad, boolean hayNinosOMascotas) {
        if (!hayNinosOMascotas) {
            return 1.0;
        }
        return 1.0 - (ansiedad - 1) / 4.0;
    }

    /** Un animal con energía o ansiedad de 4 o 5 necesita a alguien con experiencia. */
    public double similitudExperiencia(int energia, int ansiedad, boolean experienciaPrevia) {
        if (energia >= 4 || ansiedad >= 4) {
            if (experienciaPrevia) {
                return 1.0;
            }
            return SIN_EXPERIENCIA;
        }
        return 1.0;
    }
}
