package com.proyectofinal.examenfinal.controllers;

import com.proyectofinal.examenfinal.models.Notificacion;
import com.proyectofinal.examenfinal.models.TipoNotificacion;
import com.proyectofinal.examenfinal.models.PrioridadNotificacion;
import com.proyectofinal.examenfinal.services.NotificacionService;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;

@Named
@SessionScoped
public class NotificacionBean implements Serializable {
    @Inject
    private NotificacionService notificacionService;

    private List<Notificacion> notificaciones;
    private List<Notificacion> notificacionesNoLeidas;
    private long contadorNoLeidas;
    private boolean mostrandoPanelNotificaciones = false;

    // Filtros
    private TipoNotificacion filtroTipo;
    private PrioridadNotificacion filtroPrioridad;
    private Boolean filtroLeidas;

    @PostConstruct
    public void init() {
        cargarNotificaciones();
    }

    public void cargarNotificaciones() {
        try {
            String usuario = obtenerUsuarioActual();
            notificaciones = notificacionService.obtenerNotificacionesUsuario(usuario);
            notificacionesNoLeidas = notificacionService.obtenerNotificacionesNoLeidas(usuario);
            contadorNoLeidas = notificacionService.contarNotificacionesNoLeidas(usuario);
        } catch (Exception e) {
            mostrarMensajeError("Error al cargar notificaciones: " + e.getMessage());
        }
    }

    public void marcarComoLeida(Long id) {
        try {
            notificacionService.marcarComoLeida(id);
            cargarNotificaciones();
            mostrarMensajeInfo("Notificación marcada como leída");
        } catch (Exception e) {
            mostrarMensajeError("Error al marcar notificación como leída: " + e.getMessage());
        }
    }

    public void marcarTodasComoLeidas() {
        try {
            String usuario = obtenerUsuarioActual();
            notificacionService.marcarTodasComoLeidas(usuario);
            cargarNotificaciones();
            mostrarMensajeInfo("Todas las notificaciones han sido marcadas como leídas");
        } catch (Exception e) {
            mostrarMensajeError("Error al marcar todas las notificaciones como leídas: " + e.getMessage());
        }
    }

    public void eliminarNotificacion(Long id) {
        try {
            notificacionService.eliminarNotificacion(id);
            cargarNotificaciones();
            mostrarMensajeInfo("Notificación eliminada");
        } catch (Exception e) {
            mostrarMensajeError("Error al eliminar notificación: " + e.getMessage());
        }
    }

    public void navegarAAccion(Notificacion notificacion) {
        try {
            // Marcar como leída si no lo está
            if (!notificacion.getLeida()) {
                marcarComoLeida(notificacion.getId());
            }
            // Navegar a la URL de acción si existe
            if (notificacion.getAccionUrl() != null && !notificacion.getAccionUrl().isEmpty()) {
                FacesContext.getCurrentInstance().getExternalContext()
                    .redirect(notificacion.getAccionUrl());
            }
        } catch (Exception e) {
            mostrarMensajeError("Error al navegar: " + e.getMessage());
        }
    }

    public void togglePanelNotificaciones() {
        mostrandoPanelNotificaciones = !mostrandoPanelNotificaciones;
        if (mostrandoPanelNotificaciones) {
            cargarNotificaciones();
        }
    }

    public void aplicarFiltros() {
        cargarNotificaciones();
    }

    public void limpiarFiltros() {
        filtroTipo = null;
        filtroPrioridad = null;
        filtroLeidas = null;
        cargarNotificaciones();
    }

    // Métodos de utilidad
    public String obtenerUsuarioActual() {
        return "admin";
    }

    public String formatearTiempoTranscurrido(Notificacion notificacion) {
        return notificacionService.formatearTiempoTranscurrido(notificacion.getFechaCreacion());
    }

    public boolean tieneNotificacionesNoLeidas() {
        return contadorNoLeidas > 0;
    }

    public String obtenerTextoContador() {
        if (contadorNoLeidas > 99) {
            return "99+";
        }
        return String.valueOf(contadorNoLeidas);
    }

    // Métodos para crear notificaciones de prueba
    public void crearNotificacionPrueba() {
        try {
            notificacionService.crearNotificacionSistema(
                "Notificación de Prueba",
                "Esta es una notificación de prueba creada desde la interfaz",
                PrioridadNotificacion.MEDIA
            );
            cargarNotificaciones();
            mostrarMensajeInfo("Notificación de prueba creada");
        } catch (Exception e) {
            mostrarMensajeError("Error al crear notificación de prueba: " + e.getMessage());
        }
    }

    // Métodos de mensajes
    private void mostrarMensajeInfo(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Información", mensaje));
    }

    private void mostrarMensajeError(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", mensaje));
    }

    // Getters y Setters
    public List<Notificacion> getNotificaciones() { return notificaciones; }
    public void setNotificaciones(List<Notificacion> notificaciones) { this.notificaciones = notificaciones; }

    public List<Notificacion> getNotificacionesNoLeidas() { return notificacionesNoLeidas; }
    public void setNotificacionesNoLeidas(List<Notificacion> notificacionesNoLeidas) { this.notificacionesNoLeidas = notificacionesNoLeidas; }

    public long getContadorNoLeidas() { return contadorNoLeidas; }
    public void setContadorNoLeidas(long contadorNoLeidas) { this.contadorNoLeidas = contadorNoLeidas; }

    public boolean isMostrandoPanelNotificaciones() { return mostrandoPanelNotificaciones; }
    public void setMostrandoPanelNotificaciones(boolean mostrandoPanelNotificaciones) { this.mostrandoPanelNotificaciones = mostrandoPanelNotificaciones; }

    public TipoNotificacion getFiltroTipo() { return filtroTipo; }
    public void setFiltroTipo(TipoNotificacion filtroTipo) { this.filtroTipo = filtroTipo; }

    public PrioridadNotificacion getFiltroPrioridad() { return filtroPrioridad; }
    public void setFiltroPrioridad(PrioridadNotificacion filtroPrioridad) { this.filtroPrioridad = filtroPrioridad; }

    public Boolean getFiltroLeidas() { return filtroLeidas; }
    public void setFiltroLeidas(Boolean filtroLeidas) { this.filtroLeidas = filtroLeidas; }

    // Métodos para obtener arrays de enums
    public TipoNotificacion[] getTiposNotificacion() { return TipoNotificacion.values(); }
    public PrioridadNotificacion[] getPrioridadesNotificacion() { return PrioridadNotificacion.values(); }
}