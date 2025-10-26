package com.proyectofinal.examenfinal.controllers;

import com.proyectofinal.examenfinal.enums.EstadoCita;
import com.proyectofinal.examenfinal.models.*;
import com.proyectofinal.examenfinal.repositories.OdontologoRepository;
import com.proyectofinal.examenfinal.repositories.PacienteRepository;
import com.proyectofinal.examenfinal.repositories.TratamientoOdontologicoRepository;
import com.proyectofinal.examenfinal.services.CitaService;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.ArrayList;

@Named
@ViewScoped
public class CitaBean implements Serializable {

    @Inject
    private CitaService citaService;

    @Inject
    private PacienteRepository pacienteRepository;

    @Inject
    private OdontologoRepository odontologoRepository;

    @Inject
    private TratamientoOdontologicoRepository tratamientoRepository;

    @Inject
    private Validator validator;

    private Cita selected;
    private boolean dialogVisible;
    private boolean dialogCambioEstadoVisible;
    
    // Filtros
    private Paciente filtroPaciente;
    private Odontologo filtroOdontologo;
    private String filtroNombre;
    private EstadoCita filtroEstado;
    private LocalDate filtroFechaInicio;
    private LocalDate filtroFechaFin;
    
    // Para cambio de estado
    private EstadoCita nuevoEstado;
    private String motivoCambio;
    private String diagnostico;
    private String tratamientoRealizado;
    private LocalDateTime nuevaFechaHora;

    @PostConstruct
    public void init() {
        selected = new Cita();
        dialogVisible = false;
        dialogCambioEstadoVisible = false;
        
        // Establecer fecha por defecto para filtros (desde hace una semana hasta dentro de un mes)
        filtroFechaInicio = LocalDate.now().minusDays(7);
        filtroFechaFin = LocalDate.now().plusMonths(1);
    }

    /**
     * Obtiene la lista de citas
     */
    public List<Cita> getList() {
        try {
            System.out.println("CitaBean: Obteniendo lista de citas...");
            System.out.println("CitaBean: Filtros - Paciente: " + filtroPaciente + ", Odontologo: " + filtroOdontologo + ", Estado: " + filtroEstado);
            System.out.println("CitaBean: Fechas - Inicio: " + filtroFechaInicio + ", Fin: " + filtroFechaFin);
            System.out.println("CitaBean: Filtro nombre: '" + filtroNombre + "'");
            
            // Obtener todas las citas con filtros básicos
            List<Cita> citas = citaService.buscarPorCriterios(filtroPaciente, filtroOdontologo, filtroEstado, 
                                                filtroFechaInicio, filtroFechaFin);
            
            System.out.println("CitaBean: Citas antes del filtro de nombre: " + (citas != null ? citas.size() : "null"));
            
            // Aplicar filtro de nombre si está presente
            if (filtroNombre != null && !filtroNombre.trim().isEmpty()) {
                String filtro = filtroNombre.toLowerCase().trim();
                System.out.println("CitaBean: Aplicando filtro de nombre: '" + filtro + "'");
                
                citas = citas.stream()
                    .filter(cita -> {
                        String nombrePaciente = cita.getPaciente() != null && cita.getPaciente().getNombreCompleto() != null ? 
                            cita.getPaciente().getNombreCompleto().toLowerCase() : "";
                        String nombreTratamiento = cita.getTratamiento() != null && cita.getTratamiento().getNombre() != null ? 
                            cita.getTratamiento().getNombre().toLowerCase() : "";
                        String nombreOdontologo = cita.getOdontologo() != null && cita.getOdontologo().getNombreCompleto() != null ? 
                            cita.getOdontologo().getNombreCompleto().toLowerCase() : "";
                        
                        boolean coincide = nombrePaciente.contains(filtro) || 
                                         nombreTratamiento.contains(filtro) || 
                                         nombreOdontologo.contains(filtro);
                        
                        if (coincide) {
                            System.out.println("CitaBean: Cita coincide - Paciente: " + nombrePaciente + ", Tratamiento: " + nombreTratamiento + ", Odontologo: " + nombreOdontologo);
                        }
                        
                        return coincide;
                    })
                    .collect(java.util.stream.Collectors.toList());
            }
            
            System.out.println("CitaBean: Citas encontradas después del filtro: " + (citas != null ? citas.size() : "null"));
            return citas;
        } catch (Exception e) {
            System.err.println("CitaBean: Error al obtener citas: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Verifica si hay filtros aplicados
     */
    private boolean hayFiltrosAplicados() {
        return filtroPaciente != null || filtroOdontologo != null || filtroEstado != null ||
               filtroFechaInicio != null || filtroFechaFin != null || 
               (filtroNombre != null && !filtroNombre.trim().isEmpty());
    }

    /**
     * Método específico para manejar el cambio del filtro de nombre
     */
    public void onFiltroNombreChange() {
        System.out.println("CitaBean: onFiltroNombreChange llamado con valor: '" + filtroNombre + "'");
        // Este método se ejecuta cuando cambia el filtro de nombre
        // La actualización de la tabla se maneja automáticamente por el p:ajax
    }

    /**
     * Obtiene todos los pacientes disponibles
     */
    public List<Paciente> getPacientesDisponibles() {
        return pacienteRepository.findAllOrderedByName();
    }

    /**
     * Método para autoComplete de pacientes
     */
    public List<Paciente> completePacientes(String query) {
        if (query == null || query.trim().length() < 2) {
            return new ArrayList<>();
        }
        return pacienteRepository.findByNombreContaining(query.trim());
    }

    /**
     * Obtiene todos los odontólogos activos
     */
    public List<Odontologo> getOdontologosDisponibles() {
        return odontologoRepository.findAllActive();
    }

    /**
     * Método para autoComplete de odontólogos
     */
    public List<Odontologo> completeOdontologos(String query) {
        if (query == null || query.trim().length() < 2) {
            return new ArrayList<>();
        }
        return odontologoRepository.findByNombreContaining(query.trim());
    }

    /**
     * Obtiene todos los tratamientos activos
     */
    public List<TratamientoOdontologico> getTratamientosDisponibles() {
        return tratamientoRepository.findAllActive();
    }

    /**
     * Obtiene todos los estados de cita
     */
    public EstadoCita[] getEstadosCita() {
        return EstadoCita.values();
    }

    /**
     * Abre el diálogo para crear una nueva cita
     */
    public void newItem() {
        clearFacesMessages();
        selected = new Cita();
        
        // Establecer fecha y hora por defecto (mañana a las 9:00 AM)
        LocalDateTime manana = LocalDate.now().plusDays(1).atTime(9, 0);
        selected.setFechaHora(manana);
        selected.setEstado(EstadoCita.PENDIENTE);
        
        dialogVisible = true;
    }

    /**
     * Abre el diálogo para editar una cita existente
     */
    public void edit(Cita cita) {
        clearFacesMessages();
        this.selected = new Cita(); // Crear nueva instancia para evitar modificaciones directas
        this.selected.setId(cita.getId());
        this.selected.setPaciente(cita.getPaciente());
        this.selected.setOdontologo(cita.getOdontologo());
        this.selected.setTratamiento(cita.getTratamiento());
        this.selected.setFechaHora(cita.getFechaHora());
        this.selected.setEstado(cita.getEstado());
        this.selected.setMotivoConsulta(cita.getMotivoConsulta());
        this.selected.setObservaciones(cita.getObservaciones());
        this.selected.setDiagnostico(cita.getDiagnostico());
        this.selected.setTratamientoRealizado(cita.getTratamientoRealizado());
        
        dialogVisible = true;
    }

    /**
     * Guarda la cita (crear o actualizar)
     */
    public void save() {
        try {
            // Validaciones básicas
            Set<ConstraintViolation<Cita>> violations = validator.validate(selected);

            if (!violations.isEmpty()) {
                mostrarErroresValidacion(violations);
                return;
            }

            // Validaciones adicionales
            citaService.validarCita(selected);

            citaService.guardar(selected);
            dialogVisible = false;
            mostrarMensajeExito("Cita guardada exitosamente");
            selected = new Cita();
        } catch (IllegalArgumentException e) {
            System.err.println("Error de validación: " + e.getMessage());
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
            FacesContext.getCurrentInstance().validationFailed();
        } catch (Exception e) {
            System.err.println("Error al guardar cita: " + e.getMessage());
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Error al guardar la cita: " + e.getMessage()));
            FacesContext.getCurrentInstance().validationFailed();
        }
    }

    /**
     * Abre el diálogo para cambiar estado de la cita
     */
    public void abrirCambioEstado(Cita cita, EstadoCita estado) {
        clearFacesMessages();
        this.selected = cita;
        this.nuevoEstado = estado;
        this.motivoCambio = "";
        this.diagnostico = "";
        this.tratamientoRealizado = "";
        this.nuevaFechaHora = null;
        
        dialogCambioEstadoVisible = true;
    }

    /**
     * Confirma una cita
     */
    public void confirmarCita(Cita cita) {
        abrirCambioEstado(cita, EstadoCita.CONFIRMADA);
    }
    
    /**
     * Confirma una cita directamente sin modal
     */
    public void confirmarCitaDirecta(Cita cita) {
        try {
            clearFacesMessages();
            citaService.confirmarCita(cita.getId(), "Cita confirmada", "admin");
            
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", 
                "Cita confirmada exitosamente para " + cita.getPaciente().getNombreCompleto()));
        } catch (Exception e) {
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", 
                "Error al confirmar la cita: " + e.getMessage()));
        }
    }

    /**
     * Cancela una cita
     */
    public void cancelarCita(Cita cita) {
        abrirCambioEstado(cita, EstadoCita.CANCELADA);
    }
    
    /**
     * Cancela una cita directamente con confirmación
     */
    public void cancelarCitaDirecta(Cita cita) {
        try {
            clearFacesMessages();
            citaService.cancelarCita(cita.getId(), "Cita cancelada", "admin");
            
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", 
                "Cita cancelada exitosamente para " + cita.getPaciente().getNombreCompleto()));
        } catch (Exception e) {
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", 
                "Error al cancelar la cita: " + e.getMessage()));
        }
    }
    
    /**
     * Completa una cita directamente
     */
    public void completarCitaDirecta(Cita cita) {
        try {
            clearFacesMessages();
            citaService.marcarComoAtendida(cita.getId(), "Tratamiento completado", "Tratamiento realizado exitosamente", "admin");
            
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", 
                "Cita completada exitosamente. Ahora puede generar la factura."));
        } catch (Exception e) {
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", 
                "Error al completar la cita: " + e.getMessage()));
        }
    }
    
    /**
     * Verifica si una cita puede ser completada
     */
    public boolean puedeCompletar(Cita cita) {
        return cita != null && cita.getEstado() == EstadoCita.CONFIRMADA;
    }

    /**
     * Reprograma una cita
     */
    public void reprogramarCita(Cita cita) {
        this.selected = cita;
        this.nuevoEstado = EstadoCita.REPROGRAMADA;
        this.motivoCambio = "";
        this.nuevaFechaHora = cita.getFechaHora().plusDays(1); // Sugerir mañana
        
        dialogCambioEstadoVisible = true;
    }

    /**
     * Marca como atendida
     */
    public void marcarAtendida(Cita cita) {
        abrirCambioEstado(cita, EstadoCita.ATENDIDA);
    }

    /**
     * Ejecuta el cambio de estado
     */
    public void ejecutarCambioEstado() {
        try {
            String usuario = "Usuario Actual"; // TODO: Obtener del contexto de seguridad
            
            switch (nuevoEstado) {
                case CONFIRMADA:
                    citaService.confirmarCita(selected.getId(), motivoCambio, usuario);
                    break;
                case CANCELADA:
                    citaService.cancelarCita(selected.getId(), motivoCambio, usuario);
                    break;
                case REPROGRAMADA:
                    if (nuevaFechaHora == null) {
                        mostrarMensajeError("La nueva fecha y hora son requeridas para reprogramar");
                        return;
                    }
                    citaService.reprogramarCita(selected.getId(), nuevaFechaHora, motivoCambio, usuario);
                    break;
                case ATENDIDA:
                    citaService.marcarComoAtendida(selected.getId(), diagnostico, tratamientoRealizado, usuario);
                    break;
            }
            
            dialogCambioEstadoVisible = false;
            mostrarMensajeExito("Estado de la cita actualizado exitosamente");
            
        } catch (Exception e) {
            mostrarMensajeError("Error al cambiar el estado: " + e.getMessage());
        }
    }

    /**
     * Cancela el diálogo principal
     */
    public void cancelar() {
        dialogVisible = false;
        selected = new Cita();
    }

    /**
     * Cancela el diálogo de cambio de estado
     */
    public void cancelarCambioEstado() {
        dialogCambioEstadoVisible = false;
        motivoCambio = "";
        diagnostico = "";
        tratamientoRealizado = "";
        nuevaFechaHora = null;
    }

    /**
     * Limpia todos los filtros
     */
    public void limpiarFiltros() {
        filtroPaciente = null;
        filtroOdontologo = null;
        filtroEstado = null;
        filtroNombre = null; // Limpiar también el filtro de nombre
        // Restablecer rango de fechas por defecto
        filtroFechaInicio = LocalDate.now().minusDays(7);
        filtroFechaFin = LocalDate.now().plusMonths(1);
    }

    /**
     * Obtiene la fecha formateada para mostrar
     */
    public String getFechaFormateada(Cita cita) {
        if (cita.getFechaHora() != null) {
            return cita.getFechaHora().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        }
        return "";
    }

    /**
     * Verifica si una cita puede cambiar a un estado específico
     */
    public boolean puedeConfirmar(Cita cita) {
        return cita.puedeSerConfirmada();
    }

    public boolean puedeCancelar(Cita cita) {
        return cita.puedeSerCancelada();
    }

    public boolean puedeReprogramar(Cita cita) {
        return cita.puedeSerReprogramada();
    }

    public boolean puedeAtender(Cita cita) {
        return cita.puedeSerAtendida();
    }

    // Métodos auxiliares
    private void mostrarErroresValidacion(Set<ConstraintViolation<Cita>> violations) {
        for (ConstraintViolation<Cita> violation : violations) {
            String field = violation.getPropertyPath().toString();
            String message = violation.getMessage();
            String label = getFieldLabel(field);

            FacesContext.getCurrentInstance().addMessage("frmCita:" + field,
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
        labels.put("paciente", "Paciente");
        labels.put("odontologo", "Odontólogo");
        labels.put("tratamiento", "Tratamiento");
        labels.put("fechaHora", "Fecha y Hora");
        labels.put("motivoConsulta", "Motivo de Consulta");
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

    // Getters and Setters
    public Cita getSelected() { return selected; }
    public void setSelected(Cita selected) { this.selected = selected; }
    
    public boolean isDialogVisible() { return dialogVisible; }
    public void setDialogVisible(boolean dialogVisible) { this.dialogVisible = dialogVisible; }
    
    public boolean isDialogCambioEstadoVisible() { return dialogCambioEstadoVisible; }
    public void setDialogCambioEstadoVisible(boolean dialogCambioEstadoVisible) { this.dialogCambioEstadoVisible = dialogCambioEstadoVisible; }
    
    public Paciente getFiltroPaciente() { return filtroPaciente; }
    public void setFiltroPaciente(Paciente filtroPaciente) { this.filtroPaciente = filtroPaciente; }
    
    public Odontologo getFiltroOdontologo() { return filtroOdontologo; }
    public void setFiltroOdontologo(Odontologo filtroOdontologo) { this.filtroOdontologo = filtroOdontologo; }
    
    public String getFiltroNombre() { return filtroNombre; }
    public void setFiltroNombre(String filtroNombre) { this.filtroNombre = filtroNombre; }
    
    public EstadoCita getFiltroEstado() { return filtroEstado; }
    public void setFiltroEstado(EstadoCita filtroEstado) { this.filtroEstado = filtroEstado; }
    
    public LocalDate getFiltroFechaInicio() { return filtroFechaInicio; }
    public void setFiltroFechaInicio(LocalDate filtroFechaInicio) { this.filtroFechaInicio = filtroFechaInicio; }
    
    public LocalDate getFiltroFechaFin() { return filtroFechaFin; }
    public void setFiltroFechaFin(LocalDate filtroFechaFin) { this.filtroFechaFin = filtroFechaFin; }
    
    public EstadoCita getNuevoEstado() { return nuevoEstado; }
    public void setNuevoEstado(EstadoCita nuevoEstado) { this.nuevoEstado = nuevoEstado; }
    
    public String getMotivoCambio() { return motivoCambio; }
    public void setMotivoCambio(String motivoCambio) { this.motivoCambio = motivoCambio; }
    
    public String getDiagnostico() { return diagnostico; }
    public void setDiagnostico(String diagnostico) { this.diagnostico = diagnostico; }
    
    public String getTratamientoRealizado() { return tratamientoRealizado; }
    public void setTratamientoRealizado(String tratamientoRealizado) { this.tratamientoRealizado = tratamientoRealizado; }
    
    public LocalDateTime getNuevaFechaHora() { return nuevaFechaHora; }
    public void setNuevaFechaHora(LocalDateTime nuevaFechaHora) { this.nuevaFechaHora = nuevaFechaHora; }
}