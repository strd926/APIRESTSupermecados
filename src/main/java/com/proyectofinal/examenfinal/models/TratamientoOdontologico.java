package com.proyectofinal.examenfinal.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "tratamiento_odontologico")
public class TratamientoOdontologico {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del tratamiento es requerido")
    @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
    @Column(name = "nombre")
    private String nombre;

    @Lob
    @Column(name = "descripcion")
    private String descripcion;

    @NotNull(message = "La duración es requerida")
    @Min(value = 1, message = "La duración debe ser al menos 1 minuto")
    @Column(name = "duracion_minutos")
    private Integer duracionMinutos;

    @NotNull(message = "El costo es requerido")
    @DecimalMin(value = "0.01", message = "El costo debe ser mayor a 0")
    @Column(name = "costo", precision = 10, scale = 2)
    private BigDecimal costo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "especialidad_id")
    private EspecialidadOdontologica especialidad;

    @Column(name = "activo")
    private Boolean activo = true;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_creacion")
    private Date fechaCreacion;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_actualizacion")
    private Date fechaActualizacion;

    // Campos para historial de precios
    @Column(name = "costo_anterior", precision = 10, scale = 2)
    private BigDecimal costoAnterior;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_ultimo_cambio_precio")
    private Date fechaUltimoCambioPrecio;

    // Relaciones futuras (se implementarán cuando creemos las otras entidades)
    // @OneToMany(mappedBy = "tratamiento", fetch = FetchType.LAZY)
    // private List<Cita> citas = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        fechaCreacion = new Date();
        fechaActualizacion = new Date();
    }

    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = new Date();
        
        // Si el costo cambió, guardar historial
        if (costo != null && costoAnterior != null && !costo.equals(costoAnterior)) {
            fechaUltimoCambioPrecio = new Date();
        }
    }

    // Constructors
    public TratamientoOdontologico() {}

    public TratamientoOdontologico(String nombre, BigDecimal costo, Integer duracionMinutos) {
        this.nombre = nombre;
        this.costo = costo;
        this.duracionMinutos = duracionMinutos;
    }

    public TratamientoOdontologico(String nombre, String descripcion, BigDecimal costo, Integer duracionMinutos, EspecialidadOdontologica especialidad) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.costo = costo;
        this.duracionMinutos = duracionMinutos;
        this.especialidad = especialidad;
    }

    // Métodos de utilidad
    public boolean estaActivo() {
        return activo != null && activo;
    }

    public boolean tieneEspecialidad() {
        return especialidad != null;
    }

    public String getDuracionFormateada() {
        if (duracionMinutos == null) {
            return "No especificada";
        }
        
        if (duracionMinutos < 60) {
            return duracionMinutos + " min";
        } else {
            int horas = duracionMinutos / 60;
            int minutos = duracionMinutos % 60;
            if (minutos == 0) {
                return horas + " h";
            } else {
                return horas + " h " + minutos + " min";
            }
        }
    }

    public String getCostoFormateado() {
        if (costo == null) {
            return "Q 0.00";
        }
        return String.format("Q %.2f", costo);
    }

    public boolean tuvoCambioPrecio() {
        return fechaUltimoCambioPrecio != null && costoAnterior != null;
    }

    public String getVariacionPrecio() {
        if (!tuvoCambioPrecio()) {
            return "Sin cambios";
        }
        
        BigDecimal diferencia = costo.subtract(costoAnterior);
        if (diferencia.compareTo(BigDecimal.ZERO) > 0) {
            return String.format("+Q %.2f", diferencia);
        } else {
            return String.format("Q %.2f", diferencia);
        }
    }

    public void actualizarCosto(BigDecimal nuevoCosto) {
        if (this.costo != null && !this.costo.equals(nuevoCosto)) {
            this.costoAnterior = this.costo;
            this.fechaUltimoCambioPrecio = new Date();
        }
        this.costo = nuevoCosto;
    }

    public void setCostoSinHistorial(BigDecimal costo) {
        this.costo = costo;
    }

    public String getNombreCompleto() {
        if (especialidad != null) {
            return nombre + " (" + especialidad.getNombre() + ")";
        }
        return nombre;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getDuracionMinutos() {
        return duracionMinutos;
    }

    public void setDuracionMinutos(Integer duracionMinutos) {
        this.duracionMinutos = duracionMinutos;
    }

    public BigDecimal getCosto() {
        return costo;
    }

    public void setCosto(BigDecimal costo) {
        // Usar el método que maneja el historial
        actualizarCosto(costo);
    }

    public EspecialidadOdontologica getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(EspecialidadOdontologica especialidad) {
        this.especialidad = especialidad;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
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

    public BigDecimal getCostoAnterior() {
        return costoAnterior;
    }

    public void setCostoAnterior(BigDecimal costoAnterior) {
        this.costoAnterior = costoAnterior;
    }

    public Date getFechaUltimoCambioPrecio() {
        return fechaUltimoCambioPrecio;
    }

    public void setFechaUltimoCambioPrecio(Date fechaUltimoCambioPrecio) {
        this.fechaUltimoCambioPrecio = fechaUltimoCambioPrecio;
    }

    @Override
    public String toString() {
        return "TratamientoOdontologico{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", duracionMinutos=" + duracionMinutos +
                ", costo=" + costo +
                ", especialidad=" + (especialidad != null ? especialidad.getNombre() : "null") +
                ", activo=" + activo +
                ", fechaCreacion=" + fechaCreacion +
                '}';
    }
}