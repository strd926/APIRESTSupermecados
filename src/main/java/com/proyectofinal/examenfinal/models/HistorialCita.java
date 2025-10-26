package com.proyectofinal.examenfinal.models;

import com.proyectofinal.examenfinal.enums.EstadoCita;
import jakarta.persistence.*;

import java.util.Date;

@Entity
@Table(name = "historial_cita")
public class HistorialCita {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cita_id")
    private Cita cita;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_anterior")
    private EstadoCita estadoAnterior;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_nuevo")
    private EstadoCita estadoNuevo;

    @Column(name = "motivo_cambio", length = 500)
    private String motivoCambio;

    @Column(name = "usuario_modificacion", length = 100)
    private String usuarioModificacion;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_cambio")
    private Date fechaCambio;

    @PrePersist
    protected void onCreate() {
        if (fechaCambio == null) {
            fechaCambio = new Date();
        }
    }

    // Constructors
    public HistorialCita() {}

    public HistorialCita(Cita cita, EstadoCita estadoAnterior, EstadoCita estadoNuevo, String motivoCambio, String usuarioModificacion) {
        this.cita = cita;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.motivoCambio = motivoCambio;
        this.usuarioModificacion = usuarioModificacion;
        this.fechaCambio = new Date();
    }

    // Métodos de utilidad
    public String getDescripcionCambio() {
        StringBuilder sb = new StringBuilder();
        
        if (estadoAnterior != null) {
            sb.append("De ").append(estadoAnterior.getDisplayName());
        } else {
            sb.append("Estado inicial");
        }
        
        sb.append(" a ").append(estadoNuevo.getDisplayName());
        
        if (motivoCambio != null && !motivoCambio.trim().isEmpty()) {
            sb.append(" - ").append(motivoCambio);
        }
        
        return sb.toString();
    }

    public boolean esCambioImportante() {
        // Considerar cambios importantes: cancelaciones, reprogramaciones, atenciones
        return estadoNuevo == EstadoCita.CANCELADA || 
               estadoNuevo == EstadoCita.REPROGRAMADA || 
               estadoNuevo == EstadoCita.ATENDIDA;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Cita getCita() {
        return cita;
    }

    public void setCita(Cita cita) {
        this.cita = cita;
    }

    public EstadoCita getEstadoAnterior() {
        return estadoAnterior;
    }

    public void setEstadoAnterior(EstadoCita estadoAnterior) {
        this.estadoAnterior = estadoAnterior;
    }

    public EstadoCita getEstadoNuevo() {
        return estadoNuevo;
    }

    public void setEstadoNuevo(EstadoCita estadoNuevo) {
        this.estadoNuevo = estadoNuevo;
    }

    public String getMotivoCambio() {
        return motivoCambio;
    }

    public void setMotivoCambio(String motivoCambio) {
        this.motivoCambio = motivoCambio;
    }

    public String getUsuarioModificacion() {
        return usuarioModificacion;
    }

    public void setUsuarioModificacion(String usuarioModificacion) {
        this.usuarioModificacion = usuarioModificacion;
    }

    public Date getFechaCambio() {
        return fechaCambio;
    }

    public void setFechaCambio(Date fechaCambio) {
        this.fechaCambio = fechaCambio;
    }

    @Override
    public String toString() {
        return "HistorialCita{" +
                "id=" + id +
                ", estadoAnterior=" + estadoAnterior +
                ", estadoNuevo=" + estadoNuevo +
                ", motivoCambio='" + motivoCambio + '\'' +
                ", usuarioModificacion='" + usuarioModificacion + '\'' +
                ", fechaCambio=" + fechaCambio +
                '}';
    }
}