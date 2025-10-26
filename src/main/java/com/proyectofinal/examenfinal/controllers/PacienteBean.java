package com.proyectofinal.examenfinal.controllers;

import com.proyectofinal.examenfinal.models.Paciente;
import com.proyectofinal.examenfinal.services.PacienteService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.*;

@Named
@ViewScoped
public class PacienteBean implements Serializable {

    @Inject
    private PacienteService pacienteService;

    @Inject
    private Validator validator;

    private Paciente selected;
    private boolean dialogVisible;
    private String filtroNombre;
    private String filtroDpi;
    private Integer filtroEdadMinima;
    private Integer filtroEdadMaxima;

    @PostConstruct
    public void init() {
        selected = new Paciente();
        dialogVisible = false;
    }

    /**
     * Obtiene la lista de pacientes
     */
    public List<Paciente> getList() {
        // Si hay filtros aplicados, usar búsqueda por criterios
        if (hayFiltrosAplicados()) {
            return pacienteService.buscarPorCriterios(filtroNombre, filtroDpi, filtroEdadMinima, filtroEdadMaxima);
        }
        
        // Si solo hay filtro de nombre, usar búsqueda por nombre
        if (filtroNombre != null && !filtroNombre.trim().isEmpty()) {
            return pacienteService.buscarPorNombre(filtroNombre);
        }
        
        return pacienteService.obtenerTodos();
    }

    /**
     * Verifica si hay filtros aplicados
     */
    private boolean hayFiltrosAplicados() {
        return (filtroDpi != null && !filtroDpi.trim().isEmpty()) ||
               filtroEdadMinima != null || filtroEdadMaxima != null;
    }

    /**
     * Abre el diálogo para crear un nuevo paciente
     */
    public void newItem() {
        clearFacesMessages();
        selected = new Paciente();
        dialogVisible = true;
    }

    /**
     * Abre el diálogo para editar un paciente existente
     */
    public void edit(Paciente paciente) {
        clearFacesMessages();
        this.selected = new Paciente(); // Crear nueva instancia para evitar modificaciones directas
        this.selected.setId(paciente.getId());
        this.selected.setNombreCompleto(paciente.getNombreCompleto());
        this.selected.setDpi(paciente.getDpi());
        this.selected.setFechaNacimiento(paciente.getFechaNacimiento());
        this.selected.setTelefono(paciente.getTelefono());
        this.selected.setDireccion(paciente.getDireccion());
        this.selected.setAlergias(paciente.getAlergias());
        this.selected.setCondicionesMedicas(paciente.getCondicionesMedicas());
        this.selected.setObservaciones(paciente.getObservaciones());
        dialogVisible = true;
    }

    /**
     * Guarda el paciente (crear o actualizar)
     */
    public void save() {
        try {
            // Validaciones básicas
            Set<ConstraintViolation<Paciente>> violations = validator.validate(selected);

            if (!violations.isEmpty()) {
                mostrarErroresValidacion(violations);
                return;
            }

            // Validaciones adicionales
            pacienteService.validarPaciente(selected);

            pacienteService.guardar(selected);
            dialogVisible = false;
            mostrarMensajeExito("Paciente guardado exitosamente");
            selected = new Paciente();
        } catch (IllegalArgumentException e) {
            System.err.println("Error de validación: " + e.getMessage());
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
            FacesContext.getCurrentInstance().validationFailed();
        } catch (Exception e) {
            System.err.println("Error al guardar paciente: " + e.getMessage());
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Error al guardar el paciente: " + e.getMessage()));
            FacesContext.getCurrentInstance().validationFailed();
        }
    }

    /**
     * Elimina un paciente
     */
    public void delete(Paciente paciente) {
        try {
            pacienteService.eliminar(paciente.getId());
            mostrarMensajeExito("Paciente eliminado exitosamente");
        } catch (Exception e) {
            mostrarMensajeError("Error al eliminar el paciente");
        }
    }

    /**
     * Cancela el diálogo
     */
    public void cancelar() {
        dialogVisible = false;
        selected = new Paciente();
    }

    /**
     * Limpia todos los filtros
     */
    public void limpiarFiltros() {
        filtroNombre = null;
        filtroDpi = null;
        filtroEdadMinima = null;
        filtroEdadMaxima = null;
    }

    /**
     * Obtiene la fecha máxima permitida (hoy)
     */
    public LocalDate getFechaMaxima() {
        return LocalDate.now();
    }

    /**
     * Obtiene la fecha mínima permitida (120 años atrás)
     */
    public LocalDate getFechaMinima() {
        return LocalDate.now().minusYears(120);
    }

    // Métodos auxiliares
    private void mostrarErroresValidacion(Set<ConstraintViolation<Paciente>> violations) {
        for (ConstraintViolation<Paciente> violation : violations) {
            String field = violation.getPropertyPath().toString();
            String message = violation.getMessage();
            String label = getFieldLabel(field);

            FacesContext.getCurrentInstance().addMessage("frmPaciente:" + field,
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
        labels.put("nombreCompleto", "Nombre Completo");
        labels.put("dpi", "DPI");
        labels.put("fechaNacimiento", "Fecha de Nacimiento");
        labels.put("telefono", "Teléfono");
        labels.put("direccion", "Dirección");
        labels.put("alergias", "Alergias");
        labels.put("condicionesMedicas", "Condiciones Médicas");
        labels.put("observaciones", "Observaciones");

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

    private void mostrarMensajeInfo(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Información", mensaje));
    }

    // Getters and Setters
    public Paciente getSelected() {
        return selected;
    }

    public void setSelected(Paciente selected) {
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

    public String getFiltroDpi() {
        return filtroDpi;
    }

    public void setFiltroDpi(String filtroDpi) {
        this.filtroDpi = filtroDpi;
    }

    public Integer getFiltroEdadMinima() {
        return filtroEdadMinima;
    }

    public void setFiltroEdadMinima(Integer filtroEdadMinima) {
        this.filtroEdadMinima = filtroEdadMinima;
    }

    public Integer getFiltroEdadMaxima() {
        return filtroEdadMaxima;
    }

    public void setFiltroEdadMaxima(Integer filtroEdadMaxima) {
        this.filtroEdadMaxima = filtroEdadMaxima;
    }
}