package com.proyectofinal.examenfinal.services;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import net.sf.jasperreports.engine.JRException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.logging.Logger;

/**
 * Servicio para generar reportes específicos de tratamientos
 */
@ApplicationScoped
public class ReporteTratamientosService {

    private static final Logger logger = Logger.getLogger(ReporteTratamientosService.class.getName());

    @Inject
    private EntityManager entityManager;

    @Inject
    private ReporteService reporteService;

    /**
     * Genera reporte de tratamientos más demandados
     * 
     * @param fechaInicio Fecha de inicio del período
     * @param fechaFin Fecha de fin del período
     * @param limite Número máximo de tratamientos a incluir
     * @return Array de bytes del PDF generado
     * @throws JRException Si hay error en la generación del reporte
     */
    public byte[] generarReporteTratamientosDemandados(LocalDate fechaInicio, LocalDate fechaFin, 
                                                      int limite) throws JRException {
        try {
            logger.info("Generando reporte de tratamientos más demandados del " + fechaInicio + " al " + fechaFin);

            // Obtener datos de tratamientos
            List<TratamientoDemandadoDTO> tratamientosData = obtenerTratamientosDemandados(fechaInicio, fechaFin, limite);

            // Crear parámetros del reporte
            Map<String, Object> parameters = reporteService.crearParametrosBase();
            parameters.put("fechaInicio", java.sql.Date.valueOf(fechaInicio));
            parameters.put("fechaFin", java.sql.Date.valueOf(fechaFin));

            // Generar reporte
            return reporteService.generarReportePDF("/reportes/reporte_tratamientos_demandados.jasper", 
                                                  parameters, tratamientosData);

        } catch (Exception e) {
            logger.severe("Error al generar reporte de tratamientos demandados: " + e.getMessage());
            throw new JRException("Error al generar reporte de tratamientos demandados", e);
        }
    }

    /**
     * Genera reporte de tratamientos más demandados del mes actual
     * 
     * @return Array de bytes del PDF generado
     * @throws JRException Si hay error en la generación del reporte
     */
    public byte[] generarReporteTratamientosMesActual() throws JRException {
        LocalDate hoy = LocalDate.now();
        LocalDate inicioMes = hoy.withDayOfMonth(1);
        LocalDate finMes = hoy.withDayOfMonth(hoy.lengthOfMonth());
        return generarReporteTratamientosDemandados(inicioMes, finMes, 20);
    }

    /**
     * Obtiene estadísticas de tratamientos para un período
     * 
     * @param fechaInicio Fecha de inicio del período
     * @param fechaFin Fecha de fin del período
     * @return Mapa con estadísticas
     */
    public Map<String, Object> obtenerEstadisticasTratamientos(LocalDate fechaInicio, LocalDate fechaFin) {
        Map<String, Object> estadisticas = new HashMap<>();

        // Total de citas por tratamiento
        String jpqlCitas = """
            SELECT t.nombre, COUNT(c.id) 
            FROM Cita c 
            JOIN c.tratamiento t 
            WHERE c.fechaHora >= :fechaInicio AND c.fechaHora <= :fechaFin 
            GROUP BY t.id, t.nombre 
            ORDER BY COUNT(c.id) DESC
            """;

        Query queryCitas = entityManager.createQuery(jpqlCitas);
        queryCitas.setParameter("fechaInicio", fechaInicio.atStartOfDay());
        queryCitas.setParameter("fechaFin", fechaFin.atTime(23, 59, 59));
        queryCitas.setMaxResults(10);

        @SuppressWarnings("unchecked")
        List<Object[]> resultadosCitas = queryCitas.getResultList();
        estadisticas.put("tratamientosMasDemandados", resultadosCitas);

        // Total de ingresos por tratamiento
        String jpqlIngresos = """
            SELECT t.nombre, SUM(f.total) 
            FROM Factura f 
            JOIN f.cita c 
            JOIN c.tratamiento t 
            WHERE f.fechaFactura >= :fechaInicio AND f.fechaFactura <= :fechaFin 
            AND f.estado = com.proyectofinal.examenfinal.enums.EstadoFactura.PAGADA
            GROUP BY t.id, t.nombre 
            ORDER BY SUM(f.total) DESC
            """;

        Query queryIngresos = entityManager.createQuery(jpqlIngresos);
        queryIngresos.setParameter("fechaInicio", fechaInicio);
        queryIngresos.setParameter("fechaFin", fechaFin);
        queryIngresos.setMaxResults(10);

        @SuppressWarnings("unchecked")
        List<Object[]> resultadosIngresos = queryIngresos.getResultList();
        estadisticas.put("tratamientosMasRentables", resultadosIngresos);

        return estadisticas;
    }

    /**
     * Obtiene los datos de tratamientos más demandados
     */
    private List<TratamientoDemandadoDTO> obtenerTratamientosDemandados(LocalDate fechaInicio, LocalDate fechaFin, int limite) {
        String jpql = """
            SELECT 
                t.nombre,
                COUNT(c.id) as cantidadCitas,
                COALESCE(SUM(f.total), 0) as ingresoTotal,
                COALESCE(AVG(f.total), 0) as promedioIngreso
            FROM TratamientoOdontologico t
            LEFT JOIN Cita c ON c.tratamiento = t AND c.fechaHora >= :fechaInicio AND c.fechaHora <= :fechaFin
            LEFT JOIN Factura f ON f.cita = c AND f.estado = com.proyectofinal.examenfinal.enums.EstadoFactura.PAGADA
            WHERE t.activo = true
            GROUP BY t.id, t.nombre
            HAVING COUNT(c.id) > 0
            ORDER BY COUNT(c.id) DESC, SUM(f.total) DESC
            """;

        Query query = entityManager.createQuery(jpql);
        query.setParameter("fechaInicio", fechaInicio.atStartOfDay());
        query.setParameter("fechaFin", fechaFin.atTime(23, 59, 59));
        query.setMaxResults(limite);

        @SuppressWarnings("unchecked")
        List<Object[]> resultados = query.getResultList();

        // Calcular total de ingresos para porcentajes
        BigDecimal totalIngresos = BigDecimal.ZERO;
        for (Object[] resultado : resultados) {
            BigDecimal ingreso = (BigDecimal) resultado[2];
            totalIngresos = totalIngresos.add(ingreso);
        }

        List<TratamientoDemandadoDTO> tratamientosData = new ArrayList<>();
        for (Object[] resultado : resultados) {
            TratamientoDemandadoDTO dto = new TratamientoDemandadoDTO();
            dto.setNombreTratamiento((String) resultado[0]);
            dto.setCantidadCitas((Long) resultado[1]);
            dto.setIngresoTotal((BigDecimal) resultado[2]);
            dto.setPromedioIngreso((BigDecimal) resultado[3]);

            // Calcular porcentaje del total
            BigDecimal porcentaje = BigDecimal.ZERO;
            if (totalIngresos.compareTo(BigDecimal.ZERO) > 0) {
                porcentaje = dto.getIngresoTotal()
                    .multiply(BigDecimal.valueOf(100))
                    .divide(totalIngresos, 2, RoundingMode.HALF_UP);
            }
            dto.setPorcentajeTotal(porcentaje);

            tratamientosData.add(dto);
        }

        return tratamientosData;
    }

    /**
     * DTO para datos de tratamientos demandados en reportes
     */
    public static class TratamientoDemandadoDTO {
        private String nombreTratamiento;
        private Long cantidadCitas;
        private BigDecimal ingresoTotal;
        private BigDecimal promedioIngreso;
        private BigDecimal porcentajeTotal;

        // Getters y Setters
        public String getNombreTratamiento() { return nombreTratamiento; }
        public void setNombreTratamiento(String nombreTratamiento) { this.nombreTratamiento = nombreTratamiento; }

        public Long getCantidadCitas() { return cantidadCitas; }
        public void setCantidadCitas(Long cantidadCitas) { this.cantidadCitas = cantidadCitas; }

        public BigDecimal getIngresoTotal() { return ingresoTotal; }
        public void setIngresoTotal(BigDecimal ingresoTotal) { this.ingresoTotal = ingresoTotal; }

        public BigDecimal getPromedioIngreso() { return promedioIngreso; }
        public void setPromedioIngreso(BigDecimal promedioIngreso) { this.promedioIngreso = promedioIngreso; }

        public BigDecimal getPorcentajeTotal() { return porcentajeTotal; }
        public void setPorcentajeTotal(BigDecimal porcentajeTotal) { this.porcentajeTotal = porcentajeTotal; }
    }
}