package com.proyectofinal.examenfinal.controllers;

import com.proyectofinal.examenfinal.enums.DiaSemana;
import com.proyectofinal.examenfinal.models.EspecialidadOdontologica;
import com.proyectofinal.examenfinal.models.Odontologo;
import com.proyectofinal.examenfinal.repositories.EspecialidadOdontologicaRepository;
import com.proyectofinal.examenfinal.services.OdontologoService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import java.io.Serializable;
import java.time.LocalTime;
import java.util.*;

@Named
@ViewScoped
public class OdontologoBean implements Serializable {

    @Inject
    private OdontologoService odontologoService;

    @Inject
    private EspecialidadOdontologicaRepository especialidadRepository;

    @Inject
    private Validator validator;

    private Odontologo selected;
    private boolean dialogVisible;
    private String filtroNombre;
    private EspecialidadOdontologica filtroEspecialidad;
    private Boolean filtroActivo;
    
    // Para el manejo de especialidades en el formulario
    private List<EspecialidadOdontologica> especialidadesSeleccionadas;
    
    // Para el manejo de días laborales
    private List<String> diasLaboralesSeleccionados;

    @PostConstruct
    public void init() {
        selected = new Odontologo();
        dialogVisible = false;
        especialidadesSeleccionadas = new ArrayList<>();
        diasLaboralesSeleccionados = new ArrayList<>();
    }

    /**
     * Obtiene la lista de odontólogos
     */
    public List<Odontologo> getList() {
        // Si hay filtros aplicados, usar búsqueda por criterios
        if (hayFiltrosAplicados()) {
            return odontologoService.buscarPorCriterios(filtroNombre, filtroEspecialidad, filtroActivo);
        }
        
        // Si solo hay filtro de nombre, usar búsqueda por nombre
        if (filtroNombre != null && !filtroNombre.trim().isEmpty()) {
            return odontologoService.buscarPorNombre(filtroNombre);
        }
        
        return odontologoService.obtenerTodos();
    }

    /**
     * Verifica si hay filtros aplicados
     */
    private boolean hayFiltrosAplicados() {
        return filtroEspecialidad != null || filtroActivo != null;
    }

    /**
     * Obtiene todas las especialidades disponibles
     */
    public List<EspecialidadOdontologica> getEspecialidadesDisponibles() {
        return especialidadRepository.findAllActive();
    }

    /**
     * Obtiene todos los días de la semana
     */
    public DiaSemana[] getDiasSemana() {
        return DiaSemana.values();
    }

    /**
     * Abre el diálogo para crear un nuevo odontólogo
     */
    public void newItem() {
        clearFacesMessages();
        selected = new Odontologo();
        especialidadesSeleccionadas = new ArrayList<>();
        diasLaboralesSeleccionados = new ArrayList<>();
        
        // Establecer horario por defecto
        selected.setHoraInicioJornada(LocalTime.of(8, 0));
        selected.setHoraFinJornada(LocalTime.of(17, 0));
        
        dialogVisible = true;
    }

    /**
     * Abre el diálogo para editar un odontólogo existente
     */
    public void edit(Odontologo odontologo) {
        clearFacesMessages();
        this.selected = new Odontologo(); // Crear nueva instancia para evitar modificaciones directas
        this.selected.setId(odontologo.getId());
        this.selected.setNombreCompleto(odontologo.getNombreCompleto());
        this.selected.setNumeroLicencia(odontologo.getNumeroLicencia());
        this.selected.setTelefono(odontologo.getTelefono());
        this.selected.setEmail(odontologo.getEmail());
        this.selected.setHoraInicioJornada(odontologo.getHoraInicioJornada());
        this.selected.setHoraFinJornada(odontologo.getHoraFinJornada());
        this.selected.setActivo(odontologo.getActivo());
        
        // Copiar especialidades
        this.especialidadesSeleccionadas = new ArrayList<>(odontologo.getEspecialidades());
        
        // Copiar días laborales
        this.diasLaboralesSeleccionados = new ArrayList<>(odontologo.getDiasLaboralesList());
        
        dialogVisible = true;
    }

    /**
     * Guarda el odontólogo (crear o actualizar)
     */
    public void save() {
        try {
            // Validaciones básicas
            Set<ConstraintViolation<Odontologo>> violations = validator.validate(selected);

            if (!violations.isEmpty()) {
                mostrarErroresValidacion(violations);
                return;
            }

            // Asignar especialidades seleccionadas
            selected.setEspecialidades(new ArrayList<>(especialidadesSeleccionadas));
            
            // Asignar días laborales seleccionados
            selected.setDiasLaboralesList(diasLaboralesSeleccionados);

            // Validaciones adicionales
            odontologoService.validarOdontologo(selected);

            odontologoService.guardar(selected);
            dialogVisible = false;
            mostrarMensajeExito("Odontólogo guardado exitosamente");
            selected = new Odontologo();
            especialidadesSeleccionadas = new ArrayList<>();
            diasLaboralesSeleccionados = new ArrayList<>();
        } catch (IllegalArgumentException e) {
            System.err.println("Error de validación: " + e.getMessage());
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
            FacesContext.getCurrentInstance().validationFailed();
        } catch (Exception e) {
            System.err.println("Error al guardar odontólogo: " + e.getMessage());
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Error al guardar el odontólogo: " + e.getMessage()));
            FacesContext.getCurrentInstance().validationFailed();
        }
    }

    /**
     * Cambia el estado del odontólogo (activa o desactiva según el estado actual)
     */
    public void cambiarEstadoOdontologo(Odontologo odontologo) {
        try {
            if (odontologo.getActivo()) {
                odontologoService.eliminar(odontologo.getId());
                mostrarMensajeExito("Odontólogo desactivado exitosamente");
            } else {
                odontologoService.cambiarEstado(odontologo.getId(), true);
                mostrarMensajeExito("Odontólogo activado exitosamente");
            }
        } catch (Exception e) {
            mostrarMensajeError("Error al cambiar el estado del odontólogo");
        }
    }

    /**
     * Cancela el diálogo
     */
    public void cancelar() {
        dialogVisible = false;
        selected = new Odontologo();
        especialidadesSeleccionadas = new ArrayList<>();
        diasLaboralesSeleccionados = new ArrayList<>();
    }

    /**
     * Limpia todos los filtros
     */
    public void limpiarFiltros() {
        filtroNombre = null;
        filtroEspecialidad = null;
        filtroActivo = null;
    }

    /**
     * Obtiene las especialidades como string para mostrar en la tabla
     */
    public String getEspecialidadesString(Odontologo odontologo) {
        if (odontologo.getEspecialidades() == null || odontologo.getEspecialidades().isEmpty()) {
            return "Sin especialidades";
        }
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < odontologo.getEspecialidades().size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(odontologo.getEspecialidades().get(i).getNombre());
        }
        return sb.toString();
    }

    /**
     * Obtiene los días laborales como string para mostrar en la tabla
     */
    public String getDiasLaboralesString(Odontologo odontologo) {
        List<String> dias = odontologo.getDiasLaboralesList();
        if (dias == null || dias.isEmpty()) {
            return "Sin días configurados";
        }
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < dias.size(); i++) {
            if (i > 0) sb.append(", ");
            try {
                DiaSemana dia = DiaSemana.valueOf(dias.get(i));
                sb.append(dia.getDisplayName());
            } catch (IllegalArgumentException e) {
                sb.append(dias.get(i));
            }
        }
        return sb.toString();
    }

    /**
     * Obtiene el horario como string para mostrar en la tabla
     */
    public String getHorarioString(Odontologo odontologo) {
        if (odontologo.getHoraInicioJornada() == null || odontologo.getHoraFinJornada() == null) {
            return "Sin horario configurado";
        }
        
        return String.format("%s - %s", 
            odontologo.getHoraInicioJornada().toString(),
            odontologo.getHoraFinJornada().toString());
    }

    // Métodos auxiliares
    private void mostrarErroresValidacion(Set<ConstraintViolation<Odontologo>> violations) {
        for (ConstraintViolation<Odontologo> violation : violations) {
            String field = violation.getPropertyPath().toString();
            String message = violation.getMessage();
            String label = getFieldLabel(field);

            FacesContext.getCurrentInstance().addMessage("frmOdontologo:" + field,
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
        labels.put("numeroLicencia", "Número de Licencia");
        labels.put("telefono", "Teléfono");
        labels.put("email", "Email");
        labels.put("horaInicioJornada", "Hora de Inicio");
        labels.put("horaFinJornada", "Hora de Fin");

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
    public Odontologo getSelected() {
        return selected;
    }

    public void setSelected(Odontologo selected) {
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

    public Boolean getFiltroActivo() {
        return filtroActivo;
    }

    public void setFiltroActivo(Boolean filtroActivo) {
        this.filtroActivo = filtroActivo;
    }

    public List<EspecialidadOdontologica> getEspecialidadesSeleccionadas() {
        return especialidadesSeleccionadas;
    }

    public void setEspecialidadesSeleccionadas(List<EspecialidadOdontologica> especialidadesSeleccionadas) {
        this.especialidadesSeleccionadas = especialidadesSeleccionadas;
    }

    public List<String> getDiasLaboralesSeleccionados() {
        return diasLaboralesSeleccionados;
    }

    public void setDiasLaboralesSeleccionados(List<String> diasLaboralesSeleccionados) {
        this.diasLaboralesSeleccionados = diasLaboralesSeleccionados;
    }
}