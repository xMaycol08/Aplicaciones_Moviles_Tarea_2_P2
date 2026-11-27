package com.espe.alertamovimiento.model;

/** Clasificación de un evento de movimiento. */
public enum TipoEvento {
    ALERTA("Alerta"),
    POSIBLE_CAIDA("Posible caída");

    private final String etiqueta;

    TipoEvento(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /** Texto legible para mostrar al usuario. */
    public String getEtiqueta() {
        return etiqueta;
    }
}
