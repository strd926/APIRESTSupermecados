package com.proyectofinal.examenfinal.models;

import com.proyectofinal.examenfinal.enums.EstadoFacturacion;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "factura")
public class Factura {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "cita_id")
    private Cita cita;

    @Column(name = "numero_factura", unique = true)
    private String numeroFactura;

    @NotNull(message = "El subtotal es requerido")
    @DecimalMin(value = "0.00", message = "El subtotal debe ser mayor o igual a 0")
    @Column(name = "subtotal", precision = 10, scale = 2)
    private BigDecimal subtotal;

    @DecimalMin(value = "0.00", message = "El descuento debe ser mayor o igual a 0")
    @Column(name = "descuento", precision = 10, scale = 2)
    private BigDecimal descuento = BigDecimal.ZERO;

    @DecimalMin(value = "0.00", message = "La cobertura de seguros debe ser mayor o igual a 0")
    @Column(name = "cobertura_seguros", precision = 10, scale = 2)
    private BigDecimal coberturaSeguros = BigDecimal.ZERO;

    @NotNull(message = "El total es requerido")
    @DecimalMin(value = "0.00", message = "El total debe ser mayor o igual a 0")
    @Column(name = "total", precision = 10, scale = 2)
    private BigDecimal total;

    @DecimalMin(value = "0.00", message = "El monto pagado debe ser mayor o igual a 0")
    @Column(name = "monto_pagado", precision = 10, scale = 2)
    private BigDecimal montoPagado = BigDecimal.ZERO;

    @DecimalMin(value = "0.00", message = "El saldo pendiente debe ser mayor o igual a 0")
    @Column(name = "saldo_pendiente", precision = 10, scale = 2)
    private BigDecimal saldoPendiente;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado")
    private EstadoFacturacion estado = EstadoFacturacion.PENDIENTE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cupon_id")
    private CuponDescuento cupon;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tipo_seguro_id")
    private TipoSeguroMedico tipoSeguro;

    @Column(name = "porcentaje_cobertura_seguro")
    private BigDecimal porcentajeCoberturaSeguro = BigDecimal.ZERO;

    @Lob
    @Column(name = "observaciones")
    private String observaciones;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_creacion")
    private Date fechaCreacion;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_vencimiento")
    private Date fechaVencimiento;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_actualizacion")
    private Date fechaActualizacion;

    // Relación con pagos
    @OneToMany(mappedBy = "factura", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("fechaPago DESC")
    private List<PagoFactura> pagos = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        fechaCreacion = new Date();
        fechaActualizacion = new Date();
        
        // Generar número de factura si no existe
        if (numeroFactura == null || numeroFactura.trim().isEmpty()) {
            generarNumeroFactura();
        }
        
        // Calcular totales
        calcularTotales();
    }

    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = new Date();
        calcularTotales();
    }

    // Constructors
    public Factura() {}

    public Factura(Cita cita) {
        this.cita = cita;
        if (cita != null && cita.getTratamiento() != null) {
            this.subtotal = cita.getTratamiento().getCosto();
        }
    }

    // Métodos de utilidad
    public void calcularTotales() {
        if (subtotal == null) {
            subtotal = BigDecimal.ZERO;
        }
        
        BigDecimal totalDescuentos = BigDecimal.ZERO;
        
        // Aplicar descuento por cupón
        if (descuento != null) {
            totalDescuentos = totalDescuentos.add(descuento);
        }
        
        // Aplicar cobertura de seguros
        if (coberturaSeguros != null) {
            totalDescuentos = totalDescuentos.add(coberturaSeguros);
        }
        
        // Calcular total
        this.total = subtotal.subtract(totalDescuentos);
        if (this.total.compareTo(BigDecimal.ZERO) < 0) {
            this.total = BigDecimal.ZERO;
        }
        
        // Calcular saldo pendiente
        if (montoPagado == null) {
            montoPagado = BigDecimal.ZERO;
        }
        this.saldoPendiente = this.total.subtract(montoPagado);
        
        // Actualizar estado según saldo
        actualizarEstadoSegunSaldo();
    }

    private void actualizarEstadoSegunSaldo() {
        if (saldoPendiente == null || total == null) {
            return;
        }
        
        if (saldoPendiente.compareTo(BigDecimal.ZERO) <= 0) {
            this.estado = EstadoFacturacion.PAGADO;
        } else if (montoPagado.compareTo(BigDecimal.ZERO) > 0) {
            this.estado = EstadoFacturacion.PARCIALMENTE_PAGADO;
        } else {
            this.estado = EstadoFacturacion.PENDIENTE;
        }
    }

    public void aplicarCupon(CuponDescuento cupon) {
        this.cupon = cupon;
        if (cupon != null && cupon.estaActivo()) {
            if (cupon.esPorcentaje()) {
                this.descuento = subtotal.multiply(cupon.getValor()).divide(new BigDecimal("100"));
            } else {
                this.descuento = cupon.getValor();
            }
        } else {
            this.descuento = BigDecimal.ZERO;
        }
        calcularTotales();
    }

    public void aplicarSeguro(TipoSeguroMedico seguro, BigDecimal porcentajeCobertura) {
        this.tipoSeguro = seguro;
        this.porcentajeCoberturaSeguro = porcentajeCobertura;
        
        if (seguro != null && porcentajeCobertura != null) {
            this.coberturaSeguros = subtotal.multiply(porcentajeCobertura).divide(new BigDecimal("100"));
        } else {
            this.coberturaSeguros = BigDecimal.ZERO;
        }
        calcularTotales();
    }

    public void registrarPago(BigDecimal montoPago, String metodoPago, String referencia, String observaciones) {
        PagoFactura pago = new PagoFactura();
        pago.setFactura(this);
        pago.setMonto(montoPago);
        pago.setMetodoPago(metodoPago);
        pago.setReferencia(referencia);
        pago.setObservaciones(observaciones);
        pago.setFechaPago(new Date());
        
        if (pagos == null) {
            pagos = new ArrayList<>();
        }
        pagos.add(pago);
        
        // Actualizar monto pagado total
        this.montoPagado = this.montoPagado.add(montoPago);
        calcularTotales();
    }

    private void generarNumeroFactura() {
        // Generar número de factura con formato: FAC-YYYYMMDD-HHMMSS
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyyMMdd-HHmmss");
        this.numeroFactura = "FAC-" + sdf.format(new Date());
    }

    public boolean estaPendiente() {
        return EstadoFacturacion.PENDIENTE.equals(estado);
    }

    public boolean estaParcialmentePagada() {
        return EstadoFacturacion.PARCIALMENTE_PAGADO.equals(estado);
    }

    public boolean estaPagada() {
        return EstadoFacturacion.PAGADO.equals(estado);
    }

    public boolean estaAnulada() {
        return EstadoFacturacion.ANULADO.equals(estado);
    }

    public boolean puedeSerPagada() {
        return estaPendiente() || estaParcialmentePagada();
    }

    public boolean puedeSerAnulada() {
        return estaPendiente();
    }

    public String getSubtotalFormateado() {
        return String.format("Q %.2f", subtotal != null ? subtotal : BigDecimal.ZERO);
    }

    public String getTotalFormateado() {
        return String.format("Q %.2f", total != null ? total : BigDecimal.ZERO);
    }

    public String getSaldoPendienteFormateado() {
        return String.format("Q %.2f", saldoPendiente != null ? saldoPendiente : BigDecimal.ZERO);
    }

    public String getMontoPagadoFormateado() {
        return String.format("Q %.2f", montoPagado != null ? montoPagado : BigDecimal.ZERO);
    }

    public String getPacienteNombre() {
        return cita != null && cita.getPaciente() != null ? cita.getPaciente().getNombreCompleto() : "Sin paciente";
    }

    public String getTratamientoNombre() {
        return cita != null && cita.getTratamiento() != null ? cita.getTratamiento().getNombre() : "Sin tratamiento";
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

    public String getNumeroFactura() {
        return numeroFactura;
    }

    public void setNumeroFactura(String numeroFactura) {
        this.numeroFactura = numeroFactura;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getDescuento() {
        return descuento;
    }

    public void setDescuento(BigDecimal descuento) {
        this.descuento = descuento;
    }

    public BigDecimal getCoberturaSeguros() {
        return coberturaSeguros;
    }

    public void setCoberturaSeguros(BigDecimal coberturaSeguros) {
        this.coberturaSeguros = coberturaSeguros;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public BigDecimal getMontoPagado() {
        return montoPagado;
    }

    public void setMontoPagado(BigDecimal montoPagado) {
        this.montoPagado = montoPagado;
    }

    public BigDecimal getSaldoPendiente() {
        return saldoPendiente;
    }

    public void setSaldoPendiente(BigDecimal saldoPendiente) {
        this.saldoPendiente = saldoPendiente;
    }

    public EstadoFacturacion getEstado() {
        return estado;
    }

    public void setEstado(EstadoFacturacion estado) {
        this.estado = estado;
    }

    public CuponDescuento getCupon() {
        return cupon;
    }

    public void setCupon(CuponDescuento cupon) {
        this.cupon = cupon;
    }

    public TipoSeguroMedico getTipoSeguro() {
        return tipoSeguro;
    }

    public void setTipoSeguro(TipoSeguroMedico tipoSeguro) {
        this.tipoSeguro = tipoSeguro;
    }

    public BigDecimal getPorcentajeCoberturaSeguro() {
        return porcentajeCoberturaSeguro;
    }

    public void setPorcentajeCoberturaSeguro(BigDecimal porcentajeCoberturaSeguro) {
        this.porcentajeCoberturaSeguro = porcentajeCoberturaSeguro;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public Date getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(Date fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public Date getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(Date fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public Date getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(Date fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    public List<PagoFactura> getPagos() {
        return pagos;
    }

    public void setPagos(List<PagoFactura> pagos) {
        this.pagos = pagos;
    }

    @Override
    public String toString() {
        return "Factura{" +
                "id=" + id +
                ", numeroFactura='" + numeroFactura + '\'' +
                ", subtotal=" + subtotal +
                ", total=" + total +
                ", estado=" + estado +
                ", fechaCreacion=" + fechaCreacion +
                '}';
    }
}