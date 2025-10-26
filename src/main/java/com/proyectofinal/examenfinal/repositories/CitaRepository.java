package com.proyectofinal.examenfinal.repositories;

import com.proyectofinal.examenfinal.enums.EstadoCita;
import com.proyectofinal.examenfinal.models.Cita;
import com.proyectofinal.examenfinal.models.Odontologo;
import com.proyectofinal.examenfinal.models.Paciente;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class CitaRepository extends BaseRepository<Cita, Long> {

    @Override
    protected Class<Cita> entity() {
        return Cita.class;
    }

    /**
     * Obtiene todas las citas ordenadas por fecha
     */
    public List<Cita> findAllOrderedByDate() {
        return em.createQuery(
            "SELECT c FROM Cita c ORDER BY c.fechaHora DESC", Cita.class)
            .getResultList();
    }

    /**
     * Obtiene citas por fecha específica
     */
    public List<Cita> findByFecha(LocalDate fecha) {
        LocalDateTime inicioDay = fecha.atStartOfDay();
        LocalDateTime finDay = fecha.atTime(23, 59, 59);
        
        return em.createQuery(
            "SELECT c FROM Cita c WHERE c.fechaHora BETWEEN :inicio AND :fin ORDER BY c.fechaHora", Cita.class)
            .setParameter("inicio", inicioDay)
            .setParameter("fin", finDay)
            .getResultList();
    }

    /**
     * Obtiene citas por rango de fechas
     */
    public List<Cita> findByRangoFechas(LocalDate fechaInicio, LocalDate fechaFin) {
        LocalDateTime inicio = fechaInicio.atStartOfDay();
        LocalDateTime fin = fechaFin.atTime(23, 59, 59);
        
        return em.createQuery(
            "SELECT c FROM Cita c WHERE c.fechaHora BETWEEN :inicio AND :fin ORDER BY c.fechaHora", Cita.class)
            .setParameter("inicio", inicio)
            .setParameter("fin", fin)
            .getResultList();
    }

    /**
     * Obtiene citas por odontólogo
     */
    public List<Cita> findByOdontologo(Odontologo odontologo) {
        return em.createQuery(
            "SELECT c FROM Cita c WHERE c.odontologo = :odontologo ORDER BY c.fechaHora DESC", Cita.class)
            .setParameter("odontologo", odontologo)
            .getResultList();
    }

    /**
     * Obtiene citas por paciente
     */
    public List<Cita> findByPaciente(Paciente paciente) {
        return em.createQuery(
            "SELECT c FROM Cita c WHERE c.paciente = :paciente ORDER BY c.fechaHora DESC", Cita.class)
            .setParameter("paciente", paciente)
            .getResultList();
    }

    /**
     * Obtiene citas por estado
     */
    public List<Cita> findByEstado(EstadoCita estado) {
        return em.createQuery(
            "SELECT c FROM Cita c WHERE c.estado = :estado ORDER BY c.fechaHora", Cita.class)
            .setParameter("estado", estado)
            .getResultList();
    }

    /**
     * Obtiene citas del día actual
     */
    public List<Cita> findCitasDelDia() {
        return findByFecha(LocalDate.now());
    }

    /**
     * Obtiene citas pendientes del día
     */
    public List<Cita> findCitasPendientesDelDia() {
        LocalDate hoy = LocalDate.now();
        LocalDateTime inicioDay = hoy.atStartOfDay();
        LocalDateTime finDay = hoy.atTime(23, 59, 59);
        
        return em.createQuery(
            "SELECT c FROM Cita c WHERE c.fechaHora BETWEEN :inicio AND :fin AND c.estado IN :estados ORDER BY c.fechaHora", Cita.class)
            .setParameter("inicio", inicioDay)
            .setParameter("fin", finDay)
            .setParameter("estados", List.of(EstadoCita.PENDIENTE, EstadoCita.CONFIRMADA))
            .getResultList();
    }

    /**
     * Verifica si existe conflicto de horario para un odontólogo
     */
    public boolean existeConflictoHorario(Odontologo odontologo, LocalDateTime fechaHora, Integer duracionMinutos, Long citaIdExcluir) {
        LocalDateTime inicioNuevo = fechaHora;
        LocalDateTime finNuevo = fechaHora.plusMinutes(duracionMinutos);
        
        StringBuilder jpql = new StringBuilder(
            "SELECT COUNT(c) FROM Cita c WHERE c.odontologo = :odontologo " +
            "AND c.estado NOT IN :estadosExcluidos " +
            "AND c.fechaHora < :finNuevo AND c.fechaHora >= :inicioNuevo"
        );
        
        if (citaIdExcluir != null) {
            jpql.append(" AND c.id != :citaIdExcluir");
        }
        
        TypedQuery<Long> query = em.createQuery(jpql.toString(), Long.class)
            .setParameter("odontologo", odontologo)
            .setParameter("inicioNuevo", inicioNuevo)
            .setParameter("finNuevo", finNuevo)
            .setParameter("estadosExcluidos", List.of(EstadoCita.CANCELADA));
        
        if (citaIdExcluir != null) {
            query.setParameter("citaIdExcluir", citaIdExcluir);
        }
        
        return query.getSingleResult() > 0;
    }

    /**
     * Obtiene citas por odontólogo y fecha
     */
    public List<Cita> findByOdontologoAndFecha(Odontologo odontologo, LocalDate fecha) {
        LocalDateTime inicioDay = fecha.atStartOfDay();
        LocalDateTime finDay = fecha.atTime(23, 59, 59);
        
        return em.createQuery(
            "SELECT c FROM Cita c WHERE c.odontologo = :odontologo AND c.fechaHora BETWEEN :inicio AND :fin ORDER BY c.fechaHora", Cita.class)
            .setParameter("odontologo", odontologo)
            .setParameter("inicio", inicioDay)
            .setParameter("fin", finDay)
            .getResultList();
    }

    /**
     * Cuenta citas por estado
     */
    public long countByEstado(EstadoCita estado) {
        return em.createQuery(
            "SELECT COUNT(c) FROM Cita c WHERE c.estado = :estado", Long.class)
            .setParameter("estado", estado)
            .getSingleResult();
    }

    /**
     * Cuenta citas del día por estado
     */
    public long countCitasDelDiaPorEstado(EstadoCita estado) {
        LocalDate hoy = LocalDate.now();
        LocalDateTime inicioDay = hoy.atStartOfDay();
        LocalDateTime finDay = hoy.atTime(23, 59, 59);
        
        return em.createQuery(
            "SELECT COUNT(c) FROM Cita c WHERE c.fechaHora BETWEEN :inicio AND :fin AND c.estado = :estado", Long.class)
            .setParameter("inicio", inicioDay)
            .setParameter("fin", finDay)
            .setParameter("estado", estado)
            .getSingleResult();
    }

    /**
     * Obtiene citas próximas (siguientes 7 días)
     */
    public List<Cita> findCitasProximas() {
        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime enUnaSemana = ahora.plusDays(7);
        
        return em.createQuery(
            "SELECT c FROM Cita c WHERE c.fechaHora BETWEEN :ahora AND :enUnaSemana " +
            "AND c.estado IN :estados ORDER BY c.fechaHora", Cita.class)
            .setParameter("ahora", ahora)
            .setParameter("enUnaSemana", enUnaSemana)
            .setParameter("estados", List.of(EstadoCita.PENDIENTE, EstadoCita.CONFIRMADA))
            .getResultList();
    }

    /**
     * Busca citas por múltiples criterios
     */
    public List<Cita> buscarPorCriterios(Paciente paciente, Odontologo odontologo, EstadoCita estado, 
                                        LocalDate fechaInicio, LocalDate fechaFin) {
        StringBuilder jpql = new StringBuilder("SELECT c FROM Cita c WHERE 1=1");
        
        if (paciente != null) {
            jpql.append(" AND c.paciente = :paciente");
        }
        
        if (odontologo != null) {
            jpql.append(" AND c.odontologo = :odontologo");
        }
        
        if (estado != null) {
            jpql.append(" AND c.estado = :estado");
        }
        
        if (fechaInicio != null) {
            jpql.append(" AND c.fechaHora >= :fechaInicio");
        }
        
        if (fechaFin != null) {
            jpql.append(" AND c.fechaHora <= :fechaFin");
        }
        
        jpql.append(" ORDER BY c.fechaHora DESC");
        
        TypedQuery<Cita> query = em.createQuery(jpql.toString(), Cita.class);
        
        if (paciente != null) {
            query.setParameter("paciente", paciente);
        }
        
        if (odontologo != null) {
            query.setParameter("odontologo", odontologo);
        }
        
        if (estado != null) {
            query.setParameter("estado", estado);
        }
        
        if (fechaInicio != null) {
            query.setParameter("fechaInicio", fechaInicio.atStartOfDay());
        }
        
        if (fechaFin != null) {
            query.setParameter("fechaFin", fechaFin.atTime(23, 59, 59));
        }
        
        return query.getResultList();
    }

    /**
     * Obtiene estadísticas de citas por estado
     */
    public List<Object[]> getEstadisticasPorEstado() {
        return em.createQuery(
            "SELECT c.estado, COUNT(c) FROM Cita c GROUP BY c.estado ORDER BY COUNT(c) DESC", Object[].class)
            .getResultList();
    }

    /**
     * Obtiene estadísticas de citas por odontólogo
     */
    public List<Object[]> getEstadisticasPorOdontologo() {
        return em.createQuery(
            "SELECT c.odontologo.nombreCompleto, COUNT(c) FROM Cita c GROUP BY c.odontologo.nombreCompleto ORDER BY COUNT(c) DESC", Object[].class)
            .getResultList();
    }
}