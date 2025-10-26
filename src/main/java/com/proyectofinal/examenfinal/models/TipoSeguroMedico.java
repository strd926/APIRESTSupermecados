package com.proyectofinal.examenfinal.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "tipo_seguro_medico")
public class TipoSeguroMedico {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es requerido")
    @Column(unique = true)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @DecimalMin(value = "0.0", message = "El porcentaje de cobertura debe ser mayor o igual a 0")
    @DecimalMax(value = "100.0", message = "El porcentaje de cobertura debe ser menor o igual a 100")
    @Column(name = "porcentaje_cobertura", precision = 5, scale = 2)
    private BigDecimal porcentajeCobertura = BigDecimal.ZERO;

    @Column(name = "activo")
    private Boolean activo = true;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_creacion")
    private Date fechaCreacion;

    @PrePersist
    protected void onCreate() {
        fechaCreacion = new Date();
    }

    // Constructors
    public TipoSeguroMedico() {}

    public TipoSeguroMedico(String nombre) {
        this.nombre = nombre;
    }

    public TipoSeguroMedico(String nombre, BigDecimal porcentajeCobertura) {
        this.nombre = nombre;
        this.porcentajeCobertura = porcentajeCobertura;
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

    public BigDecimal getPorcentajeCobertura() {
        return porcentajeCobertura;
    }

    public void setPorcentajeCobertura(BigDecimal porcentajeCobertura) {
        this.porcentajeCobertura = porcentajeCobertura;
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

    @Override
    public String toString() {
        return "TipoSeguroMedico{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", porcentajeCobertura=" + porcentajeCobertura +
                ", activo=" + activo +
                ", fechaCreacion=" + fechaCreacion +
                '}';
    }
}