package com.proyectofinal.examenfinal.enums;

public enum DiaSemana {
    LUNES("Lunes"),
    MARTES("Martes"),
    MIERCOLES("Miércoles"),
    JUEVES("Jueves"),
    VIERNES("Viernes"),
    SABADO("Sábado"),
    DOMINGO("Domingo");

    private final String displayName;

    DiaSemana(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

    public static DiaSemana fromString(String text) {
        for (DiaSemana dia : DiaSemana.values()) {
            if (dia.name().equalsIgnoreCase(text) || dia.displayName.equalsIgnoreCase(text)) {
                return dia;
            }
        }
        throw new IllegalArgumentException("No se encontró el día: " + text);
    }
}