package com.espe.alertamovimiento.util;

/**
 * Constantes compartidas por todo el equipo.
 * Nota: en reposo el acelerómetro marca ≈ 9.8 m/s² (la gravedad), por eso los
 * umbrales están por encima de ese valor.
 */
public final class Constantes {

    private Constantes() { }

    /** m/s²: intensidad >= esto y < UMBRAL_CAIDA => ALERTA. */
    public static final float UMBRAL_FUERTE = 15f;
    /** m/s²: intensidad >= esto => POSIBLE_CAIDA. */
    public static final float UMBRAL_CAIDA = 25f;
    /** Tiempo mínimo entre eventos para no duplicar el mismo movimiento. */
    public static final long COOLDOWN_MS = 1500L;
    public static final String FORMATO_FECHA = "dd/MM/yyyy";
    public static final String FORMATO_HORA = "HH:mm:ss";
}
