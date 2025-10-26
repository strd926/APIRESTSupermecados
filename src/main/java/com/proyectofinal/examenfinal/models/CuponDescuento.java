package com.proyectofinal.examenfinal.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;

import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "cupon_descuento")
public class CuponDescuento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El código es requerido")
    @Column(unique = true)
    private String codigo;

    @NotBlank(message = "La descripción es requerida")
    private String descripcion;

    @DecimalMin(value = "0.0", message = "El porcentaje de descuento debe ser mayor o igual a 0")
    @DecimalMax(value = "100.0", message = "El porcentaje de descuento debe ser menor o igual a 100")
    @Column(name = "porcentaje_descuento", precision = 5, scale = 2)
    private BigDecimal porcentajeDescuento;

    @DecimalMin(value = "0.0", message = "El monto fijo debe ser mayor o igual a 0")
    @Column(name = "monto_fijo", precision = 10, scale = 2)
    private BigDecimal montoFijo;

    @Temporal(TemporalType.DATE)
    @Column(name = "fecha_inicio")
    private Date fechaInicio;

    @Temporal(TemporalType.DATE)
    @Column(name = "fecha_fin")
    private Date fechaFin;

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
    public CuponDescuento() {}

    public CuponDescuento(String codigo, String descripcion) {
        this.codigo = codigo;
        this.descripcion = descripcion;
    }

    // Métodos de utilidad
    public boolean esValido() {
        Date hoy = new Date();
        return activo && 
               (fechaInicio == null || !hoy.before(fechaInicio)) &&
               (fechaFin == null || !hoy.after(fechaFin));
    }

    public boolean estaActivo() {
        return activo != null && activo;
    }

    public boolean esPorcentaje() {
        return porcentajeDescuento != null && porcentajeDescuento.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean esMontoFijo() {
        return montoFijo != null && montoFijo.compareTo(BigDecimal.ZERO) > 0;
    }

    public BigDecimal getValor() {
        if (esPorcentaje()) {
            return porcentajeDescuento;
        } else if (esMontoFijo()) {
            return montoFijo;
        }
        return BigDecimal.ZERO;
    }

    public BigDecimal calcularDescuento(BigDecimal montoBase) {
        if (!esValido()) {
            return BigDecimal.ZERO;
        }

        if (porcentajeDescuento != null && porcentajeDescuento.compareTo(BigDecimal.ZERO) > 0) {
            return montoBase.multiply(porcentajeDescuento).divide(new BigDecimal("100"));
        }

        if (montoFijo != null && montoFijo.compareTo(BigDecimal.ZERO) > 0) {
            return montoFijo.min(montoBase); // No puede ser mayor al monto base
        }

        return BigDecimal.ZERO;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPorcentajeDescuento() {
        return porcentajeDescuento;
    }

    public void setPorcentajeDescuento(BigDecimal porcentajeDescuento) {
        this.porcentajeDescuento = porcentajeDescuento;
    }

    public BigDecimal getMontoFijo() {
        return montoFijo;
    }

    public void setMontoFijo(BigDecimal montoFijo) {
        this.montoFijo = montoFijo;
    }

    public Date getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(Date fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Date getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(Date fechaFin) {
        this.fechaFin = fechaFin;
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
        return "CuponDescuento{" +
                "id=" + id +
                ", codigo='" + codigo + '\'' +
                ", descripcion='" + descripcion + '\'' +
                ", porcentajeDescuento=" + porcentajeDescuento +
                ", montoFijo=" + montoFijo +
                ", fechaInicio=" + fechaInicio +
                ", fechaFin=" + fechaFin +
                ", activo=" + activo +
                ", fechaCreacion=" + fechaCreacion +
                '}';
    }
}