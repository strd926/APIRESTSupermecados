package com.proyectofinal.examenfinal.repositories;

import com.proyectofinal.examenfinal.enums.EstadoFacturacion;
import com.proyectofinal.examenfinal.models.Cita;
import com.proyectofinal.examenfinal.models.Factura;
import com.proyectofinal.examenfinal.models.Paciente;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class FacturaRepository extends BaseRepository<Factura, Long> {

    @Override
    protected Class<Factura> entity() {
        return Factura.class;
    }

    /**
     * Busca una factura por número
     */
    public Optional<Factura> findByNumeroFactura(String numeroFactura) {
        try {
            TypedQuery<Factura> query = em.createQuery(
                "SELECT f FROM Factura f WHERE f.numeroFactura = :numeroFactura", Factura.class);
            query.setParameter("numeroFactura", numeroFactura);
            return Optional.of(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    /**
     * Busca una factura por cita
     */
    public Optional<Factura> findByCita(Cita cita) {
        try {
            TypedQuery<Factura> query = em.createQuery(
                "SELECT f FROM Factura f WHERE f.cita = :cita", Factura.class);
            query.setParameter("cita", cita);
            return Optional.of(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    /**
     * Obtiene todas las facturas ordenadas por fecha
     */
    public List<Factura> findAllOrderedByDate() {
        return em.createQuery(
            "SELECT f FROM Factura f ORDER BY f.fechaCreacion DESC", Factura.class)
            .getResultList();
    }

    /**
     * Obtiene facturas por estado
     */
    public List<Factura> findByEstado(EstadoFacturacion estado) {
        return em.createQuery(
            "SELECT f FROM Factura f WHERE f.estado = :estado ORDER BY f.fechaCreacion DESC", Factura.class)
            .setParameter("estado", estado)
            .getResultList();
    }

    /**
     * Obtiene facturas por paciente
     */
    public List<Factura> findByPaciente(Paciente paciente) {
        return em.createQuery(
            "SELECT f FROM Factura f WHERE f.cita.paciente = :paciente ORDER BY f.fechaCreacion DESC", Factura.class)
            .setParameter("paciente", paciente)
            .getResultList();
    }

    /**
     * Obtiene facturas por rango de fechas
     */
    public List<Factura> findByRangoFechas(Date fechaInicio, Date fechaFin) {
        return em.createQuery(
            "SELECT f FROM Factura f WHERE f.fechaCreacion BETWEEN :fechaInicio AND :fechaFin ORDER BY f.fechaCreacion DESC", Factura.class)
            .setParameter("fechaInicio", fechaInicio)
            .setParameter("fechaFin", fechaFin)
            .getResultList();
    }

    /**
     * Obtiene facturas pendientes
     */
    public List<Factura> findFacturasPendientes() {
        return findByEstado(EstadoFacturacion.PENDIENTE);
    }

    /**
     * Obtiene facturas vencidas
     */
    public List<Factura> findFacturasVencidas() {
        Date hoy = new Date();
        return em.createQuery(
            "SELECT f FROM Factura f WHERE f.fechaVencimiento < :hoy AND f.estado != :estadoPagado ORDER BY f.fechaVencimiento", Factura.class)
            .setParameter("hoy", hoy)
            .setParameter("estadoPagado", EstadoFacturacion.PAGADO)
            .getResultList();
    }

    /**
     * Calcula ingresos por período
     */
    public BigDecimal calcularIngresosPorPeriodo(Date fechaInicio, Date fechaFin) {
        BigDecimal resultado = em.createQuery(
            "SELECT COALESCE(SUM(f.montoPagado), 0) FROM Factura f WHERE f.fechaCreacion BETWEEN :fechaInicio AND :fechaFin", BigDecimal.class)
            .setParameter("fechaInicio", fechaInicio)
            .setParameter("fechaFin", fechaFin)
            .getSingleResult();
        
        return resultado != null ? resultado : BigDecimal.ZERO;
    }

    /**
     * Calcula ingresos del mes actual
     */
    public BigDecimal calcularIngresosDelMes() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date inicioMes = cal.getTime();
        
        cal.add(Calendar.MONTH, 1);
        cal.add(Calendar.DAY_OF_MONTH, -1);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        Date finMes = cal.getTime();
        
        return calcularIngresosPorPeriodo(inicioMes, finMes);
    }

    /**
     * Cuenta facturas por estado
     */
    public long countByEstado(EstadoFacturacion estado) {
        return em.createQuery(
            "SELECT COUNT(f) FROM Factura f WHERE f.estado = :estado", Long.class)
            .setParameter("estado", estado)
            .getSingleResult();
    }

    /**
     * Obtiene estadísticas de facturación
     */
    public Object[] getEstadisticasFacturacion() {
        return em.createQuery(
            "SELECT COUNT(f), COALESCE(SUM(f.total), 0), COALESCE(SUM(f.montoPagado), 0), COALESCE(SUM(f.saldoPendiente), 0) FROM Factura f", Object[].class)
            .getSingleResult();
    }

    /**
     * Busca facturas por múltiples criterios
     */
    public List<Factura> buscarPorCriterios(Paciente paciente, EstadoFacturacion estado, 
                                          Date fechaInicio, Date fechaFin, String numeroFactura) {
        StringBuilder jpql = new StringBuilder("SELECT f FROM Factura f WHERE 1=1");
        
        if (paciente != null) {
            jpql.append(" AND f.cita.paciente = :paciente");
        }
        
        if (estado != null) {
            jpql.append(" AND f.estado = :estado");
        }
        
        if (fechaInicio != null) {
            jpql.append(" AND f.fechaCreacion >= :fechaInicio");
        }
        
        if (fechaFin != null) {
            jpql.append(" AND f.fechaCreacion <= :fechaFin");
        }
        
        if (numeroFactura != null && !numeroFactura.trim().isEmpty()) {
            jpql.append(" AND LOWER(f.numeroFactura) LIKE LOWER(:numeroFactura)");
        }
        
        jpql.append(" ORDER BY f.fechaCreacion DESC");
        
        TypedQuery<Factura> query = em.createQuery(jpql.toString(), Factura.class);
        
        if (paciente != null) {
            query.setParameter("paciente", paciente);
        }
        
        if (estado != null) {
            query.setParameter("estado", estado);
        }
        
        if (fechaInicio != null) {
            query.setParameter("fechaInicio", fechaInicio);
        }
        
        if (fechaFin != null) {
            query.setParameter("fechaFin", fechaFin);
        }
        
        if (numeroFactura != null && !numeroFactura.trim().isEmpty()) {
            query.setParameter("numeroFactura", "%" + numeroFactura + "%");
        }
        
        return query.getResultList();
    }
}