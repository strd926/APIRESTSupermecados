package com.proyectofinal.examenfinal.models;

import com.proyectofinal.examenfinal.enums.EstadoCita;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "cita")
public class Cita {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "paciente_id")
    private Paciente paciente;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "odontologo_id")
    private Odontologo odontologo;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "tratamiento_id")
    private TratamientoOdontologico tratamiento;

    @NotNull(message = "La fecha y hora de la cita es requerida")
    @Column(name = "fecha_hora")
    private LocalDateTime fechaHora;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado")
    private EstadoCita estado = EstadoCita.PENDIENTE;

    @Lob
    @Column(name = "observaciones")
    private String observaciones;

    @Lob
    @Column(name = "motivo_consulta")
    private String motivoConsulta;

    @Lob
    @Column(name = "diagnostico")
    private String diagnostico;

    @Lob
    @Column(name = "tratamiento_realizado")
    private String tratamientoRealizado;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_creacion")
    private Date fechaCreacion;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_actualizacion")
    private Date fechaActualizacion;

    // Relación con historial de cambios
    @OneToMany(mappedBy = "cita", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("fechaCambio DESC")
    private List<HistorialCita> historial = new ArrayList<>();

    // Relación futura con facturación (se implementará más adelante)
    // @OneToOne(mappedBy = "cita")
    // private Factura factura;

    @PrePersist
    protected void onCreate() {
        fechaCreacion = new Date();
        fechaActualizacion = new Date();
    }

    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = new Date();
    }

    // Constructors
    public Cita() {}

    public Cita(Paciente paciente, Odontologo odontologo, TratamientoOdontologico tratamiento, LocalDateTime fechaHora) {
        this.paciente = paciente;
        this.odontologo = odontologo;
        this.tratamiento = tratamiento;
        this.fechaHora = fechaHora;
    }

    // Métodos de utilidad
    public boolean esPendiente() {
        return EstadoCita.PENDIENTE.equals(estado);
    }

    public boolean esConfirmada() {
        return EstadoCita.CONFIRMADA.equals(estado);
    }

    public boolean esCancelada() {
        return EstadoCita.CANCELADA.equals(estado);
    }

    public boolean esReprogramada() {
        return EstadoCita.REPROGRAMADA.equals(estado);
    }

    public boolean esAtendida() {
        return EstadoCita.ATENDIDA.equals(estado);
    }

    public boolean puedeSerCancelada() {
        return esPendiente() || esConfirmada();
    }

    public boolean puedeSerReprogramada() {
        return esPendiente() || esConfirmada();
    }

    public boolean puedeSerAtendida() {
        return esConfirmada();
    }

    public boolean puedeSerConfirmada() {
        return esPendiente();
    }

    public LocalDateTime getFechaHoraFin() {
        if (fechaHora != null && tratamiento != null && tratamiento.getDuracionMinutos() != null) {
            return fechaHora.plusMinutes(tratamiento.getDuracionMinutos());
        }
        return fechaHora;
    }

    public String getDuracionFormateada() {
        if (tratamiento != null) {
            return tratamiento.getDuracionFormateada();
        }
        return "No especificada";
    }

    public void cambiarEstado(EstadoCita nuevoEstado, String motivo, String usuario) {
        EstadoCita estadoAnterior = this.estado;
        this.estado = nuevoEstado;
        
        // Crear registro en el historial
        HistorialCita historialItem = new HistorialCita();
        historialItem.setCita(this);
        historialItem.setEstadoAnterior(estadoAnterior);
        historialItem.setEstadoNuevo(nuevoEstado);
        historialItem.setMotivoCambio(motivo);
        historialItem.setUsuarioModificacion(usuario);
        historialItem.setFechaCambio(new Date());
        
        if (historial == null) {
            historial = new ArrayList<>();
        }
        historial.add(historialItem);
    }

    public boolean tieneConflictoHorario(LocalDateTime nuevaFechaHora, Integer nuevaDuracion) {
        if (fechaHora == null || nuevaFechaHora == null) {
            return false;
        }

        LocalDateTime inicioExistente = fechaHora;
        LocalDateTime finExistente = getFechaHoraFin();
        
        LocalDateTime inicioNuevo = nuevaFechaHora;
        LocalDateTime finNuevo = nuevaFechaHora.plusMinutes(nuevaDuracion != null ? nuevaDuracion : 30);

        // Verificar si hay solapamiento
        return inicioExistente.isBefore(finNuevo) && finExistente.isAfter(inicioNuevo);
    }

    public String getPacienteNombre() {
        return paciente != null ? paciente.getNombreCompleto() : "Sin paciente";
    }

    public String getOdontologoNombre() {
        return odontologo != null ? odontologo.getNombreCompleto() : "Sin odontólogo";
    }

    public String getTratamientoNombre() {
        return tratamiento != null ? tratamiento.getNombre() : "Sin tratamiento";
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public Odontologo getOdontologo() {
        return odontologo;
    }

    public void setOdontologo(Odontologo odontologo) {
        this.odontologo = odontologo;
    }

    public TratamientoOdontologico getTratamiento() {
        return tratamiento;
    }

    public void setTratamiento(TratamientoOdontologico tratamiento) {
        this.tratamiento = tratamiento;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public EstadoCita getEstado() {
        return estado;
    }

    public void setEstado(EstadoCita estado) {
        this.estado = estado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public String getMotivoConsulta() {
        return motivoConsulta;
    }

    public void setMotivoConsulta(String motivoConsulta) {
        this.motivoConsulta = motivoConsulta;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public void setDiagnostico(String diagnostico) {
        this.diagnostico = diagnostico;
    }

    public String getTratamientoRealizado() {
        return tratamientoRealizado;
    }

    public void setTratamientoRealizado(String tratamientoRealizado) {
        this.tratamientoRealizado = tratamientoRealizado;
    }

    public Date getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(Date fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public Date getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(Date fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    public List<HistorialCita> getHistorial() {
        return historial;
    }

    public void setHistorial(List<HistorialCita> historial) {
        this.historial = historial;
    }

    @Override
    public String toString() {
        return "Cita{" +
                "id=" + id +
                ", paciente=" + (paciente != null ? paciente.getNombreCompleto() : "null") +
                ", odontologo=" + (odontologo != null ? odontologo.getNombreCompleto() : "null") +
                ", tratamiento=" + (tratamiento != null ? tratamiento.getNombre() : "null") +
                ", fechaHora=" + fechaHora +
                ", estado=" + estado +
                ", fechaCreacion=" + fechaCreacion +
                '}';
    }
}