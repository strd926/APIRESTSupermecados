package com.proyectofinal.examenfinal.enums;

public enum EstadoFacturacion {
    PENDIENTE("Pendiente"),
    PARCIALMENTE_PAGADO("Parcialmente Pagado"),
    PAGADO("Pagado"),
    ANULADO("Anulado");

    private final String displayName;

    EstadoFacturacion(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}