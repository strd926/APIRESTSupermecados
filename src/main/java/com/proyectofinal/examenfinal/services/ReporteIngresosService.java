package com.proyectofinal.examenfinal.services;

import com.proyectofinal.examenfinal.models.Factura;
import com.proyectofinal.examenfinal.enums.EstadoFacturacion;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import net.sf.jasperreports.engine.JRException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.logging.Logger;

/**
 * Servicio para generar reportes específicos de ingresos
 */
@ApplicationScoped
public class ReporteIngresosService {

    private static final Logger logger = Logger.getLogger(ReporteIngresosService.class.getName());

    @Inject
    private EntityManager entityManager;

    @Inject
    private ReporteService reporteService;

    /**
     * Genera reporte de ingresos por período
     * 
     * @param fechaInicio Fecha de inicio del período
     * @param fechaFin Fecha de fin del período
     * @param soloFacturasPagadas Si incluir solo facturas pagadas
     * @return Array de bytes del PDF generado
     * @throws JRException Si hay error en la generación del reporte
     */
    public byte[] generarReporteIngresos(LocalDate fechaInicio, LocalDate fechaFin, 
                                        boolean soloFacturasPagadas) throws JRException {
        try {
            logger.info("Generando reporte de ingresos del " + fechaInicio + " al " + fechaFin);

            // Obtener datos de facturas
            List<FacturaReporteDTO> facturasData = obtenerDatosFacturas(fechaInicio, fechaFin, soloFacturasPagadas);

            // Crear parámetros del reporte
            Map<String, Object> parameters = reporteService.crearParametrosBase();
            parameters.put("fechaInicio", java.sql.Date.valueOf(fechaInicio));
            parameters.put("fechaFin", java.sql.Date.valueOf(fechaFin));

            // Generar reporte
            return reporteService.generarReportePDF("/reportes/reporte_ingresos.jasper", parameters, facturasData);

        } catch (Exception e) {
            logger.severe("Error al generar reporte de ingresos: " + e.getMessage());
            throw new JRException("Error al generar reporte de ingresos", e);
        }
    }

    /**
     * Genera reporte de ingresos mensuales
     * 
     * @param año Año del reporte
     * @param mes Mes del reporte (1-12)
     * @return Array de bytes del PDF generado
     * @throws JRException Si hay error en la generación del reporte
     */
    public byte[] generarReporteIngresosMensual(int año, int mes) throws JRException {
        LocalDate fechaInicio = LocalDate.of(año, mes, 1);
        LocalDate fechaFin = fechaInicio.withDayOfMonth(fechaInicio.lengthOfMonth());
        return generarReporteIngresos(fechaInicio, fechaFin, false);
    }

    /**
     * Genera reporte de ingresos anuales
     * 
     * @param año Año del reporte
     * @return Array de bytes del PDF generado
     * @throws JRException Si hay error en la generación del reporte
     */
    public byte[] generarReporteIngresosAnual(int año) throws JRException {
        LocalDate fechaInicio = LocalDate.of(año, 1, 1);
        LocalDate fechaFin = LocalDate.of(año, 12, 31);
        return generarReporteIngresos(fechaInicio, fechaFin, false);
    }

    /**
     * Calcula métricas de ingresos para un período
     * 
     * @param fechaInicio Fecha de inicio del período
     * @param fechaFin Fecha de fin del período
     * @return Mapa con métricas calculadas
     */
    public Map<String, Object> calcularMetricasIngresos(LocalDate fechaInicio, LocalDate fechaFin) {
        Map<String, Object> metricas = new HashMap<>();

        // Total de facturas generadas
        Long totalFacturas = entityManager.createQuery(
            "SELECT COUNT(f) FROM Factura f WHERE f.fechaCreacion >= :fechaInicio AND f.fechaCreacion <= :fechaFin",
            Long.class)
            .setParameter("fechaInicio", java.sql.Date.valueOf(fechaInicio))
            .setParameter("fechaFin", java.sql.Date.valueOf(fechaFin))
            .getSingleResult();

        // Total de ingresos (facturas pagadas)
        BigDecimal totalIngresos = entityManager.createQuery(
            "SELECT COALESCE(SUM(f.total), 0) FROM Factura f " +
            "WHERE f.fechaCreacion >= :fechaInicio AND f.fechaCreacion <= :fechaFin " +
            "AND f.estado = :estadoPagada",
            BigDecimal.class)
            .setParameter("fechaInicio", java.sql.Date.valueOf(fechaInicio))
            .setParameter("fechaFin", java.sql.Date.valueOf(fechaFin))
            .setParameter("estadoPagada", EstadoFacturacion.PAGADO)
            .getSingleResult();

        // Total pendiente de cobro
        BigDecimal totalPendiente = entityManager.createQuery(
            "SELECT COALESCE(SUM(f.total), 0) FROM Factura f " +
            "WHERE f.fechaCreacion >= :fechaInicio AND f.fechaCreacion <= :fechaFin " +
            "AND f.estado = :estadoPendiente",
            BigDecimal.class)
            .setParameter("fechaInicio", java.sql.Date.valueOf(fechaInicio))
            .setParameter("fechaFin", java.sql.Date.valueOf(fechaFin))
            .setParameter("estadoPendiente", EstadoFacturacion.PENDIENTE)
            .getSingleResult();

        // Promedio por factura
        BigDecimal promedioFactura = totalFacturas > 0 ? 
            totalIngresos.divide(BigDecimal.valueOf(totalFacturas), 2, BigDecimal.ROUND_HALF_UP) : 
            BigDecimal.ZERO;

        metricas.put("totalFacturas", totalFacturas);
        metricas.put("totalIngresos", totalIngresos);
        metricas.put("totalPendiente", totalPendiente);
        metricas.put("promedioFactura", promedioFactura);

        return metricas;
    }

    /**
     * Obtiene los datos de facturas para el reporte
     */
    private List<FacturaReporteDTO> obtenerDatosFacturas(LocalDate fechaInicio, LocalDate fechaFin, 
                                                        boolean soloFacturasPagadas) {
        StringBuilder jpql = new StringBuilder();
        jpql.append("SELECT f FROM Factura f ");
        jpql.append("WHERE f.fechaCreacion >= :fechaInicio AND f.fechaCreacion <= :fechaFin ");

        if (soloFacturasPagadas) {
            jpql.append("AND f.estado = :estadoPagada ");
        }

        jpql.append("ORDER BY f.fechaCreacion ASC");

        TypedQuery<Factura> query = entityManager.createQuery(jpql.toString(), Factura.class);
        query.setParameter("fechaInicio", java.sql.Date.valueOf(fechaInicio));
        query.setParameter("fechaFin", java.sql.Date.valueOf(fechaFin));

        if (soloFacturasPagadas) {
            query.setParameter("estadoPagada", EstadoFacturacion.PAGADO);
        }

        List<Factura> facturas = query.getResultList();
        List<FacturaReporteDTO> facturasData = new ArrayList<>();

        for (Factura factura : facturas) {
            FacturaReporteDTO dto = new FacturaReporteDTO();
            dto.setNumeroFactura(factura.getNumeroFactura());
            dto.setFechaFactura(factura.getFechaCreacion().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate());
            dto.setPacienteNombre(factura.getCita().getPaciente().getNombreCompleto());
            dto.setTratamientoNombre(factura.getCita().getTratamiento().getNombre());
            dto.setSubtotal(factura.getSubtotal());
            dto.setDescuento(factura.getDescuento());
            dto.setTotal(factura.getTotal());
            dto.setEstadoPago(factura.getEstado().getDisplayName());
            facturasData.add(dto);
        }

        return facturasData;
    }

    /**
     * DTO para datos de facturas en reportes
     */
    public static class FacturaReporteDTO {
        private String numeroFactura;
        private LocalDate fechaFactura;
        private String pacienteNombre;
        private String tratamientoNombre;
        private BigDecimal subtotal;
        private BigDecimal descuento;
        private BigDecimal total;
        private String estadoPago;

        // Getters y Setters
        public String getNumeroFactura() { return numeroFactura; }
        public void setNumeroFactura(String numeroFactura) { this.numeroFactura = numeroFactura; }

        public LocalDate getFechaFactura() { return fechaFactura; }
        public void setFechaFactura(LocalDate fechaFactura) { this.fechaFactura = fechaFactura; }

        public String getPacienteNombre() { return pacienteNombre; }
        public void setPacienteNombre(String pacienteNombre) { this.pacienteNombre = pacienteNombre; }

        public String getTratamientoNombre() { return tratamientoNombre; }
        public void setTratamientoNombre(String tratamientoNombre) { this.tratamientoNombre = tratamientoNombre; }

        public BigDecimal getSubtotal() { return subtotal; }
        public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

        public BigDecimal getDescuento() { return descuento; }
        public void setDescuento(BigDecimal descuento) { this.descuento = descuento; }

        public BigDecimal getTotal() { return total; }
        public void setTotal(BigDecimal total) { this.total = total; }

        public String getEstadoPago() { return estadoPago; }
        public void setEstadoPago(String estadoPago) { this.estadoPago = estadoPago; }
    }
}