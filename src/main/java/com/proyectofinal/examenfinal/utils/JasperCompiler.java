package com.proyectofinal.examenfinal.utils;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.FileOutputStream;
import java.io.File;
import java.util.logging.Logger;

/**
 * Utilidad para compilar archivos JRXML a formato .jasper
 */
public class JasperCompiler {

    private static final Logger logger = Logger.getLogger(JasperCompiler.class.getName());

    /**
     * Compila un archivo JRXML a .jasper
     * 
     * @param jrxmlPath Ruta del archivo JRXML en resources
     * @param jasperPath Ruta donde guardar el archivo .jasper compilado
     * @throws JRException Si hay error en la compilación
     */
    public static void compilarReporte(String jrxmlPath, String jasperPath) throws JRException {
        try {
            logger.info("Compilando reporte: " + jrxmlPath + " -> " + jasperPath);

            // Cargar el archivo JRXML
            InputStream jrxmlStream = JasperCompiler.class.getResourceAsStream(jrxmlPath);
            if (jrxmlStream == null) {
                throw new JRException("No se encontró el archivo JRXML: " + jrxmlPath);
            }

            // Crear directorio de destino si no existe
            File jasperFile = new File(jasperPath);
            jasperFile.getParentFile().mkdirs();

            // Compilar y guardar
            try (OutputStream jasperStream = new FileOutputStream(jasperFile)) {
                JasperCompileManager.compileReportToStream(jrxmlStream, jasperStream);
            }

            logger.info("Reporte compilado exitosamente: " + jasperPath);

        } catch (Exception e) {
            logger.severe("Error al compilar reporte: " + e.getMessage());
            throw new JRException("Error al compilar reporte: " + jrxmlPath, e);
        }
    }

    /**
     * Compila todos los reportes básicos del sistema
     */
    public static void compilarReportesBasicos() {
        try {
            // Crear directorio de reportes compilados
            String baseDir = "src/main/resources/reportes/";
            
            // Compilar reporte de citas
            compilarReporte("/reportes/reporte_citas.jrxml", 
                          baseDir + "reporte_citas.jasper");
            
            // Compilar reporte de ingresos
            compilarReporte("/reportes/reporte_ingresos.jrxml", 
                          baseDir + "reporte_ingresos.jasper");
            
            // Compilar reporte de tratamientos demandados
            compilarReporte("/reportes/reporte_tratamientos_demandados.jrxml", 
                          baseDir + "reporte_tratamientos_demandados.jasper");
            
            // Compilar reporte de nuevos pacientes
            compilarReporte("/reportes/reporte_nuevos_pacientes.jrxml", 
                          baseDir + "reporte_nuevos_pacientes.jasper");

            logger.info("Todos los reportes básicos compilados exitosamente");

        } catch (JRException e) {
            logger.severe("Error al compilar reportes básicos: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Método main para compilar reportes desde línea de comandos
     */
    public static void main(String[] args) {
        compilarReportesBasicos();
    }
}