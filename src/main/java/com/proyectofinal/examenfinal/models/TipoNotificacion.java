package com.proyectofinal.examenfinal.models;

public enum TipoNotificacion {
    RECORDATORIO_CITA("Recordatorio de Cita"),
    NUEVA_CITA("Nueva Cita Programada"),
    CITA_CANCELADA("Cita Cancelada"),
    CITA_COMPLETADA("Cita Completada"),
    PAGO_RECIBIDO("Pago Recibido"),
    FACTURA_GENERADA("Factura Generada"),
    FACTURA_VENCIDA("Factura Vencida"),
    NUEVO_PACIENTE("Nuevo Paciente Registrado"),
    PACIENTE_ACTUALIZADO("Información de Paciente Actualizada"),
    SISTEMA("Notificación del Sistema"),
    MANTENIMIENTO("Mantenimiento Programado"),
    BACKUP_COMPLETADO("Respaldo Completado"),
    ERROR_SISTEMA("Error del Sistema");

    private final String descripcion;

    TipoNotificacion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getIcono() {
        switch (this) {
            case RECORDATORIO_CITA:
            case NUEVA_CITA:
            case CITA_COMPLETADA:
                return "pi pi-calendar";
            case CITA_CANCELADA:
                return "pi pi-times-circle";
            case PAGO_RECIBIDO:
            case FACTURA_GENERADA:
                return "pi pi-money-bill";
            case FACTURA_VENCIDA:
                return "pi pi-exclamation-triangle";
            case NUEVO_PACIENTE:
            case PACIENTE_ACTUALIZADO:
                return "pi pi-user-plus";
            case SISTEMA:
            case MANTENIMIENTO:
                return "pi pi-cog";
            case BACKUP_COMPLETADO:
                return "pi pi-check-circle";
            case ERROR_SISTEMA:
                return "pi pi-exclamation-circle";
            default:
                return "pi pi-info-circle";
        }
    }
}