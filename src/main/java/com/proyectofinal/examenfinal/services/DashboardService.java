package com.proyectofinal.examenfinal.services;

import com.proyectofinal.examenfinal.enums.EstadoCita;
import com.proyectofinal.examenfinal.enums.EstadoFacturacion;
import com.proyectofinal.examenfinal.repositories.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Servicio para calcular métricas del dashboard administrativo
 */
@ApplicationScoped
public class DashboardService {

    @Inject
    private EntityManager entityManager;
    
    @Inject
    private PacienteRepository pacienteRepository;
    
    @Inject
    private CitaRepository citaRepository;
    
    @Inject
    private FacturaRepository facturaRepository;
    
    @Inject
    private OdontologoRepository odontologoRepository;
    
    @Inject
    private TratamientoOdontologicoRepository tratamientoRepository;

    /**
     * Obtiene las métricas principales para las tarjetas del dashboard
     */
    public Map<String, Object> obtenerMetricasPrincipales() {
        Map<String, Object> metricas = new HashMap<>();
        
        // Total de pacientes
        Long totalPacientes = (long) pacienteRepository.findAll().size();
        metricas.put("totalPacientes", totalPacientes);
        
        // Pacientes nuevos este mes
        LocalDate inicioMes = LocalDate.now().withDayOfMonth(1);
        LocalDateTime inicioMesDateTime = inicioMes.atStartOfDay();
        Long pacientesNuevos = contarPacientesNuevos(inicioMesDateTime, LocalDateTime.now());
        metricas.put("pacientesNuevos", pacientesNuevos);
        
        // Citas de hoy
        LocalDate hoy = LocalDate.now();
        Long citasHoy = contarCitasPorFecha(hoy);
        metricas.put("citasHoy", citasHoy);
        
        // Citas pendientes
        Long citasPendientes = contarCitasPorEstado(EstadoCita.PENDIENTE);
        metricas.put("citasPendientes", citasPendientes);
        
        // Ingresos del mes
        BigDecimal ingresosMes = calcularIngresosPorPeriodo(inicioMesDateTime, LocalDateTime.now());
        metricas.put("ingresosMes", ingresosMes);
        
        // Facturas pendientes
        Long facturasPendientes = contarFacturasPorEstado(EstadoFacturacion.PENDIENTE);
        metricas.put("facturasPendientes", facturasPendientes);
        
        // Total de odontólogos activos
        Long odontologosActivos = (long) odontologoRepository.findAll().size();
        metricas.put("odontologosActivos", odontologosActivos);
        
        // Tratamientos disponibles
        Long tratamientosDisponibles = (long) tratamientoRepository.findAll().size();
        metricas.put("tratamientosDisponibles", tratamientosDisponibles);
        
        return metricas;
    }

    /**
     * Obtiene datos para gráfica de evolución de citas por semana
     */
    public List<Map<String, Object>> obtenerEvolucionCitasSemanal() {
        List<Map<String, Object>> datos = new ArrayList<>();
        LocalDate fechaInicio = LocalDate.now().minusWeeks(12); // Últimas 12 semanas
        
        for (int i = 0; i < 12; i++) {
            LocalDate inicioSemana = fechaInicio.plusWeeks(i);
            LocalDate finSemana = inicioSemana.plusDays(6);
            
            Long citasSemana = contarCitasPorRango(inicioSemana, finSemana);
            
            Map<String, Object> punto = new HashMap<>();
            punto.put("semana", "Sem " + (i + 1));
            punto.put("fecha", inicioSemana.toString());
            punto.put("citas", citasSemana);
            datos.add(punto);
        }
        
        return datos;
    }

    /**
     * Obtiene datos para gráfica de ingresos mensuales
     */
    public List<Map<String, Object>> obtenerIngresosMensuales() {
        List<Map<String, Object>> datos = new ArrayList<>();
        LocalDate fechaInicio = LocalDate.now().minusMonths(6).withDayOfMonth(1);
        
        for (int i = 0; i < 6; i++) {
            LocalDate inicioMes = fechaInicio.plusMonths(i);
            LocalDate finMes = inicioMes.withDayOfMonth(inicioMes.lengthOfMonth());
            
            BigDecimal ingresosMes = calcularIngresosPorPeriodo(
                inicioMes.atStartOfDay(), 
                finMes.atTime(23, 59, 59)
            );
            
            Map<String, Object> punto = new HashMap<>();
            punto.put("mes", inicioMes.getMonth().name());
            punto.put("fecha", inicioMes.toString());
            punto.put("ingresos", ingresosMes);
            datos.add(punto);
        }
        
        return datos;
    }

    /**
     * Obtiene datos para gráfica de tratamientos más frecuentes
     */
    public List<Map<String, Object>> obtenerTratamientosFrecuentes() {
        String jpql = """
            SELECT t.nombre, COUNT(c.id) as cantidad
            FROM Cita c 
            JOIN c.tratamiento t 
            WHERE c.estado IN (:estados)
            GROUP BY t.id, t.nombre 
            ORDER BY COUNT(c.id) DESC
            """;
        
        Query query = entityManager.createQuery(jpql);
        query.setParameter("estados", Arrays.asList(EstadoCita.ATENDIDA, EstadoCita.COMPLETADA));
        query.setMaxResults(10);
        
        List<Object[]> resultados = query.getResultList();
        List<Map<String, Object>> datos = new ArrayList<>();
        
        for (Object[] resultado : resultados) {
            Map<String, Object> item = new HashMap<>();
            item.put("tratamiento", resultado[0]);
            item.put("cantidad", resultado[1]);
            datos.add(item);
        }
        
        return datos;
    }

    /**
     * Obtiene datos para gráfica de actividad por odontólogo
     */
    public List<Map<String, Object>> obtenerActividadPorOdontologo() {
        String jpql = """
            SELECT o.nombreCompleto, COUNT(c.id) as citas
            FROM Cita c 
            JOIN c.odontologo o 
            WHERE c.fechaHora >= :fechaInicio
            AND c.estado IN (:estados)
            GROUP BY o.id, o.nombreCompleto 
            ORDER BY COUNT(c.id) DESC
            """;
        
        Query query = entityManager.createQuery(jpql);
        query.setParameter("fechaInicio", LocalDateTime.now().minusMonths(1));
        query.setParameter("estados", Arrays.asList(EstadoCita.ATENDIDA, EstadoCita.COMPLETADA));
        
        List<Object[]> resultados = query.getResultList();
        List<Map<String, Object>> datos = new ArrayList<>();
        
        for (Object[] resultado : resultados) {
            Map<String, Object> item = new HashMap<>();
            item.put("odontologo", resultado[0]);
            item.put("citas", resultado[1]);
            datos.add(item);
        }
        
        return datos;
    }

    /**
     * Obtiene datos para gráfica de nuevos pacientes por mes
     */
    public List<Map<String, Object>> obtenerTendenciaPacientesNuevos() {
        List<Map<String, Object>> datos = new ArrayList<>();
        LocalDate fechaInicio = LocalDate.now().minusMonths(12).withDayOfMonth(1);
        
        for (int i = 0; i < 12; i++) {
            LocalDate inicioMes = fechaInicio.plusMonths(i);
            LocalDate finMes = inicioMes.withDayOfMonth(inicioMes.lengthOfMonth());
            
            Long pacientesNuevos = contarPacientesNuevos(
                inicioMes.atStartOfDay(), 
                finMes.atTime(23, 59, 59)
            );
            
            Map<String, Object> punto = new HashMap<>();
            punto.put("mes", inicioMes.getMonth().name().substring(0, 3));
            punto.put("fecha", inicioMes.toString());
            punto.put("pacientes", pacientesNuevos);
            datos.add(punto);
        }
        
        return datos;
    }

    /**
     * Obtiene estadísticas de estados de citas
     */
    public Map<String, Long> obtenerEstadisticasEstadosCitas() {
        Map<String, Long> estadisticas = new HashMap<>();
        
        for (EstadoCita estado : EstadoCita.values()) {
            Long cantidad = contarCitasPorEstado(estado);
            estadisticas.put(estado.name(), cantidad);
        }
        
        return estadisticas;
    }

    /**
     * Obtiene estadísticas de estados de facturas
     */
    public Map<String, Long> obtenerEstadisticasEstadosFacturas() {
        Map<String, Long> estadisticas = new HashMap<>();
        
        for (EstadoFacturacion estado : EstadoFacturacion.values()) {
            Long cantidad = contarFacturasPorEstado(estado);
            estadisticas.put(estado.name(), cantidad);
        }
        
        return estadisticas;
    }

    // Métodos auxiliares privados

    private Long contarPacientesNuevos(LocalDateTime inicio, LocalDateTime fin) {
        String jpql = "SELECT COUNT(p) FROM Paciente p WHERE p.fechaCreacion BETWEEN :inicio AND :fin";
        Query query = entityManager.createQuery(jpql);
        query.setParameter("inicio", java.sql.Timestamp.valueOf(inicio));
        query.setParameter("fin", java.sql.Timestamp.valueOf(fin));
        return (Long) query.getSingleResult();
    }

    private Long contarCitasPorFecha(LocalDate fecha) {
        String jpql = "SELECT COUNT(c) FROM Cita c WHERE DATE(c.fechaHora) = :fecha";
        Query query = entityManager.createQuery(jpql);
        query.setParameter("fecha", fecha);
        return (Long) query.getSingleResult();
    }

    private Long contarCitasPorRango(LocalDate inicio, LocalDate fin) {
        String jpql = "SELECT COUNT(c) FROM Cita c WHERE DATE(c.fechaHora) BETWEEN :inicio AND :fin";
        Query query = entityManager.createQuery(jpql);
        query.setParameter("inicio", inicio);
        query.setParameter("fin", fin);
        return (Long) query.getSingleResult();
    }

    private Long contarCitasPorEstado(EstadoCita estado) {
        String jpql = "SELECT COUNT(c) FROM Cita c WHERE c.estado = :estado";
        Query query = entityManager.createQuery(jpql);
        query.setParameter("estado", estado);
        return (Long) query.getSingleResult();
    }

    private Long contarFacturasPorEstado(EstadoFacturacion estado) {
        String jpql = "SELECT COUNT(f) FROM Factura f WHERE f.estado = :estado";
        Query query = entityManager.createQuery(jpql);
        query.setParameter("estado", estado);
        return (Long) query.getSingleResult();
    }

    private BigDecimal calcularIngresosPorPeriodo(LocalDateTime inicio, LocalDateTime fin) {
        String jpql = """
            SELECT COALESCE(SUM(f.montoPagado), 0) 
            FROM Factura f 
            WHERE f.fechaCreacion BETWEEN :inicio AND :fin
            """;
        Query query = entityManager.createQuery(jpql);
        query.setParameter("inicio", java.sql.Timestamp.valueOf(inicio));
        query.setParameter("fin", java.sql.Timestamp.valueOf(fin));
        
        BigDecimal resultado = (BigDecimal) query.getSingleResult();
        return resultado != null ? resultado : BigDecimal.ZERO;
    }
}