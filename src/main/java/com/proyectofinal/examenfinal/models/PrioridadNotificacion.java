package com.proyectofinal.examenfinal.models;

public enum PrioridadNotificacion {
    BAJA("Baja", "#28a745", 1),
    MEDIA("Media", "#ffc107", 2),
    ALTA("Alta", "#dc3545", 3),
    CRITICA("Crítica", "#6f42c1", 4);

    private final String descripcion;
    private final String color;
    private final int nivel;

    PrioridadNotificacion(String descripcion, String color, int nivel) {
        this.descripcion = descripcion;
        this.color = color;
        this.nivel = nivel;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getColor() {
        return color;
    }

    public int getNivel() {
        return nivel;
    }

    public String getClaseCss() {
        switch (this) {
            case BAJA: return "notification-low";
            case MEDIA: return "notification-medium";
            case ALTA: return "notification-high";
            case CRITICA: return "notification-critical";
            default: return "notification-default";
        }
    }

    public String getSeverity() {
        switch (this) {
            case BAJA: return "success";
            case MEDIA: return "warn";
            case ALTA: return "error";
            case CRITICA: return "error";
            default: return "info";
        }
    }
}