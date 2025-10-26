package com.proyectofinal.examenfinal.enums;

public enum TipoArchivoClinico {
    IMAGEN("Imagen"),
    PDF("PDF"),
    DOCUMENTO_ESCANEADO("Documento Escaneado"),
    RADIOGRAFIA("Radiografía");

    private final String displayName;

    TipoArchivoClinico(String displayName) {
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