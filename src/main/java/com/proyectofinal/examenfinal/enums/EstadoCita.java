package com.proyectofinal.examenfinal.enums;

public enum EstadoCita {
    PENDIENTE("Pendiente"),
    CONFIRMADA("Confirmada"),
    CANCELADA("Cancelada"),
    REPROGRAMADA("Reprogramada"),
    ATENDIDA("Atendida"),
    COMPLETADA("Completada");

    private final String displayName;

    EstadoCita(String displayName) {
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