package com.proyectofinal.examenfinal.enums;

public enum RolUsuario {
    ADMINISTRADOR("Administrador"),
    ODONTOLOGO("Odontólogo"),
    RECEPCIONISTA("Recepcionista");

    private final String displayName;

    RolUsuario(String displayName) {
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