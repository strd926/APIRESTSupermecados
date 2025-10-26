package com.proyectofinal.examenfinal.services;

import com.proyectofinal.examenfinal.models.Cita;
import com.proyectofinal.examenfinal.models.Odontologo;
import com.proyectofinal.examenfinal.enums.EstadoCita;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import net.sf.jasperreports.engine.JRException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.logging.Logger;

/**
 * Servicio para generar reportes específicos de citas
 */
@ApplicationScoped
public class ReporteCitasService {

    private static final Logger logger = Logger.getLogger(ReporteCitasService.class.getName());

    @Inject
    private EntityManager entityManager;

    @Inject
    private ReporteService reporteService;

    /**
     * Genera reporte de citas por período y odontólogo
     * 
     * @param fechaInicio Fecha de inicio del período
     * @param fechaFin Fecha de fin del período
     * @param odontologo Odontólogo específico (null para todos)
     * @param estado Estado de cita específico (null para todos)
     * @return Array de bytes del PDF generado
     * @throws JRException Si hay error en la generación del reporte
     */
    public byte[] generarReporteCitas(LocalDate fechaInicio, LocalDate fechaFin, 
                                     Odontologo odontologo, EstadoCita estado) throws JRException {
        try {
            logger.info("Generando reporte de citas del " + fechaInicio + " al " + fechaFin);

            // Obtener datos de citas
            List<CitaReporteDTO> citasData = obtenerDatosCitas(fechaInicio, fechaFin, odontologo, estado);

            // Crear parámetros del reporte
            Map<String, Object> parameters = reporteService.crearParametrosBase();
            parameters.put("fechaInicio", java.sql.Date.valueOf(fechaInicio));
            parameters.put("fechaFin", java.sql.Date.valueOf(fechaFin));
            parameters.put("nombreOdontologo", odontologo != null ? odontologo.getNombreCompleto() : null);

            // Generar reporte
            return reporteService.generarReportePDF("/reportes/reporte_citas.jasper", parameters, citasData);

        } catch (Exception e) {
            logger.severe("Error al generar reporte de citas: " + e.getMessage());
            throw new JRException("Error al generar reporte de citas", e);
        }
    }

    /**
     * Genera reporte de citas por semana
     * 
     * @param fechaInicio Fecha de inicio de la semana
     * @param odontologo Odontólogo específico (null para todos)
     * @return Array de bytes del PDF generado
     * @throws JRException Si hay error en la generación del reporte
     */
    public byte[] generarReporteCitasSemanal(LocalDate fechaInicio, Odontologo odontologo) throws JRException {
        LocalDate fechaFin = fechaInicio.plusDays(6);
        return generarReporteCitas(fechaInicio, fechaFin, odontologo, null);
    }

    /**
     * Genera reporte de citas por mes
     * 
     * @param año Año del reporte
     * @param mes Mes del reporte (1-12)
     * @param odontologo Odontólogo específico (null para todos)
     * @return Array de bytes del PDF generado
     * @throws JRException Si hay error en la generación del reporte
     */
    public byte[] generarReporteCitasMensual(int año, int mes, Odontologo odontologo) throws JRException {
        LocalDate fechaInicio = LocalDate.of(año, mes, 1);
        LocalDate fechaFin = fechaInicio.withDayOfMonth(fechaInicio.lengthOfMonth());
        return generarReporteCitas(fechaInicio, fechaFin, odontologo, null);
    }

    /**
     * Obtiene los datos de citas para el reporte
     */
    private List<CitaReporteDTO> obtenerDatosCitas(LocalDate fechaInicio, LocalDate fechaFin, 
                                                  Odontologo odontologo, EstadoCita estado) {
        StringBuilder jpql = new StringBuilder();
        jpql.append("SELECT c FROM Cita c ");
        jpql.append("WHERE c.fechaHora >= :fechaInicio AND c.fechaHora <= :fechaFin ");

        if (odontologo != null) {
            jpql.append("AND c.odontologo = :odontologo ");
        }

        if (estado != null) {
            jpql.append("AND c.estado = :estado ");
        }

        jpql.append("ORDER BY c.fechaHora ASC");

        TypedQuery<Cita> query = entityManager.createQuery(jpql.toString(), Cita.class);
        query.setParameter("fechaInicio", fechaInicio.atStartOfDay());
        query.setParameter("fechaFin", fechaFin.atTime(23, 59, 59));

        if (odontologo != null) {
            query.setParameter("odontologo", odontologo);
        }

        if (estado != null) {
            query.setParameter("estado", estado);
        }

        List<Cita> citas = query.getResultList();
        List<CitaReporteDTO> citasData = new ArrayList<>();

        for (Cita cita : citas) {
            CitaReporteDTO dto = new CitaReporteDTO();
            dto.setId(cita.getId());
            dto.setFechaHora(cita.getFechaHora());
            dto.setPacienteNombre(cita.getPaciente().getNombreCompleto());
            dto.setOdontologoNombre(cita.getOdontologo().getNombreCompleto());
            dto.setTratamientoNombre(cita.getTratamiento().getNombre());
            dto.setEstado(cita.getEstado().getDisplayName());
            dto.setMotivoConsulta(cita.getMotivoConsulta());
            citasData.add(dto);
        }

        return citasData;
    }

    /**
     * DTO para datos de citas en reportes
     */
    public static class CitaReporteDTO {
        private Long id;
        private LocalDateTime fechaHora;
        private String pacienteNombre;
        private String odontologoNombre;
        private String tratamientoNombre;
        private String estado;
        private String motivoConsulta;

        // Getters y Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public LocalDateTime getFechaHora() { return fechaHora; }
        public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

        public String getPacienteNombre() { return pacienteNombre; }
        public void setPacienteNombre(String pacienteNombre) { this.pacienteNombre = pacienteNombre; }

        public String getOdontologoNombre() { return odontologoNombre; }
        public void setOdontologoNombre(String odontologoNombre) { this.odontologoNombre = odontologoNombre; }

        public String getTratamientoNombre() { return tratamientoNombre; }
        public void setTratamientoNombre(String tratamientoNombre) { this.tratamientoNombre = tratamientoNombre; }

        public String getEstado() { return estado; }
        public void setEstado(String estado) { this.estado = estado; }

        public String getMotivoConsulta() { return motivoConsulta; }
        public void setMotivoConsulta(String motivoConsulta) { this.motivoConsulta = motivoConsulta; }
    }
}