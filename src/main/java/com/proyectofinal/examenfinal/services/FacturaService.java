package com.proyectofinal.examenfinal.services;

import com.proyectofinal.examenfinal.models.*;
import com.proyectofinal.examenfinal.enums.EstadoCita;
import com.proyectofinal.examenfinal.enums.EstadoFacturacion;
import com.proyectofinal.examenfinal.repositories.FacturaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class FacturaService {

    @Inject
    private FacturaRepository facturaRepository;

    @Inject
    private NotificacionService notificacionService;

    @Transactional
    public Factura generarFacturaDesdesCita(Cita cita) {
        if (cita == null || cita.getTratamiento() == null) {
            throw new IllegalArgumentException("La cita debe tener un tratamiento asignado");
        }
        
        if (cita.getEstado() != EstadoCita.ATENDIDA && cita.getEstado() != EstadoCita.COMPLETADA) {
            throw new IllegalStateException("Solo se pueden facturar citas atendidas o completadas");
        }
        
        // Verificar si ya existe factura para esta cita
        if (facturaRepository.findByCita(cita).isPresent()) {
            throw new IllegalStateException("Ya existe una factura para esta cita");
        }
        
        Factura factura = new Factura(cita);
        factura.setEstado(EstadoFacturacion.PENDIENTE);
        
        return facturaRepository.save(factura);
    }
    
    @Transactional
    public Factura aplicarDescuento(Long facturaId, BigDecimal porcentajeDescuento, String motivoDescuento) {
        try {
            Factura factura = facturaRepository.find(facturaId);
            if (factura == null) {
                throw new IllegalArgumentException("Factura no encontrada");
            }
            
            if (factura.getEstado() == EstadoFacturacion.PAGADO || factura.getEstado() == EstadoFacturacion.ANULADO) {
                throw new IllegalStateException("No se puede aplicar descuento a una factura pagada o anulada");
            }
            
            if (porcentajeDescuento.compareTo(BigDecimal.ZERO) < 0 || porcentajeDescuento.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("El porcentaje de descuento debe estar entre 0 y 100");
            }
            
            // Método simple: solo cambiar el descuento
            BigDecimal subtotal = factura.getSubtotal() != null ? factura.getSubtotal() : BigDecimal.ZERO;
            BigDecimal descuento = subtotal
                .multiply(porcentajeDescuento)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
                
            factura.setDescuento(descuento);
            
            // Observación simple
            factura.setObservaciones("Descuento " + porcentajeDescuento + "% aplicado");
            
            return facturaRepository.save(factura);
            
        } catch (Exception e) {
            System.err.println("Error en aplicarDescuento: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al aplicar descuento: " + e.getMessage(), e);
        }
    }
    
    @Transactional
    public Factura aplicarSeguro(Long facturaId, BigDecimal porcentajeCobertura, String numeroPoliza) {
        Factura factura = facturaRepository.find(facturaId);
        if (factura == null) {
            throw new IllegalArgumentException("Factura no encontrada");
        }
        
        if (factura.getEstado() == EstadoFacturacion.PAGADO || factura.getEstado() == EstadoFacturacion.ANULADO) {
            throw new IllegalStateException("No se puede aplicar seguro a una factura pagada o anulada");
        }
        
        if (porcentajeCobertura.compareTo(BigDecimal.ZERO) < 0 || porcentajeCobertura.compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException("El porcentaje de cobertura debe estar entre 0 y 100");
        }
        
        factura.setPorcentajeCoberturaSeguro(porcentajeCobertura);
        
        BigDecimal montoSeguro = factura.getSubtotal()
            .multiply(porcentajeCobertura)
            .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            
        factura.setCoberturaSeguros(montoSeguro);
        
        // Agregar información del seguro a observaciones
        String observacionSeguro = "Seguro aplicado: " + porcentajeCobertura + "% - Póliza: " + numeroPoliza;
        factura.setObservaciones(observacionSeguro);
        
        return facturaRepository.save(factura);
    }
    
    @Transactional
    public PagoFactura registrarPago(Long facturaId, BigDecimal montoPago, MetodoPago metodoPago, String referencia) {
        Factura factura = facturaRepository.find(facturaId);
        if (factura == null) {
            throw new IllegalArgumentException("Factura no encontrada");
        }
        
        if (factura.getEstado() == EstadoFacturacion.PAGADO || factura.getEstado() == EstadoFacturacion.ANULADO) {
            throw new IllegalStateException("No se puede registrar pago en una factura pagada o anulada");
        }
        
        if (montoPago.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto del pago debe ser mayor a cero");
        }
        
        BigDecimal saldoPendiente = factura.getSaldoPendiente();
        if (montoPago.compareTo(saldoPendiente) > 0) {
            throw new IllegalArgumentException("El monto del pago no puede ser mayor al saldo pendiente");
        }
        
        PagoFactura pago = new PagoFactura();
        pago.setFactura(factura);
        pago.setMonto(montoPago);
        pago.setMetodoPago(metodoPago.toString());
        pago.setReferencia(referencia);
        pago.setFechaPago(new Date());
        
        // El pago se guarda automáticamente a través de la relación en cascada con Factura
        factura.getPagos().add(pago);
        
        // Actualizar monto pagado en la factura
        BigDecimal nuevoMontoPagado = factura.getMontoPagado().add(montoPago);
        factura.setMontoPagado(nuevoMontoPagado);
        
        facturaRepository.save(factura);
        
        // Crear notificación de pago recibido
        try {
            notificacionService.crearNotificacionPagoRecibido(factura, pago);
        } catch (Exception e) {
            System.err.println("Error al crear notificación de pago recibido: " + e.getMessage());
        }
        
        return pago;
    }
    
    @Transactional
    public Factura anularFactura(Long facturaId, String motivoAnulacion) {
        Factura factura = facturaRepository.find(facturaId);
        if (factura == null) {
            throw new IllegalArgumentException("Factura no encontrada");
        }
        
        if (factura.getEstado() == EstadoFacturacion.ANULADO) {
            throw new IllegalStateException("La factura ya está anulada");
        }
        
        if (factura.getMontoPagado().compareTo(BigDecimal.ZERO) > 0) {
            throw new IllegalStateException("No se puede anular una factura con pagos registrados");
        }
        
        factura.setEstado(EstadoFacturacion.ANULADO);
        factura.setObservaciones("ANULADA: " + motivoAnulacion);
        
        return facturaRepository.save(factura);
    }
    
    // El método calcularTotales ya está implementado en el modelo Factura
    
    public List<Factura> buscarFacturasPorPaciente(Long pacienteId) {
        // Necesitamos implementar este método usando el repositorio existente
        return facturaRepository.findAll().stream()
            .filter(f -> f.getCita().getPaciente().getId().equals(pacienteId))
            .toList();
    }
    
    public List<Factura> buscarFacturasPorOdontologo(Long odontologoId) {
        // Necesitamos implementar este método usando el repositorio existente
        return facturaRepository.findAll().stream()
            .filter(f -> f.getCita().getOdontologo().getId().equals(odontologoId))
            .toList();
    }
    
    public List<Factura> buscarFacturasPorEstado(EstadoFacturacion estado) {
        return facturaRepository.findByEstado(estado);
    }
    
    public List<Factura> buscarFacturasPendientes() {
        return facturaRepository.findByEstado(EstadoFacturacion.PENDIENTE);
    }
    
    public BigDecimal calcularIngresosPorPeriodo(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        // Convertir LocalDateTime a Date para usar el método existente
        Date fechaInicioDate = Date.from(fechaInicio.atZone(java.time.ZoneId.systemDefault()).toInstant());
        Date fechaFinDate = Date.from(fechaFin.atZone(java.time.ZoneId.systemDefault()).toInstant());
        return facturaRepository.calcularIngresosPorPeriodo(fechaInicioDate, fechaFinDate);
    }
    
    public List<PagoFactura> obtenerPagosDeFactura(Long facturaId) {
        Factura factura = facturaRepository.find(facturaId);
        if (factura != null) {
            return factura.getPagos();
        }
        return new ArrayList<>();
    }
    
    public Factura buscarPorId(Long id) {
        return facturaRepository.find(id);
    }
    
    public List<Factura> listarTodas() {
        return facturaRepository.findAllOrderedByDate();
    }
}