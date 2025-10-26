package com.proyectofinal.examenfinal.controllers;

import com.proyectofinal.examenfinal.enums.RolUsuario;
import com.proyectofinal.examenfinal.models.EspecialidadOdontologica;
import com.proyectofinal.examenfinal.models.TratamientoOdontologico;
import com.proyectofinal.examenfinal.repositories.EspecialidadOdontologicaRepository;
import com.proyectofinal.examenfinal.security.RequireRole;
import com.proyectofinal.examenfinal.security.SecurityContext;
import com.proyectofinal.examenfinal.services.TratamientoOdontologicoService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;

@Named
@ViewScoped
public class TratamientoOdontologicoBean implements Serializable {

    @Inject
    private TratamientoOdontologicoService tratamientoService;

    @Inject
    private EspecialidadOdontologicaRepository especialidadRepository;

    @Inject
    private Validator validator;

    private TratamientoOdontologico selected;
    private boolean dialogVisible;
    private String filtroNombre;
    private EspecialidadOdontologica filtroEspecialidad;
    private BigDecimal filtroPrecioMinimo;
    private BigDecimal filtroPrecioMaximo;
    private Integer filtroDuracionMinima;
    private Integer filtroDuracionMaxima;
    private Boolean filtroActivo;

    @PostConstruct
    public void init() {
        selected = new TratamientoOdontologico();
        dialogVisible = false;
    }

    /**
     * Obtiene la lista de tratamientos
     */
    public List<TratamientoOdontologico> getList() {
        // Si hay filtros aplicados, usar búsqueda por criterios
        if (hayFiltrosAplicados()) {
            return tratamientoService.buscarPorCriterios(filtroNombre, filtroEspecialidad, 
                                                       filtroPrecioMinimo, filtroPrecioMaximo,
                                                       filtroDuracionMinima, filtroDuracionMaxima,
                                                       filtroActivo);
        }
        
        // Si solo hay filtro de nombre, usar búsqueda por nombre
        if (filtroNombre != null && !filtroNombre.trim().isEmpty()) {
            return tratamientoService.buscarPorNombre(filtroNombre);
        }
        
        return tratamientoService.obtenerTodos();
    }

    /**
     * Verifica si hay filtros aplicados
     */
    private boolean hayFiltrosAplicados() {
        return filtroEspecialidad != null || filtroPrecioMinimo != null || filtroPrecioMaximo != null ||
               filtroDuracionMinima != null || filtroDuracionMaxima != null || filtroActivo != null;
    }

    /**
     * Obtiene todas las especialidades disponibles
     */
    public List<EspecialidadOdontologica> getEspecialidadesDisponibles() {
        return especialidadRepository.findAllActive();
    }

    /**
     * Abre el diálogo para crear un nuevo tratamiento
     */
    public void newItem() {
        clearFacesMessages();
        selected = new TratamientoOdontologico();
        
        // Establecer valores por defecto
        selected.setDuracionMinutos(30); // 30 minutos por defecto
        selected.setCosto(new BigDecimal("100.00")); // Q100 por defecto
        selected.setActivo(true);
        
        dialogVisible = true;
    }

    /**
     * Abre el diálogo para editar un tratamiento existente
     */
    public void edit(TratamientoOdontologico tratamiento) {
        clearFacesMessages();
        this.selected = new TratamientoOdontologico(); // Crear nueva instancia para evitar modificaciones directas
        this.selected.setId(tratamiento.getId());
        this.selected.setNombre(tratamiento.getNombre());
        this.selected.setDescripcion(tratamiento.getDescripcion());
        this.selected.setDuracionMinutos(tratamiento.getDuracionMinutos());
        
        // Para el costo, copiar los valores sin activar el historial
        this.selected.setCostoAnterior(tratamiento.getCostoAnterior());
        this.selected.setFechaUltimoCambioPrecio(tratamiento.getFechaUltimoCambioPrecio());
        this.selected.setCostoSinHistorial(tratamiento.getCosto());
        
        this.selected.setEspecialidad(tratamiento.getEspecialidad());
        this.selected.setActivo(tratamiento.getActivo());
        
        dialogVisible = true;
    }

    /**
     * Guarda el tratamiento (crear o actualizar)
     */
    public void save() {
        try {
            // Validaciones básicas
            Set<ConstraintViolation<TratamientoOdontologico>> violations = validator.validate(selected);

            if (!violations.isEmpty()) {
                mostrarErroresValidacion(violations);
                return;
            }

            // Validaciones adicionales
            tratamientoService.validarTratamiento(selected);

            tratamientoService.guardar(selected);
            dialogVisible = false;
            mostrarMensajeExito("Tratamiento guardado exitosamente");
            selected = new TratamientoOdontologico();
        } catch (IllegalArgumentException e) {
            System.err.println("Error de validación: " + e.getMessage());
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
            FacesContext.getCurrentInstance().validationFailed();
        } catch (Exception e) {
            System.err.println("Error al guardar tratamiento: " + e.getMessage());
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Error al guardar el tratamiento: " + e.getMessage()));
            FacesContext.getCurrentInstance().validationFailed();
        }
    }

    /**
     * Cambia el estado del tratamiento (activa o desactiva según el estado actual)
     */
    public void cambiarEstadoTratamiento(TratamientoOdontologico tratamiento) {
        try {
            if (tratamiento.getActivo()) {
                tratamientoService.eliminar(tratamiento.getId());
                mostrarMensajeExito("Tratamiento desactivado exitosamente");
            } else {
                tratamientoService.cambiarEstado(tratamiento.getId(), true);
                mostrarMensajeExito("Tratamiento activado exitosamente");
            }
        } catch (Exception e) {
            mostrarMensajeError("Error al cambiar el estado del tratamiento");
        }
    }

    /**
     * Cancela el diálogo
     */
    public void cancelar() {
        dialogVisible = false;
        selected = new TratamientoOdontologico();
    }

    /**
     * Limpia todos los filtros
     */
    public void limpiarFiltros() {
        filtroNombre = null;
        filtroEspecialidad = null;
        filtroPrecioMinimo = null;
        filtroPrecioMaximo = null;
        filtroDuracionMinima = null;
        filtroDuracionMaxima = null;
        filtroActivo = null;
    }

    /**
     * Obtiene el nombre de la especialidad para mostrar en la tabla
     */
    public String getEspecialidadNombre(TratamientoOdontologico tratamiento) {
        if (tratamiento.getEspecialidad() != null) {
            return tratamiento.getEspecialidad().getNombre();
        }
        return "Sin especialidad";
    }

    /**
     * Obtiene el indicador de cambio de precio
     */
    public String getIndicadorCambioPrecio(TratamientoOdontologico tratamiento) {
        if (tratamiento.tuvoCambioPrecio()) {
            return tratamiento.getVariacionPrecio();
        }
        return "";
    }

    /**
     * Verifica si el tratamiento tuvo cambio de precio
     */
    public boolean tuvoCambioPrecio(TratamientoOdontologico tratamiento) {
        return tratamiento.tuvoCambioPrecio();
    }

    // Métodos auxiliares
    private void mostrarErroresValidacion(Set<ConstraintViolation<TratamientoOdontologico>> violations) {
        for (ConstraintViolation<TratamientoOdontologico> violation : violations) {
            String field = violation.getPropertyPath().toString();
            String message = violation.getMessage();
            String label = getFieldLabel(field);

            FacesContext.getCurrentInstance().addMessage("frmTratamiento:" + field,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, label + ": " + message, null));
        }
        FacesContext.getCurrentInstance().validationFailed();
    }

    private void clearFacesMessages() {
        FacesContext ctx = FacesContext.getCurrentInstance();
        if (ctx == null) return;
        for (Iterator<FacesMessage> it = ctx.getMessages(); it.hasNext(); ) {
            it.next();
            it.remove();
        }
    }

    private String getFieldLabel(String fieldName) {
        Map<String, String> labels = new HashMap<>();
        labels.put("nombre", "Nombre");
        labels.put("descripcion", "Descripción");
        labels.put("duracionMinutos", "Duración");
        labels.put("costo", "Costo");
        labels.put("especialidad", "Especialidad");

        return labels.getOrDefault(fieldName, fieldName);
    }

    private void mostrarMensajeExito(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", mensaje));
    }

    private void mostrarMensajeError(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", mensaje));
    }

    // Getters and Setters
    public TratamientoOdontologico getSelected() {
        return selected;
    }

    public void setSelected(TratamientoOdontologico selected) {
        this.selected = selected;
    }

    public boolean isDialogVisible() {
        return dialogVisible;
    }

    public void setDialogVisible(boolean dialogVisible) {
        this.dialogVisible = dialogVisible;
    }

    public String getFiltroNombre() {
        return filtroNombre;
    }

    public void setFiltroNombre(String filtroNombre) {
        this.filtroNombre = filtroNombre;
    }

    public EspecialidadOdontologica getFiltroEspecialidad() {
        return filtroEspecialidad;
    }

    public void setFiltroEspecialidad(EspecialidadOdontologica filtroEspecialidad) {
        this.filtroEspecialidad = filtroEspecialidad;
    }

    public BigDecimal getFiltroPrecioMinimo() {
        return filtroPrecioMinimo;
    }

    public void setFiltroPrecioMinimo(BigDecimal filtroPrecioMinimo) {
        this.filtroPrecioMinimo = filtroPrecioMinimo;
    }

    public BigDecimal getFiltroPrecioMaximo() {
        return filtroPrecioMaximo;
    }

    public void setFiltroPrecioMaximo(BigDecimal filtroPrecioMaximo) {
        this.filtroPrecioMaximo = filtroPrecioMaximo;
    }

    public Integer getFiltroDuracionMinima() {
        return filtroDuracionMinima;
    }

    public void setFiltroDuracionMinima(Integer filtroDuracionMinima) {
        this.filtroDuracionMinima = filtroDuracionMinima;
    }

    public Integer getFiltroDuracionMaxima() {
        return filtroDuracionMaxima;
    }

    public void setFiltroDuracionMaxima(Integer filtroDuracionMaxima) {
        this.filtroDuracionMaxima = filtroDuracionMaxima;
    }

    public Boolean getFiltroActivo() {
        return filtroActivo;
    }

    public void setFiltroActivo(Boolean filtroActivo) {
        this.filtroActivo = filtroActivo;
    }
}