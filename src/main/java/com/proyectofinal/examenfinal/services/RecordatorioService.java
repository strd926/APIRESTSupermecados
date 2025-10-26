package com.proyectofinal.examenfinal.services;

import com.proyectofinal.examenfinal.models.Cita;
import com.proyectofinal.examenfinal.models.Factura;
import com.proyectofinal.examenfinal.enums.EstadoCita;
import com.proyectofinal.examenfinal.enums.EstadoFacturacion;
import com.proyectofinal.examenfinal.models.PrioridadNotificacion;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class RecordatorioService {

    @Inject
    private CitaService citaService;

    @Inject
    private FacturaService facturaService;

    @Inject
    private NotificacionService notificacionService;

    /**
     * Genera recordatorios para citas próximas (24 horas antes)
     */
    public void generarRecordatoriosCitasProximas() {
        try {
            LocalDateTime ahora = LocalDateTime.now();
            LocalDateTime manana = ahora.plusDays(1);
            
            // Obtener citas del día siguiente que estén confirmadas o pendientes
            List<Cita> citasManana = citaService.obtenerPorFecha(manana.toLocalDate())
                .stream()
                .filter(cita -> cita.getEstado() == EstadoCita.CONFIRMADA || 
                               cita.getEstado() == EstadoCita.PENDIENTE)
                .toList();

            for (Cita cita : citasManana) {
                // Verificar si ya existe una notificación de recordatorio para esta cita
                if (!yaExisteRecordatorio(cita)) {
                    notificacionService.crearNotificacionCitaProxima(cita);
                }
            }

            System.out.println("Generados recordatorios para " + citasManana.size() + " citas");
            
        } catch (Exception e) {
            System.err.println("Error al generar recordatorios de citas: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Genera notificaciones para facturas vencidas
     */
    public void generarNotificacionesFacturasVencidas() {
        try {
            List<Factura> facturasPendientes = facturaService.buscarFacturasPorEstado(EstadoFacturacion.PENDIENTE);
            LocalDateTime ahora = LocalDateTime.now();

            for (Factura factura : facturasPendientes) {
                // Verificar si la factura está vencida (más de 30 días)
                if (factura.getFechaCreacion() != null) {
                    LocalDateTime fechaCreacion = factura.getFechaCreacion().toInstant()
                        .atZone(java.time.ZoneId.systemDefault()).toLocalDateTime();
                    LocalDateTime fechaVencimiento = fechaCreacion.plusDays(30);
                    
                    if (ahora.isAfter(fechaVencimiento) && !yaExisteNotificacionFacturaVencida(factura)) {
                        notificacionService.crearNotificacionFacturaVencida(factura);
                    }
                }
            }

            System.out.println("Verificadas facturas vencidas");
            
        } catch (Exception e) {
            System.err.println("Error al generar notificaciones de facturas vencidas: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Limpia notificaciones antiguas y expiradas
     */
    public void limpiarNotificacionesAntiguas() {
        try {
            // Limpiar notificaciones expiradas
            notificacionService.limpiarNotificacionesExpiradas();
            
            // Limpiar notificaciones leídas de más de 30 días
            notificacionService.limpiarNotificacionesAntiguasLeidas(30);
            
            System.out.println("Limpieza de notificaciones completada");
            
        } catch (Exception e) {
            System.err.println("Error al limpiar notificaciones: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Genera notificación de mantenimiento del sistema
     */
    public void generarNotificacionMantenimiento(String mensaje) {
        try {
            notificacionService.crearNotificacionSistema(
                "Mantenimiento Programado",
                mensaje,
                PrioridadNotificacion.MEDIA
            );
        } catch (Exception e) {
            System.err.println("Error al generar notificación de mantenimiento: " + e.getMessage());
        }
    }

    /**
     * Genera notificación de respaldo completado
     */
    public void generarNotificacionRespaldoCompletado() {
        try {
            notificacionService.crearNotificacionSistema(
                "Respaldo Completado",
                "El respaldo automático del sistema se ha completado exitosamente",
                PrioridadNotificacion.BAJA
            );
        } catch (Exception e) {
            System.err.println("Error al generar notificación de respaldo: " + e.getMessage());
        }
    }

    /**
     * Genera notificación de error del sistema
     */
    public void generarNotificacionError(String descripcionError) {
        try {
            notificacionService.crearNotificacionSistema(
                "Error del Sistema",
                "Se ha detectado un error: " + descripcionError,
                PrioridadNotificacion.ALTA
            );
        } catch (Exception e) {
            System.err.println("Error al generar notificación de error: " + e.getMessage());
        }
    }

    /**
     * Ejecuta todas las tareas programadas de recordatorios
     */
    public void ejecutarTareasProgramadas() {
        System.out.println("Iniciando tareas programadas de recordatorios...");
        
        generarRecordatoriosCitasProximas();
        generarNotificacionesFacturasVencidas();
        limpiarNotificacionesAntiguas();
        
        System.out.println("Tareas programadas completadas");
    }

    /**
     * Verifica si ya existe un recordatorio para una cita específica
     */
    private boolean yaExisteRecordatorio(Cita cita) {
        // En una implementación real, consultaríamos la base de datos
        // Por simplicidad, asumimos que no existe
        return false;
    }

    /**
     * Verifica si ya existe una notificación de factura vencida
     */
    private boolean yaExisteNotificacionFacturaVencida(Factura factura) {
        // En una implementación real, consultaríamos la base de datos
        // Por simplicidad, asumimos que no existe
        return false;
    }
}