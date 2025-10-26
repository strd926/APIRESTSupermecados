package com.proyectofinal.examenfinal.models;

public enum MetodoPago {
    EFECTIVO("Efectivo", "Pago en efectivo"),
    TARJETA_CREDITO("Tarjeta de Crédito", "Pago con tarjeta de crédito"),
    TARJETA_DEBITO("Tarjeta de Débito", "Pago con tarjeta de débito"),
    TRANSFERENCIA("Transferencia Bancaria", "Transferencia electrónica"),
    CHEQUE("Cheque", "Pago con cheque"),
    DEPOSITO("Depósito Bancario", "Depósito en cuenta bancaria"),
    SEGURO_MEDICO("Seguro Médico", "Pago directo del seguro médico"),
    MIXTO("Pago Mixto", "Combinación de métodos de pago");

    private final String nombre;
    private final String descripcion;

    MetodoPago(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return nombre;
    }

    public static MetodoPago fromString(String text) {
        for (MetodoPago metodo : MetodoPago.values()) {
            if (metodo.nombre.equalsIgnoreCase(text) || metodo.name().equalsIgnoreCase(text)) {
                return metodo;
            }
        }
        return EFECTIVO;
    }

    public boolean requiereReferencia() {
        return this == TARJETA_CREDITO || this == TARJETA_DEBITO || 
               this == TRANSFERENCIA || this == CHEQUE || this == DEPOSITO;
    }

    public boolean esElectronico() {
        return this == TARJETA_CREDITO || this == TARJETA_DEBITO || this == TRANSFERENCIA;
    }

    public boolean esFisico() {
        return this == EFECTIVO || this == CHEQUE;
    }
}