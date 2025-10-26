package com.proyectofinal.examenfinal.services;

import com.proyectofinal.examenfinal.models.Paciente;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import net.sf.jasperreports.engine.JRException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.logging.Logger;

/**
 * Servicio para generar reportes específicos de pacientes
 */
@ApplicationScoped
public class ReportePacientesService {

    private static final Logger logger = Logger.getLogger(ReportePacientesService.class.getName());

    @Inject
    private EntityManager entityManager;

    @Inject
    private ReporteService reporteService;

    /**
     * Genera reporte de nuevos pacientes por período
     * 
     * @param fechaInicio Fecha de inicio del período
     * @param fechaFin Fecha de fin del período
     * @return Array de bytes del PDF generado
     * @throws JRException Si hay error en la generación del reporte
     */
    public byte[] generarReporteNuevosPacientes(LocalDate fechaInicio, LocalDate fechaFin) throws JRException {
        try {
            logger.info("Generando reporte de nuevos pacientes del " + fechaInicio + " al " + fechaFin);

            // Obtener datos de nuevos pacientes
            List<NuevoPacienteDTO> pacientesData = obtenerNuevosPacientes(fechaInicio, fechaFin);

            // Crear parámetros del reporte
            Map<String, Object> parameters = reporteService.crearParametrosBase();
            parameters.put("fechaInicio", java.sql.Date.valueOf(fechaInicio));
            parameters.put("fechaFin", java.sql.Date.valueOf(fechaFin));

            // Generar reporte
            return reporteService.generarReportePDF("/reportes/reporte_nuevos_pacientes.jasper", 
                                                  parameters, pacientesData);

        } catch (Exception e) {
            logger.severe("Error al generar reporte de nuevos pacientes: " + e.getMessage());
            throw new JRException("Error al generar reporte de nuevos pacientes", e);
        }
    }

    /**
     * Genera reporte de nuevos pacientes del mes actual
     * 
     * @return Array de bytes del PDF generado
     * @throws JRException Si hay error en la generación del reporte
     */
    public byte[] generarReporteNuevosPacientesMesActual() throws JRException {
        LocalDate hoy = LocalDate.now();
        LocalDate inicioMes = hoy.withDayOfMonth(1);
        LocalDate finMes = hoy.withDayOfMonth(hoy.lengthOfMonth());
        return generarReporteNuevosPacientes(inicioMes, finMes);
    }

    /**
     * Genera reporte de nuevos pacientes por año
     * 
     * @param año Año del reporte
     * @return Array de bytes del PDF generado
     * @throws JRException Si hay error en la generación del reporte
     */
    public byte[] generarReporteNuevosPacientesAnual(int año) throws JRException {
        LocalDate fechaInicio = LocalDate.of(año, 1, 1);
        LocalDate fechaFin = LocalDate.of(año, 12, 31);
        return generarReporteNuevosPacientes(fechaInicio, fechaFin);
    }

    /**
     * Obtiene estadísticas de nuevos pacientes
     * 
     * @param fechaInicio Fecha de inicio del período
     * @param fechaFin Fecha de fin del período
     * @return Mapa con estadísticas
     */
    public Map<String, Object> obtenerEstadisticasNuevosPacientes(LocalDate fechaInicio, LocalDate fechaFin) {
        Map<String, Object> estadisticas = new HashMap<>();

        // Total de nuevos pacientes
        Long totalNuevos = entityManager.createQuery(
            "SELECT COUNT(p) FROM Paciente p WHERE p.fechaCreacion >= :fechaInicio AND p.fechaCreacion <= :fechaFin",
            Long.class)
            .setParameter("fechaInicio", java.sql.Date.valueOf(fechaInicio))
            .setParameter("fechaFin", java.sql.Date.valueOf(fechaFin))
            .getSingleResult();

        // Nuevos pacientes por mes (últimos 12 meses)
        String jpqlPorMes = """
            SELECT 
                YEAR(p.fechaRegistro) as año,
                MONTH(p.fechaRegistro) as mes,
                COUNT(p) as cantidad
            FROM Paciente p 
            WHERE p.fechaCreacion >= :fechaInicio12Meses
            GROUP BY YEAR(p.fechaCreacion), MONTH(p.fechaCreacion)
            ORDER BY YEAR(p.fechaCreacion), MONTH(p.fechaCreacion)
            """;

        Query queryPorMes = entityManager.createQuery(jpqlPorMes);
        queryPorMes.setParameter("fechaInicio12Meses", java.sql.Date.valueOf(fechaFin.minusMonths(12)));

        @SuppressWarnings("unchecked")
        List<Object[]> resultadosPorMes = queryPorMes.getResultList();

        // Promedio de edad de nuevos pacientes
        Double promedioEdad = entityManager.createQuery(
            "SELECT AVG(YEAR(CURRENT_DATE) - YEAR(p.fechaNacimiento)) FROM Paciente p " +
            "WHERE p.fechaCreacion >= :fechaInicio AND p.fechaCreacion <= :fechaFin",
            Double.class)
            .setParameter("fechaInicio", java.sql.Date.valueOf(fechaInicio))
            .setParameter("fechaFin", java.sql.Date.valueOf(fechaFin))
            .getSingleResult();

        // Pacientes con primera cita programada
        Long pacientesConCita = entityManager.createQuery(
            "SELECT COUNT(DISTINCT p) FROM Paciente p " +
            "JOIN Cita c ON c.paciente = p " +
            "WHERE p.fechaCreacion >= :fechaInicio AND p.fechaCreacion <= :fechaFin",
            Long.class)
            .setParameter("fechaInicio", java.sql.Date.valueOf(fechaInicio))
            .setParameter("fechaFin", java.sql.Date.valueOf(fechaFin))
            .getSingleResult();

        estadisticas.put("totalNuevos", totalNuevos);
        estadisticas.put("nuevosPorMes", resultadosPorMes);
        estadisticas.put("promedioEdad", promedioEdad != null ? promedioEdad.intValue() : 0);
        estadisticas.put("pacientesConCita", pacientesConCita);
        estadisticas.put("porcentajeConCita", 
            totalNuevos > 0 ? (pacientesConCita * 100.0 / totalNuevos) : 0.0);

        return estadisticas;
    }

    /**
     * Obtiene los datos de nuevos pacientes para el reporte
     */
    private List<NuevoPacienteDTO> obtenerNuevosPacientes(LocalDate fechaInicio, LocalDate fechaFin) {
        String jpql = """
            SELECT p FROM Paciente p 
            WHERE p.fechaCreacion >= :fechaInicio AND p.fechaCreacion <= :fechaFin 
            ORDER BY p.fechaCreacion DESC
            """;

        TypedQuery<Paciente> query = entityManager.createQuery(jpql, Paciente.class);
        query.setParameter("fechaInicio", java.sql.Date.valueOf(fechaInicio));
        query.setParameter("fechaFin", java.sql.Date.valueOf(fechaFin));

        List<Paciente> pacientes = query.getResultList();
        List<NuevoPacienteDTO> pacientesData = new ArrayList<>();

        for (Paciente paciente : pacientes) {
            NuevoPacienteDTO dto = new NuevoPacienteDTO();
            dto.setNombreCompleto(paciente.getNombreCompleto());
            dto.setDpi(paciente.getDpi());
            dto.setTelefono(paciente.getTelefono());
            dto.setEmail(""); // Campo no disponible en el modelo actual
            dto.setFechaRegistro(paciente.getFechaCreacion().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate());
            dto.setEdad(paciente.getEdad());

            // Buscar primera cita del paciente
            TypedQuery<LocalDateTime> citaQuery = entityManager.createQuery(
                "SELECT MIN(c.fechaHora) FROM Cita c WHERE c.paciente = :paciente",
                LocalDateTime.class);
            citaQuery.setParameter("paciente", paciente);
            LocalDateTime primeraCita = citaQuery.getSingleResult();
            dto.setPrimeraCita(primeraCita);

            pacientesData.add(dto);
        }

        return pacientesData;
    }

    /**
     * DTO para datos de nuevos pacientes en reportes
     */
    public static class NuevoPacienteDTO {
        private String nombreCompleto;
        private String dpi;
        private String telefono;
        private String email;
        private LocalDate fechaRegistro;
        private Integer edad;
        private LocalDateTime primeraCita;

        // Getters y Setters
        public String getNombreCompleto() { return nombreCompleto; }
        public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

        public String getDpi() { return dpi; }
        public void setDpi(String dpi) { this.dpi = dpi; }

        public String getTelefono() { return telefono; }
        public void setTelefono(String telefono) { this.telefono = telefono; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public LocalDate getFechaRegistro() { return fechaRegistro; }
        public void setFechaRegistro(LocalDate fechaRegistro) { this.fechaRegistro = fechaRegistro; }

        public Integer getEdad() { return edad; }
        public void setEdad(Integer edad) { this.edad = edad; }

        public LocalDateTime getPrimeraCita() { return primeraCita; }
        public void setPrimeraCita(LocalDateTime primeraCita) { this.primeraCita = primeraCita; }
    }
}