package com.proyectofinal.examenfinal.controllers;

import com.proyectofinal.examenfinal.services.DashboardService;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Named
@SessionScoped
public class DashboardBean implements Serializable {

    @Inject
    private DashboardService dashboardService;

    // Métricas principales
    private Map<String, Object> metricasPrincipales;
    
    // Datos para gráficas (simplificado)
    private List<Map<String, Object>> evolucionCitasData;
    private List<Map<String, Object>> ingresosMensualesData;
    private List<Map<String, Object>> tratamientosFrecuentesData;
    private List<Map<String, Object>> actividadOdontologosData;
    private List<Map<String, Object>> tendenciaPacientesData;
    
    // Filtros
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    
    // Estado de carga
    private boolean cargando = false;

    @PostConstruct
    public void init() {
        cargarDatos();
    }

    public void cargarDatos() {
        try {
            cargando = true;
            
            // Cargar métricas principales
            metricasPrincipales = dashboardService.obtenerMetricasPrincipales();
            
            // Cargar datos para gráficas
            evolucionCitasData = dashboardService.obtenerEvolucionCitasSemanal();
            ingresosMensualesData = dashboardService.obtenerIngresosMensuales();
            tratamientosFrecuentesData = dashboardService.obtenerTratamientosFrecuentes();
            actividadOdontologosData = dashboardService.obtenerActividadPorOdontologo();
            tendenciaPacientesData = dashboardService.obtenerTendenciaPacientesNuevos();
            
        } catch (Exception e) {
            mostrarMensajeError("Error al cargar datos del dashboard: " + e.getMessage());
            e.printStackTrace();
        } finally {
            cargando = false;
        }
    }

    public void actualizarDatos() {
        cargarDatos();
        mostrarMensajeInfo("Dashboard actualizado correctamente");
    }

    // Métodos de utilidad para las métricas
    public Long getTotalPacientes() {
        return metricasPrincipales != null ? (Long) metricasPrincipales.get("totalPacientes") : 0L;
    }

    public Long getPacientesNuevos() {
        return metricasPrincipales != null ? (Long) metricasPrincipales.get("pacientesNuevos") : 0L;
    }

    public Long getCitasHoy() {
        return metricasPrincipales != null ? (Long) metricasPrincipales.get("citasHoy") : 0L;
    }

    public Long getCitasPendientes() {
        return metricasPrincipales != null ? (Long) metricasPrincipales.get("citasPendientes") : 0L;
    }

    public BigDecimal getIngresosMes() {
        return metricasPrincipales != null ? (BigDecimal) metricasPrincipales.get("ingresosMes") : BigDecimal.ZERO;
    }

    public Long getFacturasPendientes() {
        return metricasPrincipales != null ? (Long) metricasPrincipales.get("facturasPendientes") : 0L;
    }

    public Long getOdontologosActivos() {
        return metricasPrincipales != null ? (Long) metricasPrincipales.get("odontologosActivos") : 0L;
    }

    public Long getTratamientosDisponibles() {
        return metricasPrincipales != null ? (Long) metricasPrincipales.get("tratamientosDisponibles") : 0L;
    }

    // Métodos para obtener datos de gráficas como JSON strings (para Chart.js)
    public String getEvolucionCitasJson() {
        if (evolucionCitasData == null || evolucionCitasData.isEmpty()) {
            return "{}";
        }
        
        StringBuilder json = new StringBuilder();
        json.append("{\"labels\":[");
        
        for (int i = 0; i < evolucionCitasData.size(); i++) {
            if (i > 0) json.append(",");
            json.append("\"").append(evolucionCitasData.get(i).get("semana")).append("\"");
        }
        
        json.append("],\"datasets\":[{\"label\":\"Citas\",\"data\":[");
        
        for (int i = 0; i < evolucionCitasData.size(); i++) {
            if (i > 0) json.append(",");
            json.append(evolucionCitasData.get(i).get("citas"));
        }
        
        json.append("],\"borderColor\":\"rgb(75, 192, 192)\",\"backgroundColor\":\"rgba(75, 192, 192, 0.2)\"}]}");
        
        return json.toString();
    }

    public String getIngresosMensualesJson() {
        if (ingresosMensualesData == null || ingresosMensualesData.isEmpty()) {
            return "{}";
        }
        
        StringBuilder json = new StringBuilder();
        json.append("{\"labels\":[");
        
        for (int i = 0; i < ingresosMensualesData.size(); i++) {
            if (i > 0) json.append(",");
            json.append("\"").append(ingresosMensualesData.get(i).get("mes")).append("\"");
        }
        
        json.append("],\"datasets\":[{\"label\":\"Ingresos (Q)\",\"data\":[");
        
        for (int i = 0; i < ingresosMensualesData.size(); i++) {
            if (i > 0) json.append(",");
            json.append(ingresosMensualesData.get(i).get("ingresos"));
        }
        
        json.append("],\"backgroundColor\":\"rgba(54, 162, 235, 0.8)\",\"borderColor\":\"rgb(54, 162, 235)\"}]}");
        
        return json.toString();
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
    public Map<String, Object> getMetricasPrincipales() { return metricasPrincipales; }
    public void setMetricasPrincipales(Map<String, Object> metricasPrincipales) { this.metricasPrincipales = metricasPrincipales; }

    public List<Map<String, Object>> getEvolucionCitasData() { return evolucionCitasData; }
    public void setEvolucionCitasData(List<Map<String, Object>> evolucionCitasData) { this.evolucionCitasData = evolucionCitasData; }

    public List<Map<String, Object>> getIngresosMensualesData() { return ingresosMensualesData; }
    public void setIngresosMensualesData(List<Map<String, Object>> ingresosMensualesData) { this.ingresosMensualesData = ingresosMensualesData; }

    public List<Map<String, Object>> getTratamientosFrecuentesData() { return tratamientosFrecuentesData; }
    public void setTratamientosFrecuentesData(List<Map<String, Object>> tratamientosFrecuentesData) { this.tratamientosFrecuentesData = tratamientosFrecuentesData; }

    public List<Map<String, Object>> getActividadOdontologosData() { return actividadOdontologosData; }
    public void setActividadOdontologosData(List<Map<String, Object>> actividadOdontologosData) { this.actividadOdontologosData = actividadOdontologosData; }

    public List<Map<String, Object>> getTendenciaPacientesData() { return tendenciaPacientesData; }
    public void setTendenciaPacientesData(List<Map<String, Object>> tendenciaPacientesData) { this.tendenciaPacientesData = tendenciaPacientesData; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public boolean isCargando() { return cargando; }
    public void setCargando(boolean cargando) { this.cargando = cargando; }
}