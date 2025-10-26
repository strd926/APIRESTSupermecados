package com.proyectofinal.examenfinal.services;

import com.proyectofinal.examenfinal.models.*;
import com.proyectofinal.examenfinal.repositories.NotificacionRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class NotificacionService {
    @Inject
    private NotificacionRepository notificacionRepository;

    // Crear notificaciones específicas
    public void crearNotificacionCitaProxima(Cita cita) {
        String titulo = "Recordatorio de Cita";
        String mensaje = String.format(
            "Tienes una cita programada para %s a las %s con el Dr. %s",
            cita.getFechaHora().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
            cita.getFechaHora().format(DateTimeFormatter.ofPattern("HH:mm")),
            cita.getOdontologo().getNombreCompleto()
        );
        
        Notificacion notificacion = new Notificacion(
            titulo, mensaje, 
            TipoNotificacion.RECORDATORIO_CITA, 
            PrioridadNotificacion.MEDIA
        );
        notificacion.setEntidadRelacionadaId(cita.getId());
        notificacion.setEntidadRelacionadaTipo("CITA");
        notificacion.setAccionUrl("/citas.xhtml?citaId=" + cita.getId());
        notificacion.setFechaExpiracion(cita.getFechaHora().plusHours(2));
        
        notificacionRepository.save(notificacion);
    }

    public void crearNotificacionNuevaCita(Cita cita) {
        String titulo = "Nueva Cita Programada";
        String mensaje = String.format(
            "Se ha programado una nueva cita para el paciente %s el %s a las %s",
            cita.getPaciente().getNombreCompleto(),
            cita.getFechaHora().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
            cita.getFechaHora().format(DateTimeFormatter.ofPattern("HH:mm"))
        );
        
        Notificacion notificacion = new Notificacion(
            titulo, mensaje,
            TipoNotificacion.NUEVA_CITA,
            PrioridadNotificacion.BAJA
        );
        notificacion.setEntidadRelacionadaId(cita.getId());
        notificacion.setEntidadRelacionadaTipo("CITA");
        notificacion.setAccionUrl("/citas.xhtml?citaId=" + cita.getId());
        
        notificacionRepository.save(notificacion);
    }

    public void crearNotificacionCitaCancelada(Cita cita, String motivo) {
        String titulo = "Cita Cancelada";
        String mensaje = String.format(
            "La cita del paciente %s programada para el %s ha sido cancelada. Motivo: %s",
            cita.getPaciente().getNombreCompleto(),
            cita.getFechaHora().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
            motivo != null ? motivo : "No especificado"
        );
        
        Notificacion notificacion = new Notificacion(
            titulo, mensaje,
            TipoNotificacion.CITA_CANCELADA,
            PrioridadNotificacion.MEDIA
        );
        notificacion.setEntidadRelacionadaId(cita.getId());
        notificacion.setEntidadRelacionadaTipo("CITA");
        notificacion.setAccionUrl("/citas.xhtml");
        
        notificacionRepository.save(notificacion);
    }

    public void crearNotificacionPagoRecibido(Factura factura, PagoFactura pago) {
        String titulo = "Pago Recibido";
        String mensaje = String.format(
            "Se ha recibido un pago de Q%.2f para la factura %s del paciente %s",
            pago.getMonto(),
            factura.getNumeroFactura(),
            factura.getCita().getPaciente().getNombreCompleto()
        );
        
        Notificacion notificacion = new Notificacion(
            titulo, mensaje,
            TipoNotificacion.PAGO_RECIBIDO,
            PrioridadNotificacion.BAJA
        );
        notificacion.setEntidadRelacionadaId(factura.getId());
        notificacion.setEntidadRelacionadaTipo("FACTURA");
        notificacion.setAccionUrl("/facturas.xhtml?facturaId=" + factura.getId());
        
        notificacionRepository.save(notificacion);
    }

    public void crearNotificacionFacturaVencida(Factura factura) {
        String titulo = "Factura Vencida";
        String mensaje = String.format(
            "La factura %s del paciente %s está vencida. Saldo pendiente: Q%.2f",
            factura.getNumeroFactura(),
            factura.getCita().getPaciente().getNombreCompleto(),
            factura.getTotal().subtract(factura.getMontoPagado())
        );
        
        Notificacion notificacion = new Notificacion(
            titulo, mensaje,
            TipoNotificacion.FACTURA_VENCIDA,
            PrioridadNotificacion.ALTA
        );
        notificacion.setEntidadRelacionadaId(factura.getId());
        notificacion.setEntidadRelacionadaTipo("FACTURA");
        notificacion.setAccionUrl("/facturas.xhtml?facturaId=" + factura.getId());
        
        notificacionRepository.save(notificacion);
    }

    public void crearNotificacionNuevoPaciente(Paciente paciente) {
        String titulo = "Nuevo Paciente Registrado";
        String mensaje = String.format(
            "Se ha registrado un nuevo paciente: %s (DPI: %s)",
            paciente.getNombreCompleto(),
            paciente.getDpi()
        );
        
        Notificacion notificacion = new Notificacion(
            titulo, mensaje,
            TipoNotificacion.NUEVO_PACIENTE,
            PrioridadNotificacion.BAJA
        );
        notificacion.setEntidadRelacionadaId(paciente.getId());
        notificacion.setEntidadRelacionadaTipo("PACIENTE");
        notificacion.setAccionUrl("/pacientes.xhtml?pacienteId=" + paciente.getId());
        
        notificacionRepository.save(notificacion);
    }

    public void crearNotificacionSistema(String titulo, String mensaje, PrioridadNotificacion prioridad) {
        Notificacion notificacion = new Notificacion(
            titulo, mensaje,
            TipoNotificacion.SISTEMA,
            prioridad
        );
        notificacionRepository.save(notificacion);
    }

    // Métodos de consulta
    public List<Notificacion> obtenerNotificacionesUsuario(String usuario) {
        return notificacionRepository.findByUsuario(usuario);
    }

    public List<Notificacion> obtenerNotificacionesNoLeidas(String usuario) {
        return notificacionRepository.findNoLeidasByUsuario(usuario);
    }

    public long contarNotificacionesNoLeidas(String usuario) {
        return notificacionRepository.countNoLeidasByUsuario(usuario);
    }

    public Optional<Notificacion> obtenerPorId(Long id) {
        return notificacionRepository.findById(id);
    }

    // Métodos de gestión
    public void marcarComoLeida(Long id) {
        notificacionRepository.marcarComoLeida(id);
    }

    public void marcarTodasComoLeidas(String usuario) {
        notificacionRepository.marcarTodasComoLeidas(usuario);
    }

    public void eliminarNotificacion(Long id) {
        notificacionRepository.delete(id);
    }

    public void limpiarNotificacionesExpiradas() {
        notificacionRepository.eliminarExpiradas();
    }

    public void limpiarNotificacionesAntiguasLeidas(int diasAntiguedad) {
        notificacionRepository.eliminarAntiguasLeidas(diasAntiguedad);
    }

    // Métodos de utilidad
    public String formatearTiempoTranscurrido(LocalDateTime fechaCreacion) {
        LocalDateTime ahora = LocalDateTime.now();
        long minutos = java.time.Duration.between(fechaCreacion, ahora).toMinutes();
        
        if (minutos < 1) {
            return "Ahora mismo";
        } else if (minutos < 60) {
            return minutos + " minuto" + (minutos > 1 ? "s" : "") + " atrás";
        } else if (minutos < 1440) { // 24 horas
            long horas = minutos / 60;
            return horas + " hora" + (horas > 1 ? "s" : "") + " atrás";
        } else {
            long dias = minutos / 1440;
            return dias + " día" + (dias > 1 ? "s" : "") + " atrás";
        }
    }
}