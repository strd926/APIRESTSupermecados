package com.proyectofinal.examenfinal.controllers;

import com.proyectofinal.examenfinal.models.*;
import com.proyectofinal.examenfinal.enums.EstadoCita;
import com.proyectofinal.examenfinal.enums.EstadoFacturacion;
import com.proyectofinal.examenfinal.services.FacturaService;
import com.proyectofinal.examenfinal.services.CitaService;
import com.proyectofinal.examenfinal.services.PacienteService;
import com.proyectofinal.examenfinal.services.OdontologoService;
import com.proyectofinal.examenfinal.repositories.FacturaRepository;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;

@Named
@ViewScoped
public class FacturaBean implements Serializable {

    @Inject
    private FacturaService facturaService;
    
    @Inject
    private CitaService citaService;
    
    @Inject
    private PacienteService pacienteService;
    
    @Inject
    private OdontologoService odontologoService;
    
    @Inject
    private FacturaRepository facturaRepository;

    private List<Factura> facturas;
    private List<Factura> facturasFiltradas;
    private Factura facturaSeleccionada;
    private Factura nuevaFactura;
    
    // Para generar factura desde cita
    private Long citaSeleccionadaId;
    private List<Cita> citasCompletadas;
    
    // Para aplicar descuentos
    private BigDecimal porcentajeDescuento;
    private String motivoDescuento;
    
    // Para aplicar seguro
    private BigDecimal porcentajeSeguro;
    private String numeroPoliza;
    
    // Para registrar pagos
    private PagoFactura nuevoPago;
    private MetodoPago metodoPagoSeleccionado;
    private List<PagoFactura> pagosFactura;
    
    // Para anular facturas
    private String motivoAnulacion;
    
    // Filtros
    private String filtroNumero;
    private String filtroEstado;
    private Date filtroFechaInicio;
    private Date filtroFechaFin;
    private BigDecimal filtroMontoMinimo;
    private EstadoFacturacion estadoFiltro;
    private Long pacienteFiltroId;
    private Long odontologoFiltroId;
    private LocalDateTime fechaInicioFiltro;
    private LocalDateTime fechaFinFiltro;
    
    // Control de diálogos
    private boolean mostrandoDialogoGenerar = false;

    @PostConstruct
    public void init() {
        System.out.println("FacturaBean: Iniciando @PostConstruct...");
        cargarFacturas();
        inicializarObjetos();
        cargarCitasCompletadas();
        System.out.println("FacturaBean: @PostConstruct completado");
    }

    private void inicializarObjetos() {
        nuevaFactura = new Factura();
        nuevoPago = new PagoFactura();
        nuevoPago.setMonto(BigDecimal.ZERO); // Inicializar con 0
        pagosFactura = new ArrayList<>();
        porcentajeDescuento = BigDecimal.ZERO;
        porcentajeSeguro = BigDecimal.ZERO;
        motivoDescuento = "";
        motivoAnulacion = "";
        System.out.println("FacturaBean: Objetos inicializados en @PostConstruct");
    }

    public void cargarFacturas() {
        try {
            System.out.println("FacturaBean: Iniciando carga de facturas...");
            facturas = facturaService.listarTodas();
            System.out.println("FacturaBean: Facturas cargadas: " + (facturas != null ? facturas.size() : "null"));
            facturasFiltradas = new ArrayList<>(facturas);
        } catch (Exception e) {
            System.err.println("FacturaBean: Error al cargar facturas: " + e.getMessage());
            e.printStackTrace();
            mostrarMensajeError("Error al cargar facturas: " + e.getMessage());
            facturas = new ArrayList<>();
            facturasFiltradas = new ArrayList<>();
        }
    }
    
    public void cargarCitasCompletadas() {
        try {
            System.out.println("FacturaBean: Cargando citas atendidas...");
            citasCompletadas = citaService.obtenerPorEstado(EstadoCita.ATENDIDA);
            System.out.println("FacturaBean: Citas atendidas encontradas: " + (citasCompletadas != null ? citasCompletadas.size() : "null"));
            
            if (citasCompletadas != null) {
                for (Cita cita : citasCompletadas) {
                    System.out.println("FacturaBean: Cita ID=" + cita.getId() + ", Paciente=" + cita.getPaciente().getNombreCompleto() + ", Tratamiento=" + cita.getTratamiento().getNombre());
                }
            }
            
            // Filtrar solo citas que no tengan factura
            citasCompletadas.removeIf(cita -> {
                try {
                    boolean tieneFactura = facturaService.buscarFacturasPorPaciente(cita.getPaciente().getId())
                        .stream()
                        .anyMatch(f -> f.getCita().getId().equals(cita.getId()));
                    if (tieneFactura) {
                        System.out.println("FacturaBean: Cita ID=" + cita.getId() + " ya tiene factura, se excluye");
                    }
                    return tieneFactura;
                } catch (Exception e) {
                    System.err.println("FacturaBean: Error al verificar factura para cita ID=" + cita.getId() + ": " + e.getMessage());
                    return false;
                }
            });
            
            System.out.println("FacturaBean: Citas disponibles para facturar: " + citasCompletadas.size());
        } catch (Exception e) {
            System.err.println("FacturaBean: Error al cargar citas atendidas: " + e.getMessage());
            e.printStackTrace();
            mostrarMensajeError("Error al cargar citas: " + e.getMessage());
        }
    }

    public void generarFacturaDesdesCita() {
        try {
            System.out.println("FacturaBean: Iniciando generación de factura...");
            System.out.println("FacturaBean: Cita seleccionada ID: " + citaSeleccionadaId);
            
            if (citaSeleccionadaId == null) {
                System.out.println("FacturaBean: Error - No se seleccionó cita");
                mostrarMensajeError("Debe seleccionar una cita");
                return;
            }
            
            Cita cita = citaService.obtenerPorId(citaSeleccionadaId);
            if (cita == null) {
                System.out.println("FacturaBean: Error - Cita no encontrada con ID: " + citaSeleccionadaId);
                mostrarMensajeError("Cita no encontrada");
                return;
            }
            
            System.out.println("FacturaBean: Cita encontrada - Paciente: " + cita.getPaciente().getNombreCompleto() + ", Estado: " + cita.getEstado());
            
            Factura factura = facturaService.generarFacturaDesdesCita(cita);
            System.out.println("FacturaBean: Factura generada exitosamente - Número: " + factura.getNumeroFactura());
            
            mostrarMensajeExito("Factura generada exitosamente. Número: " + factura.getNumeroFactura());
            
            cargarFacturas();
            cargarCitasCompletadas();
            citaSeleccionadaId = null;
            mostrandoDialogoGenerar = false;
            
        } catch (Exception e) {
            System.err.println("FacturaBean: Error al generar factura: " + e.getMessage());
            e.printStackTrace();
            mostrarMensajeError("Error al generar factura: " + e.getMessage());
        }
    }

    public void aplicarDescuento() {
        try {
            if (facturaSeleccionada == null) {
                mostrarMensajeError("Debe seleccionar una factura");
                return;
            }
            
            if (porcentajeDescuento == null || porcentajeDescuento.compareTo(BigDecimal.ZERO) < 0) {
                mostrarMensajeError("El porcentaje de descuento debe ser mayor o igual a cero");
                return;
            }
            
            facturaService.aplicarDescuento(facturaSeleccionada.getId(), porcentajeDescuento, motivoDescuento);
            mostrarMensajeExito("Descuento aplicado exitosamente");
            
            cargarFacturas();
            porcentajeDescuento = BigDecimal.ZERO;
            motivoDescuento = null;
            
        } catch (Exception e) {
            mostrarMensajeError("Error al aplicar descuento: " + e.getMessage());
        }
    }

    public void aplicarSeguro() {
        try {
            if (facturaSeleccionada == null) {
                mostrarMensajeError("Debe seleccionar una factura");
                return;
            }
            
            if (porcentajeSeguro == null || porcentajeSeguro.compareTo(BigDecimal.ZERO) < 0) {
                mostrarMensajeError("El porcentaje de seguro debe ser mayor o igual a cero");
                return;
            }
            
            facturaService.aplicarSeguro(facturaSeleccionada.getId(), porcentajeSeguro, numeroPoliza);
            mostrarMensajeExito("Cobertura de seguro aplicada exitosamente");
            
            cargarFacturas();
            porcentajeSeguro = BigDecimal.ZERO;
            numeroPoliza = null;
            
        } catch (Exception e) {
            mostrarMensajeError("Error al aplicar seguro: " + e.getMessage());
        }
    }

    public void registrarPago() {
        try {
            System.out.println("FacturaBean: Iniciando registrarPago");
            System.out.println("FacturaBean: facturaSeleccionada: " + (facturaSeleccionada != null ? facturaSeleccionada.getNumeroFactura() : "null"));
            System.out.println("FacturaBean: nuevoPago.monto: " + (nuevoPago != null ? nuevoPago.getMonto() : "nuevoPago es null"));
            System.out.println("FacturaBean: metodoPagoSeleccionado: " + metodoPagoSeleccionado);
            
            if (facturaSeleccionada == null) {
                mostrarMensajeError("Debe seleccionar una factura");
                return;
            }
            
            if (nuevoPago == null || nuevoPago.getMonto() == null || nuevoPago.getMonto().compareTo(BigDecimal.ZERO) <= 0) {
                mostrarMensajeError("El monto del pago debe ser mayor a cero");
                return;
            }
            
            if (metodoPagoSeleccionado == null || metodoPagoSeleccionado.toString().trim().isEmpty()) {
                mostrarMensajeError("Debe seleccionar un método de pago");
                return;
            }
            
            // Verificar que el monto no exceda el saldo pendiente
            BigDecimal saldoPendiente = calcularSaldoPendiente(facturaSeleccionada);
            if (nuevoPago.getMonto().compareTo(saldoPendiente) > 0) {
                mostrarMensajeError("El monto del pago no puede ser mayor al saldo pendiente (Q" + saldoPendiente + ")");
                return;
            }
            
            facturaService.registrarPago(
                facturaSeleccionada.getId(), 
                nuevoPago.getMonto(), 
                metodoPagoSeleccionado, 
                nuevoPago.getReferencia()
            );
            
            mostrarMensajeExito("Pago registrado exitosamente");
            
            cargarFacturas();
            cargarPagosFactura();
            
            // Limpiar campos
            nuevoPago = new PagoFactura();
            nuevoPago.setMonto(BigDecimal.ZERO);
            metodoPagoSeleccionado = null;
            
        } catch (Exception e) {
            System.err.println("FacturaBean: Error en registrarPago: " + e.getMessage());
            e.printStackTrace();
            mostrarMensajeError("Error al registrar pago: " + e.getMessage());
        }
    }

    public void anularFactura() {
        try {
            if (facturaSeleccionada == null) {
                mostrarMensajeError("Debe seleccionar una factura");
                return;
            }
            
            if (motivoAnulacion == null || motivoAnulacion.trim().isEmpty()) {
                mostrarMensajeError("Debe especificar el motivo de anulación");
                return;
            }
            
            facturaService.anularFactura(facturaSeleccionada.getId(), motivoAnulacion);
            mostrarMensajeExito("Factura anulada exitosamente");
            
            cargarFacturas();
            motivoAnulacion = null;
            
        } catch (Exception e) {
            mostrarMensajeError("Error al anular factura: " + e.getMessage());
        }
    }

    public void seleccionarFactura(Factura factura) {
        System.out.println("FacturaBean: Seleccionando factura: " + (factura != null ? factura.getNumeroFactura() : "null"));
        
        this.facturaSeleccionada = factura;
        cargarPagosFactura();
        
        // Reinicializar objetos para los diálogos
        this.nuevoPago = new PagoFactura();
        this.nuevoPago.setMonto(BigDecimal.ZERO); // Inicializar con 0
        this.metodoPagoSeleccionado = null;
        this.porcentajeDescuento = BigDecimal.ZERO;
        this.motivoDescuento = "";
        this.motivoAnulacion = "";
        
        System.out.println("FacturaBean: Objetos inicializados - nuevoPago.monto: " + this.nuevoPago.getMonto());
    }
    
    public void cargarPagosFactura() {
        if (facturaSeleccionada != null) {
            try {
                pagosFactura = facturaService.obtenerPagosDeFactura(facturaSeleccionada.getId());
            } catch (Exception e) {
                mostrarMensajeError("Error al cargar pagos: " + e.getMessage());
                pagosFactura = new ArrayList<>();
            }
        }
    }

    public void aplicarFiltros() {
        try {
            facturasFiltradas = new ArrayList<>(facturas);
            
            // Filtro por número de factura o paciente
            if (filtroNumero != null && !filtroNumero.trim().isEmpty()) {
                String filtroLower = filtroNumero.toLowerCase().trim();
                facturasFiltradas.removeIf(f -> 
                    !f.getNumeroFactura().toLowerCase().contains(filtroLower) &&
                    !f.getCita().getPaciente().getNombreCompleto().toLowerCase().contains(filtroLower)
                );
            }
            
            // Filtro por estado
            if (filtroEstado != null && !filtroEstado.trim().isEmpty()) {
                facturasFiltradas.removeIf(f -> !f.getEstado().name().equals(filtroEstado));
            }
            
            // Filtro por fecha de inicio
            if (filtroFechaInicio != null) {
                facturasFiltradas.removeIf(f -> f.getFechaCreacion().before(filtroFechaInicio));
            }
            
            // Filtro por fecha de fin
            if (filtroFechaFin != null) {
                facturasFiltradas.removeIf(f -> f.getFechaCreacion().after(filtroFechaFin));
            }
            
            // Filtro por monto mínimo
            if (filtroMontoMinimo != null && filtroMontoMinimo.compareTo(BigDecimal.ZERO) > 0) {
                facturasFiltradas.removeIf(f -> f.getTotal().compareTo(filtroMontoMinimo) < 0);
            }
            
            // Filtros antiguos (mantener compatibilidad)
            if (estadoFiltro != null) {
                facturasFiltradas.removeIf(f -> !f.getEstado().equals(estadoFiltro));
            }
            
            if (pacienteFiltroId != null) {
                facturasFiltradas.removeIf(f -> !f.getCita().getPaciente().getId().equals(pacienteFiltroId));
            }
            
            if (odontologoFiltroId != null) {
                facturasFiltradas.removeIf(f -> !f.getCita().getOdontologo().getId().equals(odontologoFiltroId));
            }
            
            if (fechaInicioFiltro != null) {
                Date fechaInicioDate = Date.from(fechaInicioFiltro.atZone(java.time.ZoneId.systemDefault()).toInstant());
                facturasFiltradas.removeIf(f -> f.getFechaCreacion().before(fechaInicioDate));
            }
            
            if (fechaFinFiltro != null) {
                Date fechaFinDate = Date.from(fechaFinFiltro.atZone(java.time.ZoneId.systemDefault()).toInstant());
                facturasFiltradas.removeIf(f -> f.getFechaCreacion().after(fechaFinDate));
            }
            
        } catch (Exception e) {
            mostrarMensajeError("Error al aplicar filtros: " + e.getMessage());
        }
    }

    public void limpiarFiltros() {
        filtroNumero = null;
        filtroEstado = null;
        filtroFechaInicio = null;
        filtroFechaFin = null;
        filtroMontoMinimo = null;
        estadoFiltro = null;
        pacienteFiltroId = null;
        odontologoFiltroId = null;
        fechaInicioFiltro = null;
        fechaFinFiltro = null;
        facturasFiltradas = new ArrayList<>(facturas);
    }

    public BigDecimal calcularSaldoPendiente(Factura factura) {
        if (factura == null) return BigDecimal.ZERO;
        return factura.getSaldoPendiente();
    }

    public boolean puedeAplicarDescuento(Factura factura) {
        if (factura == null) {
            System.out.println("FacturaBean: puedeAplicarDescuento - factura es null");
            return false;
        }
        
        boolean puede = factura.getEstado() != EstadoFacturacion.PAGADO && 
                       factura.getEstado() != EstadoFacturacion.ANULADO;
        
        System.out.println("FacturaBean: puedeAplicarDescuento - Factura: " + factura.getNumeroFactura() + 
                          ", Estado: " + factura.getEstado() + 
                          ", Puede: " + puede);
        return puede;
    }
    
    public boolean puedeAplicarSeguro(Factura factura) {
        return factura != null && 
               factura.getEstado() != EstadoFacturacion.PAGADO && 
               factura.getEstado() != EstadoFacturacion.ANULADO;
    }

    public boolean puedeRegistrarPago(Factura factura) {
        if (factura == null) {
            System.out.println("FacturaBean: puedeRegistrarPago - factura es null");
            return false;
        }
        
        boolean puede = factura.getEstado() != EstadoFacturacion.PAGADO && 
                       factura.getEstado() != EstadoFacturacion.ANULADO &&
                       calcularSaldoPendiente(factura).compareTo(BigDecimal.ZERO) > 0;
        
        System.out.println("FacturaBean: puedeRegistrarPago - Factura: " + factura.getNumeroFactura() + 
                          ", Estado: " + factura.getEstado() + 
                          ", Saldo: " + calcularSaldoPendiente(factura) + 
                          ", Puede: " + puede);
        return puede;
    }

    public boolean puedeAnular(Factura factura) {
        return factura != null && 
               factura.getEstado() != EstadoFacturacion.ANULADO &&
               factura.getMontoPagado().compareTo(BigDecimal.ZERO) == 0;
    }
    
    /**
     * Imprime una factura (genera PDF)
     */
    public void imprimirFactura(Factura factura) {
        try {
            System.out.println("FacturaBean: Iniciando impresión de factura: " + factura.getNumeroFactura());
            
            // Generar contenido HTML de la factura
            String htmlContent = generarHtmlFactura(factura);
            
            // Por ahora, abrir en nueva ventana para imprimir
            // En el futuro se puede implementar generación de PDF real
            FacesContext context = FacesContext.getCurrentInstance();
            context.getExternalContext().getSessionMap().put("facturaHtml", htmlContent);
            
            mostrarMensajeExito("✅ Factura preparada para impresión - " + factura.getNumeroFactura());
            
            // JavaScript para abrir ventana de impresión
            context.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, 
                "Impresión", "Abriendo ventana de impresión..."));
            
            // Ejecutar JavaScript para abrir ventana
            org.primefaces.PrimeFaces.current().executeScript(
                "window.open('imprimir-factura.xhtml', '_blank', 'width=800,height=600,scrollbars=yes,resizable=yes');");
            
        } catch (Exception e) {
            System.err.println("FacturaBean: Error al imprimir factura: " + e.getMessage());
            e.printStackTrace();
            mostrarMensajeError("Error al imprimir factura: " + e.getMessage());
        }
    }
    
    /**
     * Genera el HTML de la factura para impresión
     */
    private String generarHtmlFactura(Factura factura) {
        StringBuilder html = new StringBuilder();
        
        html.append("<!DOCTYPE html>");
        html.append("<html><head>");
        html.append("<title>Factura ").append(factura.getNumeroFactura()).append("</title>");
        html.append("<style>");
        html.append("body { font-family: Arial, sans-serif; margin: 20px; }");
        html.append(".header { text-align: center; border-bottom: 2px solid #333; padding-bottom: 20px; margin-bottom: 20px; }");
        html.append(".info-section { margin-bottom: 20px; }");
        html.append(".info-row { display: flex; justify-content: space-between; margin-bottom: 10px; }");
        html.append(".totals { border-top: 2px solid #333; padding-top: 20px; margin-top: 20px; }");
        html.append(".total-row { display: flex; justify-content: space-between; margin-bottom: 5px; }");
        html.append(".final-total { font-weight: bold; font-size: 18px; border-top: 1px solid #333; padding-top: 10px; }");
        html.append("</style>");
        html.append("</head><body>");
        
        // Header
        html.append("<div class='header'>");
        html.append("<h1>CLÍNICA ODONTOLÓGICA</h1>");
        html.append("<h2>FACTURA</h2>");
        html.append("<p>No. ").append(factura.getNumeroFactura()).append("</p>");
        html.append("</div>");
        
        // Información del paciente y cita
        html.append("<div class='info-section'>");
        html.append("<div class='info-row'>");
        html.append("<div><strong>Paciente:</strong> ").append(factura.getCita().getPaciente().getNombreCompleto()).append("</div>");
        html.append("<div><strong>Fecha:</strong> ").append(new java.text.SimpleDateFormat("dd/MM/yyyy").format(factura.getFechaCreacion())).append("</div>");
        html.append("</div>");
        
        html.append("<div class='info-row'>");
        html.append("<div><strong>DPI:</strong> ").append(factura.getCita().getPaciente().getDpi()).append("</div>");
        html.append("<div><strong>Teléfono:</strong> ").append(factura.getCita().getPaciente().getTelefono()).append("</div>");
        html.append("</div>");
        
        html.append("<div class='info-row'>");
        html.append("<div><strong>Odontólogo:</strong> ").append(factura.getCita().getOdontologo().getNombreCompleto()).append("</div>");
        html.append("<div><strong>Estado:</strong> ").append(factura.getEstado()).append("</div>");
        html.append("</div>");
        html.append("</div>");
        
        // Detalle del tratamiento
        html.append("<div class='info-section'>");
        html.append("<h3>Detalle del Tratamiento</h3>");
        html.append("<div class='info-row'>");
        html.append("<div><strong>Tratamiento:</strong> ").append(factura.getCita().getTratamiento().getNombre()).append("</div>");
        html.append("<div><strong>Costo:</strong> Q").append(String.format("%.2f", factura.getSubtotal())).append("</div>");
        html.append("</div>");
        
        if (factura.getCita().getTratamiento().getDescripcion() != null) {
            html.append("<p><strong>Descripción:</strong> ").append(factura.getCita().getTratamiento().getDescripcion()).append("</p>");
        }
        html.append("</div>");
        
        // Totales
        html.append("<div class='totals'>");
        html.append("<div class='total-row'>");
        html.append("<span>Subtotal:</span>");
        html.append("<span>Q").append(String.format("%.2f", factura.getSubtotal())).append("</span>");
        html.append("</div>");
        
        if (factura.getDescuento().compareTo(java.math.BigDecimal.ZERO) > 0) {
            html.append("<div class='total-row'>");
            html.append("<span>Descuento:</span>");
            html.append("<span>-Q").append(String.format("%.2f", factura.getDescuento())).append("</span>");
            html.append("</div>");
        }
        
        if (factura.getCoberturaSeguros().compareTo(java.math.BigDecimal.ZERO) > 0) {
            html.append("<div class='total-row'>");
            html.append("<span>Cobertura Seguro:</span>");
            html.append("<span>-Q").append(String.format("%.2f", factura.getCoberturaSeguros())).append("</span>");
            html.append("</div>");
        }
        
        html.append("<div class='total-row final-total'>");
        html.append("<span>TOTAL:</span>");
        html.append("<span>Q").append(String.format("%.2f", factura.getTotal())).append("</span>");
        html.append("</div>");
        
        html.append("<div class='total-row'>");
        html.append("<span>Monto Pagado:</span>");
        html.append("<span>Q").append(String.format("%.2f", factura.getMontoPagado())).append("</span>");
        html.append("</div>");
        
        html.append("<div class='total-row'>");
        html.append("<span>Saldo Pendiente:</span>");
        html.append("<span>Q").append(String.format("%.2f", factura.getSaldoPendiente())).append("</span>");
        html.append("</div>");
        html.append("</div>");
        
        // Observaciones
        if (factura.getObservaciones() != null && !factura.getObservaciones().trim().isEmpty()) {
            html.append("<div class='info-section'>");
            html.append("<h3>Observaciones</h3>");
            html.append("<p>").append(factura.getObservaciones()).append("</p>");
            html.append("</div>");
        }
        
        html.append("</body></html>");
        
        return html.toString();
    }
    
    /**
     * Método de prueba para registrar pago
     */
    public void testRegistrarPago(Factura factura) {
        try {
            System.out.println("FacturaBean: testRegistrarPago iniciado para factura: " + factura.getNumeroFactura());
            
            // Verificar saldo pendiente
            BigDecimal saldoPendiente = calcularSaldoPendiente(factura);
            BigDecimal montoPago = saldoPendiente.compareTo(new BigDecimal("50.00")) >= 0 ? 
                                  new BigDecimal("50.00") : saldoPendiente;
            
            System.out.println("FacturaBean: Registrando pago de Q" + montoPago + " para factura " + factura.getNumeroFactura());
            
            // Simular pago en efectivo
            facturaService.registrarPago(factura.getId(), montoPago, MetodoPago.EFECTIVO, "TEST-" + System.currentTimeMillis());
            cargarFacturas();
            
            mostrarMensajeExito("✅ Pago Registrado - Q" + montoPago + " en efectivo para factura: " + factura.getNumeroFactura());
        } catch (Exception e) {
            System.err.println("FacturaBean: Error en testRegistrarPago: " + e.getMessage());
            e.printStackTrace();
            mostrarMensajeError("❌ Error al registrar pago: " + e.getMessage());
        }
    }
    
    /**
     * Método de prueba para aplicar descuento
     */
    public void testAplicarDescuento(Factura factura) {
        try {
            System.out.println("FacturaBean: testAplicarDescuento iniciado para factura: " + factura.getNumeroFactura());
            System.out.println("FacturaBean: Total actual: Q" + factura.getTotal());
            
            // Aplicar descuento del 10%
            facturaService.aplicarDescuento(factura.getId(), new BigDecimal("10.00"), "Descuento de prueba automático");
            cargarFacturas();
            
            mostrarMensajeExito("✅ Descuento Aplicado - 10% de descuento aplicado a factura: " + factura.getNumeroFactura());
        } catch (Exception e) {
            System.err.println("FacturaBean: Error en testAplicarDescuento: " + e.getMessage());
            e.printStackTrace();
            mostrarMensajeError("❌ Error al aplicar descuento: " + e.getMessage());
        }
    }
    
    /**
     * Método de prueba para anular factura
     */
    public void testAnularFactura(Factura factura) {
        try {
            facturaService.anularFactura(factura.getId(), "Anulación de prueba - Test automático");
            cargarFacturas();
            mostrarMensajeExito("✅ Test Anulación - Factura anulada: " + factura.getNumeroFactura());
        } catch (Exception e) {
            mostrarMensajeError("❌ Error en test anulación: " + e.getMessage());
        }
    }
    
    /**
     * Muestra el diálogo para generar factura
     */
    public void mostrarDialogoGenerar() {
        mostrandoDialogoGenerar = true;
        cargarCitasCompletadas();
    }
    
    /**
     * Oculta el diálogo para generar factura
     */
    public void ocultarDialogoGenerar() {
        mostrandoDialogoGenerar = false;
        citaSeleccionadaId = null;
    }
    
    /**
     * Getter para mostrandoDialogoGenerar
     */
    public boolean isMostrandoDialogoGenerar() {
        return mostrandoDialogoGenerar;
    }
    
    /**
     * Setter para mostrandoDialogoGenerar
     */
    public void setMostrandoDialogoGenerar(boolean mostrandoDialogoGenerar) {
        this.mostrandoDialogoGenerar = mostrandoDialogoGenerar;
    }
    
    /**
     * Test básico de mensaje
     */
    public void testMensaje() {
        mostrarMensajeExito("✅ Test exitoso - Los botones están funcionando correctamente!");
    }
    
    /**
     * Limpiar todas las facturas para empezar desde cero
     */
    public void limpiarTodasFacturas() {
        try {
            System.out.println("FacturaBean: Iniciando limpieza de todas las facturas...");
            
            // Obtener todas las facturas
            List<Factura> todasFacturas = facturaService.listarTodas();
            int cantidadEliminada = todasFacturas.size();
            
            // Eliminar cada factura (esto eliminará automáticamente los pagos por cascada)
            for (Factura factura : todasFacturas) {
                try {
                    facturaRepository.delete(factura);
                    System.out.println("FacturaBean: Eliminada factura: " + factura.getNumeroFactura());
                } catch (Exception e) {
                    System.err.println("FacturaBean: Error al eliminar factura " + factura.getNumeroFactura() + ": " + e.getMessage());
                }
            }
            
            // Recargar la lista
            cargarFacturas();
            cargarCitasCompletadas();
            
            mostrarMensajeExito("🗑️ Limpieza completada - Se eliminaron " + cantidadEliminada + " facturas. ¡Listo para empezar desde cero!");
            
        } catch (Exception e) {
            System.err.println("FacturaBean: Error en limpiarTodasFacturas: " + e.getMessage());
            e.printStackTrace();
            mostrarMensajeError("❌ Error al limpiar facturas: " + e.getMessage());
        }
    }
    
    /**
     * Test de imprimir simplificado
     */
    public void testImprimir(Factura factura) {
        mostrarMensajeExito("🖨️ Impresión simulada - Factura: " + factura.getNumeroFactura() + 
                          " | Total: Q" + factura.getTotal());
    }
    
    /**
     * Test de descuento simplificado - Solo simulación
     */
    public void testDescuento(Factura factura) {
        try {
            BigDecimal subtotal = factura.getSubtotal() != null ? factura.getSubtotal() : BigDecimal.ZERO;
            BigDecimal descuentoCalculado = subtotal.multiply(new BigDecimal("10.00")).divide(new BigDecimal("100"), 2, java.math.RoundingMode.HALF_UP);
            BigDecimal nuevoTotal = subtotal.subtract(descuentoCalculado);
            
            mostrarMensajeExito("% Descuento simulado - 10% de descuento | " +
                              "Subtotal: Q" + subtotal + 
                              " | Descuento: Q" + descuentoCalculado + 
                              " | Nuevo total: Q" + nuevoTotal);
        } catch (Exception e) {
            mostrarMensajeError("❌ Error en simulación: " + e.getMessage());
        }
    }
    
    /**
     * Test de pago simplificado
     */
    public void testPago(Factura factura) {
        try {
            BigDecimal saldoAntes = calcularSaldoPendiente(factura);
            System.out.println("FacturaBean: testPago - Saldo antes: " + saldoAntes);
            
            // Verificar que hay saldo pendiente
            if (saldoAntes == null || saldoAntes.compareTo(BigDecimal.ZERO) <= 0) {
                mostrarMensajeError("❌ No hay saldo pendiente para pagar");
                return;
            }
            
            BigDecimal montoPago = saldoAntes.compareTo(new BigDecimal("50.00")) >= 0 ? 
                                  new BigDecimal("50.00") : saldoAntes;
            
            System.out.println("FacturaBean: testPago - Monto a pagar: " + montoPago);
            
            facturaService.registrarPago(factura.getId(), montoPago, MetodoPago.EFECTIVO, "TEST-PAGO");
            cargarFacturas();
            mostrarMensajeExito("💵 Pago registrado - Q" + montoPago + " en efectivo | Saldo anterior: Q" + saldoAntes);
        } catch (Exception e) {
            System.err.println("FacturaBean: Error en testPago: " + e.getMessage());
            e.printStackTrace();
            mostrarMensajeError("❌ Error pago: " + e.getMessage());
        }
    }
    
    /**
     * Test de anular simplificado
     */
    public void testAnular(Factura factura) {
        try {
            System.out.println("FacturaBean: testAnular - Factura: " + factura.getNumeroFactura());
            System.out.println("FacturaBean: testAnular - Estado: " + factura.getEstado());
            System.out.println("FacturaBean: testAnular - Monto pagado: " + factura.getMontoPagado());
            
            // Verificar que no tenga pagos
            if (factura.getMontoPagado() != null && factura.getMontoPagado().compareTo(BigDecimal.ZERO) > 0) {
                mostrarMensajeError("❌ No se puede anular - La factura tiene pagos registrados (Q" + factura.getMontoPagado() + ")");
                return;
            }
            
            facturaService.anularFactura(factura.getId(), "Test anulación automática");
            cargarFacturas();
            mostrarMensajeExito("❌ Factura anulada - " + factura.getNumeroFactura() + " ha sido anulada");
        } catch (Exception e) {
            System.err.println("FacturaBean: Error en testAnular: " + e.getMessage());
            e.printStackTrace();
            mostrarMensajeError("❌ Error anular: " + e.getMessage());
        }
    }

    private void mostrarMensajeExito(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", mensaje));
    }

    private void mostrarMensajeError(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", mensaje));
    }

    // Getters y Setters
    public List<Factura> getFacturas() { return facturas; }
    public void setFacturas(List<Factura> facturas) { this.facturas = facturas; }

    public List<Factura> getFacturasFiltradas() { return facturasFiltradas; }
    public void setFacturasFiltradas(List<Factura> facturasFiltradas) { this.facturasFiltradas = facturasFiltradas; }

    public Factura getFacturaSeleccionada() { return facturaSeleccionada; }
    public void setFacturaSeleccionada(Factura facturaSeleccionada) { this.facturaSeleccionada = facturaSeleccionada; }

    public Long getCitaSeleccionadaId() { return citaSeleccionadaId; }
    public void setCitaSeleccionadaId(Long citaSeleccionadaId) { this.citaSeleccionadaId = citaSeleccionadaId; }

    public List<Cita> getCitasCompletadas() { return citasCompletadas; }

    public BigDecimal getPorcentajeDescuento() { return porcentajeDescuento; }
    public void setPorcentajeDescuento(BigDecimal porcentajeDescuento) { this.porcentajeDescuento = porcentajeDescuento; }

    public String getMotivoDescuento() { return motivoDescuento; }
    public void setMotivoDescuento(String motivoDescuento) { this.motivoDescuento = motivoDescuento; }

    public BigDecimal getPorcentajeSeguro() { return porcentajeSeguro; }
    public void setPorcentajeSeguro(BigDecimal porcentajeSeguro) { this.porcentajeSeguro = porcentajeSeguro; }

    public String getNumeroPoliza() { return numeroPoliza; }
    public void setNumeroPoliza(String numeroPoliza) { this.numeroPoliza = numeroPoliza; }

    public PagoFactura getNuevoPago() { return nuevoPago; }
    public void setNuevoPago(PagoFactura nuevoPago) { this.nuevoPago = nuevoPago; }

    public MetodoPago getMetodoPagoSeleccionado() { return metodoPagoSeleccionado; }
    public void setMetodoPagoSeleccionado(MetodoPago metodoPagoSeleccionado) { this.metodoPagoSeleccionado = metodoPagoSeleccionado; }

    public List<PagoFactura> getPagosFactura() { return pagosFactura; }

    public String getMotivoAnulacion() { return motivoAnulacion; }
    public void setMotivoAnulacion(String motivoAnulacion) { this.motivoAnulacion = motivoAnulacion; }

    public EstadoFacturacion getEstadoFiltro() { return estadoFiltro; }
    public void setEstadoFiltro(EstadoFacturacion estadoFiltro) { this.estadoFiltro = estadoFiltro; }

    public Long getPacienteFiltroId() { return pacienteFiltroId; }
    public void setPacienteFiltroId(Long pacienteFiltroId) { this.pacienteFiltroId = pacienteFiltroId; }

    public Long getOdontologoFiltroId() { return odontologoFiltroId; }
    public void setOdontologoFiltroId(Long odontologoFiltroId) { this.odontologoFiltroId = odontologoFiltroId; }

    public LocalDateTime getFechaInicioFiltro() { return fechaInicioFiltro; }
    public void setFechaInicioFiltro(LocalDateTime fechaInicioFiltro) { this.fechaInicioFiltro = fechaInicioFiltro; }

    public LocalDateTime getFechaFinFiltro() { return fechaFinFiltro; }
    public void setFechaFinFiltro(LocalDateTime fechaFinFiltro) { this.fechaFinFiltro = fechaFinFiltro; }

    public EstadoFacturacion[] getEstadosFactura() { return EstadoFacturacion.values(); }
    public MetodoPago[] getMetodosPago() { return MetodoPago.values(); }

    // Getters y setters para los nuevos filtros
    public String getFiltroNumero() { return filtroNumero; }
    public void setFiltroNumero(String filtroNumero) { this.filtroNumero = filtroNumero; }

    public String getFiltroEstado() { return filtroEstado; }
    public void setFiltroEstado(String filtroEstado) { this.filtroEstado = filtroEstado; }

    public Date getFiltroFechaInicio() { return filtroFechaInicio; }
    public void setFiltroFechaInicio(Date filtroFechaInicio) { this.filtroFechaInicio = filtroFechaInicio; }

    public Date getFiltroFechaFin() { return filtroFechaFin; }
    public void setFiltroFechaFin(Date filtroFechaFin) { this.filtroFechaFin = filtroFechaFin; }

    public BigDecimal getFiltroMontoMinimo() { return filtroMontoMinimo; }
    public void setFiltroMontoMinimo(BigDecimal filtroMontoMinimo) { this.filtroMontoMinimo = filtroMontoMinimo; }
}