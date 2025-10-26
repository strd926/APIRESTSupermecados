package com.proyectofinal.examenfinal.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notificaciones")
public class Notificacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String mensaje;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoNotificacion tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PrioridadNotificacion prioridad;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_leida")
    private LocalDateTime fechaLeida;

    @Column(nullable = false)
    private Boolean leida = false;

    @Column(name = "usuario_destinatario")
    private String usuarioDestinatario;

    @Column(name = "entidad_relacionada_id")
    private Long entidadRelacionadaId;

    @Column(name = "entidad_relacionada_tipo")
    private String entidadRelacionadaTipo;

    @Column(name = "accion_url")
    private String accionUrl;

    @Column(name = "fecha_expiracion")
    private LocalDateTime fechaExpiracion;

    // Constructores
    public Notificacion() {
        this.fechaCreacion = LocalDateTime.now();
    }

    public Notificacion(String titulo, String mensaje, TipoNotificacion tipo, PrioridadNotificacion prioridad) {
        this();
        this.titulo = titulo;
        this.mensaje = mensaje;
        this.tipo = tipo;
        this.prioridad = prioridad;
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public TipoNotificacion getTipo() { return tipo; }
    public void setTipo(TipoNotificacion tipo) { this.tipo = tipo; }

    public PrioridadNotificacion getPrioridad() { return prioridad; }
    public void setPrioridad(PrioridadNotificacion prioridad) { this.prioridad = prioridad; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaLeida() { return fechaLeida; }
    public void setFechaLeida(LocalDateTime fechaLeida) { this.fechaLeida = fechaLeida; }

    public Boolean getLeida() { return leida; }
    public void setLeida(Boolean leida) { this.leida = leida; }

    public String getUsuarioDestinatario() { return usuarioDestinatario; }
    public void setUsuarioDestinatario(String usuarioDestinatario) { this.usuarioDestinatario = usuarioDestinatario; }

    public Long getEntidadRelacionadaId() { return entidadRelacionadaId; }
    public void setEntidadRelacionadaId(Long entidadRelacionadaId) { this.entidadRelacionadaId = entidadRelacionadaId; }

    public String getEntidadRelacionadaTipo() { return entidadRelacionadaTipo; }
    public void setEntidadRelacionadaTipo(String entidadRelacionadaTipo) { this.entidadRelacionadaTipo = entidadRelacionadaTipo; }

    public String getAccionUrl() { return accionUrl; }
    public void setAccionUrl(String accionUrl) { this.accionUrl = accionUrl; }

    public LocalDateTime getFechaExpiracion() { return fechaExpiracion; }
    public void setFechaExpiracion(LocalDateTime fechaExpiracion) { this.fechaExpiracion = fechaExpiracion; }

    // Métodos de utilidad
    public void marcarComoLeida() {
        this.leida = true;
        this.fechaLeida = LocalDateTime.now();
    }

    public boolean estaExpirada() {
        return fechaExpiracion != null && LocalDateTime.now().isAfter(fechaExpiracion);
    }
}