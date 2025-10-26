package com.proyectofinal.examenfinal.repositories;

import com.proyectofinal.examenfinal.models.EspecialidadOdontologica;
import com.proyectofinal.examenfinal.models.Odontologo;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class OdontologoRepository extends BaseRepository<Odontologo, Long> {

    @Override
    protected Class<Odontologo> entity() {
        return Odontologo.class;
    }

    /**
     * Busca un odontólogo por su número de licencia
     */
    public Optional<Odontologo> findByNumeroLicencia(String numeroLicencia) {
        try {
            TypedQuery<Odontologo> query = em.createQuery(
                "SELECT o FROM Odontologo o WHERE o.numeroLicencia = :numeroLicencia", Odontologo.class);
            query.setParameter("numeroLicencia", numeroLicencia);
            return Optional.of(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    /**
     * Verifica si existe un odontólogo con el número de licencia dado (excluyendo el ID especificado)
     */
    public boolean existsByNumeroLicenciaAndIdNot(String numeroLicencia, Long id) {
        Long count = em.createQuery(
            "SELECT COUNT(o) FROM Odontologo o WHERE o.numeroLicencia = :numeroLicencia AND o.id != :id", Long.class)
            .setParameter("numeroLicencia", numeroLicencia)
            .setParameter("id", id != null ? id : -1L)
            .getSingleResult();
        return count > 0;
    }

    /**
     * Obtiene todos los odontólogos activos
     */
    public List<Odontologo> findAllActive() {
        return em.createQuery(
            "SELECT o FROM Odontologo o WHERE o.activo = true ORDER BY o.nombreCompleto", Odontologo.class)
            .getResultList();
    }

    /**
     * Obtiene todos los odontólogos ordenados por estado (activos primero)
     */
    public List<Odontologo> findAllOrderedByStatus() {
        return em.createQuery(
            "SELECT o FROM Odontologo o ORDER BY o.activo DESC, o.nombreCompleto", Odontologo.class)
            .getResultList();
    }

    /**
     * Busca odontólogos por nombre (búsqueda parcial)
     */
    public List<Odontologo> findByNombreContaining(String nombre) {
        return em.createQuery(
            "SELECT o FROM Odontologo o WHERE LOWER(o.nombreCompleto) LIKE LOWER(:nombre) ORDER BY o.activo DESC, o.nombreCompleto", Odontologo.class)
            .setParameter("nombre", "%" + nombre + "%")
            .getResultList();
    }

    /**
     * Obtiene odontólogos por especialidad
     */
    public List<Odontologo> findByEspecialidad(EspecialidadOdontologica especialidad) {
        return em.createQuery(
            "SELECT DISTINCT o FROM Odontologo o JOIN o.especialidades e WHERE e = :especialidad AND o.activo = true ORDER BY o.nombreCompleto", Odontologo.class)
            .setParameter("especialidad", especialidad)
            .getResultList();
    }

    /**
     * Obtiene odontólogos que tienen especialidades asignadas
     */
    public List<Odontologo> findOdontologosConEspecialidades() {
        return em.createQuery(
            "SELECT DISTINCT o FROM Odontologo o WHERE SIZE(o.especialidades) > 0 AND o.activo = true ORDER BY o.nombreCompleto", Odontologo.class)
            .getResultList();
    }

    /**
     * Obtiene odontólogos disponibles en un horario específico
     */
    public List<Odontologo> findDisponiblesEnHorario(LocalTime horaInicio, LocalTime horaFin) {
        return em.createQuery(
            "SELECT o FROM Odontologo o WHERE o.activo = true " +
            "AND o.horaInicioJornada IS NOT NULL AND o.horaFinJornada IS NOT NULL " +
            "AND o.horaInicioJornada <= :horaInicio AND o.horaFinJornada >= :horaFin " +
            "ORDER BY o.nombreCompleto", Odontologo.class)
            .setParameter("horaInicio", horaInicio)
            .setParameter("horaFin", horaFin)
            .getResultList();
    }

    /**
     * Obtiene odontólogos que trabajan en un día específico
     */
    public List<Odontologo> findByDiaLaboral(String dia) {
        return em.createQuery(
            "SELECT o FROM Odontologo o WHERE o.activo = true " +
            "AND o.diasLaborales LIKE :dia ORDER BY o.nombreCompleto", Odontologo.class)
            .setParameter("dia", "%" + dia.toUpperCase() + "%")
            .getResultList();
    }

    /**
     * Cuenta el total de odontólogos
     */
    public long countTotal() {
        return em.createQuery(
            "SELECT COUNT(o) FROM Odontologo o", Long.class)
            .getSingleResult();
    }

    /**
     * Cuenta odontólogos activos
     */
    public long countActivos() {
        return em.createQuery(
            "SELECT COUNT(o) FROM Odontologo o WHERE o.activo = true", Long.class)
            .getSingleResult();
    }

    /**
     * Cuenta odontólogos por especialidad
     */
    public long countByEspecialidad(EspecialidadOdontologica especialidad) {
        return em.createQuery(
            "SELECT COUNT(DISTINCT o) FROM Odontologo o JOIN o.especialidades e WHERE e = :especialidad AND o.activo = true", Long.class)
            .setParameter("especialidad", especialidad)
            .getSingleResult();
    }

    /**
     * Obtiene odontólogos con horario completo configurado
     */
    public List<Odontologo> findConHorarioCompleto() {
        return em.createQuery(
            "SELECT o FROM Odontologo o WHERE o.activo = true " +
            "AND o.horaInicioJornada IS NOT NULL AND o.horaFinJornada IS NOT NULL " +
            "ORDER BY o.nombreCompleto", Odontologo.class)
            .getResultList();
    }

    /**
     * Busca odontólogos por múltiples criterios
     */
    public List<Odontologo> buscarPorCriterios(String nombre, EspecialidadOdontologica especialidad, Boolean activo) {
        StringBuilder jpql = new StringBuilder("SELECT DISTINCT o FROM Odontologo o");
        
        if (especialidad != null) {
            jpql.append(" JOIN o.especialidades e");
        }
        
        jpql.append(" WHERE 1=1");
        
        if (nombre != null && !nombre.trim().isEmpty()) {
            jpql.append(" AND LOWER(o.nombreCompleto) LIKE LOWER(:nombre)");
        }
        
        if (especialidad != null) {
            jpql.append(" AND e = :especialidad");
        }
        
        if (activo != null) {
            jpql.append(" AND o.activo = :activo");
        }
        
        jpql.append(" ORDER BY o.activo DESC, o.nombreCompleto");
        
        TypedQuery<Odontologo> query = em.createQuery(jpql.toString(), Odontologo.class);
        
        if (nombre != null && !nombre.trim().isEmpty()) {
            query.setParameter("nombre", "%" + nombre + "%");
        }
        
        if (especialidad != null) {
            query.setParameter("especialidad", especialidad);
        }
        
        if (activo != null) {
            query.setParameter("activo", activo);
        }
        
        return query.getResultList();
    }

    /**
     * Obtiene estadísticas de disponibilidad por día
     */
    public List<Object[]> getEstadisticasPorDia() {
        return em.createQuery(
            "SELECT " +
            "CASE " +
            "WHEN o.diasLaborales LIKE '%LUNES%' THEN 'LUNES' " +
            "WHEN o.diasLaborales LIKE '%MARTES%' THEN 'MARTES' " +
            "WHEN o.diasLaborales LIKE '%MIERCOLES%' THEN 'MIERCOLES' " +
            "WHEN o.diasLaborales LIKE '%JUEVES%' THEN 'JUEVES' " +
            "WHEN o.diasLaborales LIKE '%VIERNES%' THEN 'VIERNES' " +
            "WHEN o.diasLaborales LIKE '%SABADO%' THEN 'SABADO' " +
            "WHEN o.diasLaborales LIKE '%DOMINGO%' THEN 'DOMINGO' " +
            "END as dia, COUNT(o) as cantidad " +
            "FROM Odontologo o WHERE o.activo = true AND o.diasLaborales IS NOT NULL " +
            "GROUP BY dia ORDER BY cantidad DESC", Object[].class)
            .getResultList();
    }
}