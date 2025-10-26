package com.proyectofinal.examenfinal.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "pago_factura")
public class PagoFactura {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "factura_id")
    private Factura factura;

    @NotNull(message = "El monto es requerido")
    @DecimalMin(value = "0.01", message = "El monto debe ser mayor a 0")
    @Column(name = "monto", precision = 10, scale = 2)
    private BigDecimal monto;

    @NotBlank(message = "El método de pago es requerido")
    @Column(name = "metodo_pago", length = 50)
    private String metodoPago;

    @Column(name = "referencia", length = 100)
    private String referencia;

    @Lob
    @Column(name = "observaciones")
    private String observaciones;

    @NotNull(message = "La fecha de pago es requerida")
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_pago")
    private Date fechaPago;

    @Column(name = "usuario_registro", length = 100)
    private String usuarioRegistro;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_registro")
    private Date fechaRegistro;

    @PrePersist
    protected void onCreate() {
        fechaRegistro = new Date();
        if (fechaPago == null) {
            fechaPago = new Date();
        }
    }

    // Constructors
    public PagoFactura() {}

    public PagoFactura(Factura factura, BigDecimal monto, String metodoPago) {
        this.factura = factura;
        this.monto = monto;
        this.metodoPago = metodoPago;
        this.fechaPago = new Date();
    }

    public PagoFactura(Factura factura, BigDecimal monto, String metodoPago, String referencia, String observaciones) {
        this.factura = factura;
        this.monto = monto;
        this.metodoPago = metodoPago;
        this.referencia = referencia;
        this.observaciones = observaciones;
        this.fechaPago = new Date();
    }

    // Métodos de utilidad
    public String getMontoFormateado() {
        return String.format("Q %.2f", monto != null ? monto : BigDecimal.ZERO);
    }

    public boolean esEfectivo() {
        return "EFECTIVO".equalsIgnoreCase(metodoPago);
    }

    public boolean esTarjeta() {
        return "TARJETA".equalsIgnoreCase(metodoPago) || 
               "TARJETA_CREDITO".equalsIgnoreCase(metodoPago) || 
               "TARJETA_DEBITO".equalsIgnoreCase(metodoPago);
    }

    public boolean esTransferencia() {
        return "TRANSFERENCIA".equalsIgnoreCase(metodoPago) || 
               "TRANSFERENCIA_BANCARIA".equalsIgnoreCase(metodoPago);
    }

    public boolean esCheque() {
        return "CHEQUE".equalsIgnoreCase(metodoPago);
    }

    public String getDescripcionCompleta() {
        StringBuilder sb = new StringBuilder();
        sb.append(getMontoFormateado()).append(" - ").append(metodoPago);
        
        if (referencia != null && !referencia.trim().isEmpty()) {
            sb.append(" (Ref: ").append(referencia).append(")");
        }
        
        return sb.toString();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Factura getFactura() {
        return factura;
    }

    public void setFactura(Factura factura) {
        this.factura = factura;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public String getReferencia() {
        return referencia;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public Date getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(Date fechaPago) {
        this.fechaPago = fechaPago;
    }

    public String getUsuarioRegistro() {
        return usuarioRegistro;
    }

    public void setUsuarioRegistro(String usuarioRegistro) {
        this.usuarioRegistro = usuarioRegistro;
    }

    public Date getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(Date fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    @Override
    public String toString() {
        return "PagoFactura{" +
                "id=" + id +
                ", monto=" + monto +
                ", metodoPago='" + metodoPago + '\'' +
                ", referencia='" + referencia + '\'' +
                ", fechaPago=" + fechaPago +
                '}';
    }
}