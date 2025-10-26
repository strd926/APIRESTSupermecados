package com.proyectofinal.examenfinal.controllers;

import com.proyectofinal.examenfinal.models.Odontologo;
import com.proyectofinal.examenfinal.repositories.OdontologoRepository;
import com.proyectofinal.examenfinal.services.*;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import net.sf.jasperreports.engine.JRException;

import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import java.util.logging.Logger;

/**
 * Managed Bean para gestión de reportes PDF
 */
@Named
@ViewScoped
public class ReporteBean implements Serializable {

    private static final Logger logger = Logger.getLogger(ReporteBean.class.getName());

    @Inject
    private ReporteCitasService reporteCitasService;

    @Inject
    private ReporteIngresosService reporteIngresosService;

    @Inject
    private ReporteTratamientosService reporteTratamientosService;

    @Inject
    private ReportePacientesService reportePacientesService;

    @Inject
    private OdontologoRepository odontologoRepository;

    // Parámetros para reportes de citas
    private LocalDate fechaInicioCitas;
    private LocalDate fechaFinCitas;
    private Odontologo odontologoSeleccionado;

    // Parámetros para reportes de ingresos
    private LocalDate fechaInicioIngresos;
    private LocalDate fechaFinIngresos;
    private boolean soloFacturasPagadas;

    // Parámetros para reportes de tratamientos
    private LocalDate fechaInicioTratamientos;
    private LocalDate fechaFinTratamientos;
    private int limiteTratamientos = 20;

    // Parámetros para reportes de pacientes
    private LocalDate fechaInicioPacientes;
    private LocalDate fechaFinPacientes;

    // Listas para selección
    private List<Odontologo> odontologosDisponibles;

    @PostConstruct
    public void init() {
        // Establecer fechas por defecto (mes actual)
        LocalDate hoy = LocalDate.now();
        LocalDate inicioMes = hoy.withDayOfMonth(1);
        LocalDate finMes = hoy.withDayOfMonth(hoy.lengthOfMonth());

        // Citas
        fechaInicioCitas = inicioMes;
        fechaFinCitas = finMes;

        // Ingresos
        fechaInicioIngresos = inicioMes;
        fechaFinIngresos = finMes;
        soloFacturasPagadas = true;

        // Tratamientos
        fechaInicioTratamientos = inicioMes;
        fechaFinTratamientos = finMes;

        // Pacientes
        fechaInicioPacientes = inicioMes;
        fechaFinPacientes = finMes;

        // Cargar listas
        cargarOdontologos();
    }    /**
   
  * Carga la lista de odontólogos disponibles
     */
    private void cargarOdontologos() {
        try {
            odontologosDisponibles = odontologoRepository.findAllActive();
        } catch (Exception e) {
            logger.severe("Error al cargar odontólogos: " + e.getMessage());
            odontologosDisponibles = List.of();
        }
    }

    /**
     * Genera reporte de citas
     */
    public void generarReporteCitas() {
        try {
            logger.info("Generando reporte de citas del " + fechaInicioCitas + " al " + fechaFinCitas);

            if (fechaInicioCitas == null || fechaFinCitas == null) {
                mostrarMensajeError("Las fechas de inicio y fin son requeridas");
                return;
            }

            if (fechaInicioCitas.isAfter(fechaFinCitas)) {
                mostrarMensajeError("La fecha de inicio no puede ser posterior a la fecha de fin");
                return;
            }

            byte[] pdfBytes = reporteCitasService.generarReporteCitas(
                fechaInicioCitas, fechaFinCitas, odontologoSeleccionado, null);

            descargarPDF(pdfBytes, "reporte_citas_" + fechaInicioCitas + "_" + fechaFinCitas + ".pdf");

        } catch (JRException e) {
            logger.severe("Error al generar reporte de citas: " + e.getMessage());
            mostrarMensajeError("Error al generar el reporte de citas: " + e.getMessage());
        }
    }

    /**
     * Genera reporte de ingresos
     */
    public void generarReporteIngresos() {
        try {
            logger.info("Generando reporte de ingresos del " + fechaInicioIngresos + " al " + fechaFinIngresos);

            if (fechaInicioIngresos == null || fechaFinIngresos == null) {
                mostrarMensajeError("Las fechas de inicio y fin son requeridas");
                return;
            }

            if (fechaInicioIngresos.isAfter(fechaFinIngresos)) {
                mostrarMensajeError("La fecha de inicio no puede ser posterior a la fecha de fin");
                return;
            }

            byte[] pdfBytes = reporteIngresosService.generarReporteIngresos(
                fechaInicioIngresos, fechaFinIngresos, soloFacturasPagadas);

            String tipoFacturas = soloFacturasPagadas ? "pagadas" : "todas";
            descargarPDF(pdfBytes, "reporte_ingresos_" + tipoFacturas + "_" + 
                        fechaInicioIngresos + "_" + fechaFinIngresos + ".pdf");

        } catch (JRException e) {
            logger.severe("Error al generar reporte de ingresos: " + e.getMessage());
            mostrarMensajeError("Error al generar el reporte de ingresos: " + e.getMessage());
        }
    }

    /**
     * Genera reporte de tratamientos más demandados
     */
    public void generarReporteTratamientos() {
        try {
            logger.info("Generando reporte de tratamientos del " + fechaInicioTratamientos + " al " + fechaFinTratamientos);

            if (fechaInicioTratamientos == null || fechaFinTratamientos == null) {
                mostrarMensajeError("Las fechas de inicio y fin son requeridas");
                return;
            }

            if (fechaInicioTratamientos.isAfter(fechaFinTratamientos)) {
                mostrarMensajeError("La fecha de inicio no puede ser posterior a la fecha de fin");
                return;
            }

            byte[] pdfBytes = reporteTratamientosService.generarReporteTratamientosDemandados(
                fechaInicioTratamientos, fechaFinTratamientos, limiteTratamientos);

            descargarPDF(pdfBytes, "reporte_tratamientos_demandados_" + 
                        fechaInicioTratamientos + "_" + fechaFinTratamientos + ".pdf");

        } catch (JRException e) {
            logger.severe("Error al generar reporte de tratamientos: " + e.getMessage());
            mostrarMensajeError("Error al generar el reporte de tratamientos: " + e.getMessage());
        }
    }

    /**
     * Genera reporte de nuevos pacientes
     */
    public void generarReporteNuevosPacientes() {
        try {
            logger.info("Generando reporte de nuevos pacientes del " + fechaInicioPacientes + " al " + fechaFinPacientes);

            if (fechaInicioPacientes == null || fechaFinPacientes == null) {
                mostrarMensajeError("Las fechas de inicio y fin son requeridas");
                return;
            }

            if (fechaInicioPacientes.isAfter(fechaFinPacientes)) {
                mostrarMensajeError("La fecha de inicio no puede ser posterior a la fecha de fin");
                return;
            }

            byte[] pdfBytes = reportePacientesService.generarReporteNuevosPacientes(
                fechaInicioPacientes, fechaFinPacientes);

            descargarPDF(pdfBytes, "reporte_nuevos_pacientes_" + 
                        fechaInicioPacientes + "_" + fechaFinPacientes + ".pdf");

        } catch (JRException e) {
            logger.severe("Error al generar reporte de nuevos pacientes: " + e.getMessage());
            mostrarMensajeError("Error al generar el reporte de nuevos pacientes: " + e.getMessage());
        }
    }    /**

     * Genera reportes rápidos predefinidos
     */
    public void generarReporteCitasSemanal() {
        try {
            LocalDate inicioSemana = LocalDate.now().minusDays(LocalDate.now().getDayOfWeek().getValue() - 1);
            byte[] pdfBytes = reporteCitasService.generarReporteCitasSemanal(inicioSemana, null);
            descargarPDF(pdfBytes, "reporte_citas_semanal_" + inicioSemana + ".pdf");
        } catch (JRException e) {
            mostrarMensajeError("Error al generar reporte semanal de citas: " + e.getMessage());
        }
    }

    public void generarReporteCitasMensual() {
        try {
            LocalDate hoy = LocalDate.now();
            byte[] pdfBytes = reporteCitasService.generarReporteCitasMensual(hoy.getYear(), hoy.getMonthValue(), null);
            descargarPDF(pdfBytes, "reporte_citas_mensual_" + hoy.getYear() + "_" + hoy.getMonthValue() + ".pdf");
        } catch (JRException e) {
            mostrarMensajeError("Error al generar reporte mensual de citas: " + e.getMessage());
        }
    }

    public void generarReporteIngresosMensual() {
        try {
            LocalDate hoy = LocalDate.now();
            byte[] pdfBytes = reporteIngresosService.generarReporteIngresosMensual(hoy.getYear(), hoy.getMonthValue());
            descargarPDF(pdfBytes, "reporte_ingresos_mensual_" + hoy.getYear() + "_" + hoy.getMonthValue() + ".pdf");
        } catch (JRException e) {
            mostrarMensajeError("Error al generar reporte mensual de ingresos: " + e.getMessage());
        }
    }

    public void generarReporteTratamientosMesActual() {
        try {
            byte[] pdfBytes = reporteTratamientosService.generarReporteTratamientosMesActual();
            LocalDate hoy = LocalDate.now();
            descargarPDF(pdfBytes, "reporte_tratamientos_mes_actual_" + hoy.getYear() + "_" + hoy.getMonthValue() + ".pdf");
        } catch (JRException e) {
            mostrarMensajeError("Error al generar reporte de tratamientos del mes actual: " + e.getMessage());
        }
    }

    public void generarReportePacientesMesActual() {
        try {
            byte[] pdfBytes = reportePacientesService.generarReporteNuevosPacientesMesActual();
            LocalDate hoy = LocalDate.now();
            descargarPDF(pdfBytes, "reporte_nuevos_pacientes_mes_actual_" + hoy.getYear() + "_" + hoy.getMonthValue() + ".pdf");
        } catch (JRException e) {
            mostrarMensajeError("Error al generar reporte de nuevos pacientes del mes actual: " + e.getMessage());
        }
    }

    /**
     * Establece fechas para el mes actual
     */
    public void establecerMesActual() {
        LocalDate hoy = LocalDate.now();
        LocalDate inicioMes = hoy.withDayOfMonth(1);
        LocalDate finMes = hoy.withDayOfMonth(hoy.lengthOfMonth());

        fechaInicioCitas = inicioMes;
        fechaFinCitas = finMes;
        fechaInicioIngresos = inicioMes;
        fechaFinIngresos = finMes;
        fechaInicioTratamientos = inicioMes;
        fechaFinTratamientos = finMes;
        fechaInicioPacientes = inicioMes;
        fechaFinPacientes = finMes;
    }

    /**
     * Establece fechas para el mes anterior
     */
    public void establecerMesAnterior() {
        LocalDate hoy = LocalDate.now();
        LocalDate inicioMesAnterior = hoy.minusMonths(1).withDayOfMonth(1);
        LocalDate finMesAnterior = inicioMesAnterior.withDayOfMonth(inicioMesAnterior.lengthOfMonth());

        fechaInicioCitas = inicioMesAnterior;
        fechaFinCitas = finMesAnterior;
        fechaInicioIngresos = inicioMesAnterior;
        fechaFinIngresos = finMesAnterior;
        fechaInicioTratamientos = inicioMesAnterior;
        fechaFinTratamientos = finMesAnterior;
        fechaInicioPacientes = inicioMesAnterior;
        fechaFinPacientes = finMesAnterior;
    }

    /**
     * Establece fechas para los últimos 3 meses
     */
    public void establecerUltimosTresMeses() {
        LocalDate hoy = LocalDate.now();
        LocalDate inicioTresMeses = hoy.minusMonths(3).withDayOfMonth(1);
        LocalDate finTresMeses = hoy.withDayOfMonth(hoy.lengthOfMonth());

        fechaInicioCitas = inicioTresMeses;
        fechaFinCitas = finTresMeses;
        fechaInicioIngresos = inicioTresMeses;
        fechaFinIngresos = finTresMeses;
        fechaInicioTratamientos = inicioTresMeses;
        fechaFinTratamientos = finTresMeses;
        fechaInicioPacientes = inicioTresMeses;
        fechaFinPacientes = finTresMeses;
    }  
  /**
     * Descarga un archivo PDF
     */
    private void descargarPDF(byte[] pdfBytes, String nombreArchivo) {
        try {
            FacesContext facesContext = FacesContext.getCurrentInstance();
            ExternalContext externalContext = facesContext.getExternalContext();

            externalContext.responseReset();
            externalContext.setResponseContentType("application/pdf");
            externalContext.setResponseContentLength(pdfBytes.length);
            externalContext.setResponseHeader("Content-Disposition", 
                "attachment; filename=\"" + nombreArchivo + "\"");

            externalContext.getResponseOutputStream().write(pdfBytes);
            facesContext.responseComplete();

            logger.info("Reporte PDF generado y descargado: " + nombreArchivo);

        } catch (IOException e) {
            logger.severe("Error al descargar PDF: " + e.getMessage());
            mostrarMensajeError("Error al descargar el archivo PDF");
        }
    }

    /**
     * Muestra mensaje de error
     */
    private void mostrarMensajeError(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", mensaje));
    }

    /**
     * Muestra mensaje de éxito
     */
    private void mostrarMensajeExito(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", mensaje));
    }

    // Getters y Setters
    public LocalDate getFechaInicioCitas() { return fechaInicioCitas; }
    public void setFechaInicioCitas(LocalDate fechaInicioCitas) { this.fechaInicioCitas = fechaInicioCitas; }

    public LocalDate getFechaFinCitas() { return fechaFinCitas; }
    public void setFechaFinCitas(LocalDate fechaFinCitas) { this.fechaFinCitas = fechaFinCitas; }

    public Odontologo getOdontologoSeleccionado() { return odontologoSeleccionado; }
    public void setOdontologoSeleccionado(Odontologo odontologoSeleccionado) { this.odontologoSeleccionado = odontologoSeleccionado; }

    public LocalDate getFechaInicioIngresos() { return fechaInicioIngresos; }
    public void setFechaInicioIngresos(LocalDate fechaInicioIngresos) { this.fechaInicioIngresos = fechaInicioIngresos; }

    public LocalDate getFechaFinIngresos() { return fechaFinIngresos; }
    public void setFechaFinIngresos(LocalDate fechaFinIngresos) { this.fechaFinIngresos = fechaFinIngresos; }

    public boolean isSoloFacturasPagadas() { return soloFacturasPagadas; }
    public void setSoloFacturasPagadas(boolean soloFacturasPagadas) { this.soloFacturasPagadas = soloFacturasPagadas; }

    public LocalDate getFechaInicioTratamientos() { return fechaInicioTratamientos; }
    public void setFechaInicioTratamientos(LocalDate fechaInicioTratamientos) { this.fechaInicioTratamientos = fechaInicioTratamientos; }

    public LocalDate getFechaFinTratamientos() { return fechaFinTratamientos; }
    public void setFechaFinTratamientos(LocalDate fechaFinTratamientos) { this.fechaFinTratamientos = fechaFinTratamientos; }

    public int getLimiteTratamientos() { return limiteTratamientos; }
    public void setLimiteTratamientos(int limiteTratamientos) { this.limiteTratamientos = limiteTratamientos; }

    public LocalDate getFechaInicioPacientes() { return fechaInicioPacientes; }
    public void setFechaInicioPacientes(LocalDate fechaInicioPacientes) { this.fechaInicioPacientes = fechaInicioPacientes; }

    public LocalDate getFechaFinPacientes() { return fechaFinPacientes; }
    public void setFechaFinPacientes(LocalDate fechaFinPacientes) { this.fechaFinPacientes = fechaFinPacientes; }

    public List<Odontologo> getOdontologosDisponibles() { return odontologosDisponibles; }
    public void setOdontologosDisponibles(List<Odontologo> odontologosDisponibles) { this.odontologosDisponibles = odontologosDisponibles; }
}