package com.proyectofinal.examenfinal.services;

import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.util.JRLoader;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Servicio base para generación de reportes PDF usando JasperReports
 */
@ApplicationScoped
public class ReporteService {

    private static final Logger logger = Logger.getLogger(ReporteService.class.getName());

    @Inject
    private EntityManager entityManager;

    /**
     * Genera un reporte PDF a partir de una plantilla y datos
     * 
     * @param templatePath Ruta del archivo .jasper en resources
     * @param parameters Parámetros para el reporte
     * @param dataSource Fuente de datos (Collection de objetos)
     * @return Array de bytes del PDF generado
     * @throws JRException Si hay error en la generación del reporte
     */
    public byte[] generarReportePDF(String templatePath, Map<String, Object> parameters, Collection<?> dataSource) throws JRException {
        try {
            logger.info("Generando reporte PDF: " + templatePath);

            // Cargar la plantilla compilada
            InputStream templateStream = getClass().getResourceAsStream(templatePath);
            if (templateStream == null) {
                throw new JRException("No se encontró la plantilla: " + templatePath);
            }

            JasperReport jasperReport = (JasperReport) JRLoader.loadObject(templateStream);

            // Crear fuente de datos
            JRBeanCollectionDataSource jrDataSource = new JRBeanCollectionDataSource(dataSource);

            // Llenar el reporte
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, jrDataSource);

            // Exportar a PDF
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            JasperExportManager.exportReportToPdfStream(jasperPrint, outputStream);

            logger.info("Reporte PDF generado exitosamente");
            return outputStream.toByteArray();

        } catch (Exception e) {
            logger.severe("Error al generar reporte PDF: " + e.getMessage());
            throw new JRException("Error al generar reporte PDF", e);
        }
    }

    /**
     * Genera un reporte PDF usando una consulta SQL directa
     * 
     * @param templatePath Ruta del archivo .jasper en resources
     * @param parameters Parámetros para el reporte
     * @return Array de bytes del PDF generado
     * @throws JRException Si hay error en la generación del reporte
     */
    public byte[] generarReportePDFConSQL(String templatePath, Map<String, Object> parameters) throws JRException {
        try {
            logger.info("Generando reporte PDF con SQL: " + templatePath);

            // Cargar la plantilla compilada
            InputStream templateStream = getClass().getResourceAsStream(templatePath);
            if (templateStream == null) {
                throw new JRException("No se encontró la plantilla: " + templatePath);
            }

            JasperReport jasperReport = (JasperReport) JRLoader.loadObject(templateStream);

            // Usar conexión de JPA
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, 
                entityManager.unwrap(java.sql.Connection.class));

            // Exportar a PDF
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            JasperExportManager.exportReportToPdfStream(jasperPrint, outputStream);

            logger.info("Reporte PDF con SQL generado exitosamente");
            return outputStream.toByteArray();

        } catch (Exception e) {
            logger.severe("Error al generar reporte PDF con SQL: " + e.getMessage());
            throw new JRException("Error al generar reporte PDF con SQL", e);
        }
    }

    /**
     * Crea un mapa de parámetros base para los reportes
     * 
     * @return Mapa con parámetros comunes
     */
    public Map<String, Object> crearParametrosBase() {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("REPORT_LOCALE", new java.util.Locale("es", "GT"));
        parameters.put("REPORT_TIME_ZONE", java.util.TimeZone.getTimeZone("America/Guatemala"));
        parameters.put("fechaGeneracion", new java.util.Date());
        parameters.put("nombreClinica", "Clínica Odontológica San José");
        parameters.put("direccionClinica", "Ciudad de Guatemala, Guatemala");
        parameters.put("telefonoClinica", "+502 2234-5678");
        return parameters;
    }

    /**
     * Valida que los parámetros requeridos estén presentes
     * 
     * @param parameters Parámetros a validar
     * @param requiredParams Parámetros requeridos
     * @throws IllegalArgumentException Si falta algún parámetro requerido
     */
    public void validarParametros(Map<String, Object> parameters, String... requiredParams) {
        for (String param : requiredParams) {
            if (!parameters.containsKey(param) || parameters.get(param) == null) {
                throw new IllegalArgumentException("Parámetro requerido faltante: " + param);
            }
        }
    }
}