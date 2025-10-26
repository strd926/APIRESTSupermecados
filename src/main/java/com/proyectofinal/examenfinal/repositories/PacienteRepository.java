package com.proyectofinal.examenfinal.repositories;

import com.proyectofinal.examenfinal.models.Paciente;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class PacienteRepository extends BaseRepository<Paciente, Long> {

    @Override
    protected Class<Paciente> entity() {
        return Paciente.class;
    }

    /**
     * Busca un paciente por su DPI
     */
    public Optional<Paciente> findByDpi(String dpi) {
        try {
            TypedQuery<Paciente> query = em.createQuery(
                "SELECT p FROM Paciente p WHERE p.dpi = :dpi", Paciente.class);
            query.setParameter("dpi", dpi);
            return Optional.of(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    /**
     * Verifica si existe un paciente con el DPI dado (excluyendo el ID especificado)
     */
    public boolean existsByDpiAndIdNot(String dpi, Long id) {
        Long count = em.createQuery(
            "SELECT COUNT(p) FROM Paciente p WHERE p.dpi = :dpi AND p.id != :id", Long.class)
            .setParameter("dpi", dpi)
            .setParameter("id", id != null ? id : -1L)
            .getSingleResult();
        return count > 0;
    }

    /**
     * Busca pacientes por nombre (búsqueda parcial)
     */
    public List<Paciente> findByNombreContaining(String nombre) {
        return em.createQuery(
            "SELECT p FROM Paciente p WHERE LOWER(p.nombreCompleto) LIKE LOWER(:nombre) ORDER BY p.nombreCompleto", Paciente.class)
            .setParameter("nombre", "%" + nombre + "%")
            .getResultList();
    }

    /**
     * Busca pacientes por DPI (búsqueda parcial)
     */
    public List<Paciente> findByDpiContaining(String dpi) {
        return em.createQuery(
            "SELECT p FROM Paciente p WHERE p.dpi LIKE :dpi ORDER BY p.nombreCompleto", Paciente.class)
            .setParameter("dpi", "%" + dpi + "%")
            .getResultList();
    }

    /**
     * Obtiene todos los pacientes ordenados por nombre
     */
    public List<Paciente> findAllOrderedByName() {
        return em.createQuery(
            "SELECT p FROM Paciente p ORDER BY p.nombreCompleto", Paciente.class)
            .getResultList();
    }

    /**
     * Obtiene pacientes nuevos en los últimos N días
     */
    public List<Paciente> findPacientesNuevosEnDias(int dias) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -dias);
        Date fechaLimite = cal.getTime();
        
        return em.createQuery(
            "SELECT p FROM Paciente p WHERE p.fechaCreacion >= :fecha ORDER BY p.fechaCreacion DESC", Paciente.class)
            .setParameter("fecha", fechaLimite)
            .getResultList();
    }

    /**
     * Obtiene pacientes nuevos en la última semana
     */
    public List<Paciente> findPacientesNuevosEnSemana() {
        return findPacientesNuevosEnDias(7);
    }

    /**
     * Obtiene pacientes por rango de edad
     */
    public List<Paciente> findByRangoEdad(int edadMinima, int edadMaxima) {
        return em.createQuery(
            "SELECT p FROM Paciente p WHERE p.edad BETWEEN :edadMin AND :edadMax ORDER BY p.edad, p.nombreCompleto", Paciente.class)
            .setParameter("edadMin", edadMinima)
            .setParameter("edadMax", edadMaxima)
            .getResultList();
    }

    /**
     * Obtiene pacientes que tienen alergias registradas
     */
    public List<Paciente> findPacientesConAlergias() {
        return em.createQuery(
            "SELECT p FROM Paciente p WHERE p.alergias IS NOT NULL AND p.alergias != '' ORDER BY p.nombreCompleto", Paciente.class)
            .getResultList();
    }

    /**
     * Obtiene pacientes que tienen condiciones médicas registradas
     */
    public List<Paciente> findPacientesConCondicionesMedicas() {
        return em.createQuery(
            "SELECT p FROM Paciente p WHERE p.condicionesMedicas IS NOT NULL AND p.condicionesMedicas != '' ORDER BY p.nombreCompleto", Paciente.class)
            .getResultList();
    }

    /**
     * Cuenta el total de pacientes
     */
    public long countTotalPacientes() {
        return em.createQuery(
            "SELECT COUNT(p) FROM Paciente p", Long.class)
            .getSingleResult();
    }

    /**
     * Cuenta pacientes nuevos en los últimos N días
     */
    public long countPacientesNuevosEnDias(int dias) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -dias);
        Date fechaLimite = cal.getTime();
        
        return em.createQuery(
            "SELECT COUNT(p) FROM Paciente p WHERE p.fechaCreacion >= :fecha", Long.class)
            .setParameter("fecha", fechaLimite)
            .getSingleResult();
    }

    /**
     * Busca pacientes por múltiples criterios
     */
    public List<Paciente> buscarPorCriterios(String nombre, String dpi, Integer edadMinima, Integer edadMaxima) {
        StringBuilder jpql = new StringBuilder("SELECT p FROM Paciente p WHERE 1=1");
        
        if (nombre != null && !nombre.trim().isEmpty()) {
            jpql.append(" AND LOWER(p.nombreCompleto) LIKE LOWER(:nombre)");
        }
        
        if (dpi != null && !dpi.trim().isEmpty()) {
            jpql.append(" AND p.dpi LIKE :dpi");
        }
        
        if (edadMinima != null) {
            jpql.append(" AND p.edad >= :edadMinima");
        }
        
        if (edadMaxima != null) {
            jpql.append(" AND p.edad <= :edadMaxima");
        }
        
        jpql.append(" ORDER BY p.nombreCompleto");
        
        TypedQuery<Paciente> query = em.createQuery(jpql.toString(), Paciente.class);
        
        if (nombre != null && !nombre.trim().isEmpty()) {
            query.setParameter("nombre", "%" + nombre + "%");
        }
        
        if (dpi != null && !dpi.trim().isEmpty()) {
            query.setParameter("dpi", "%" + dpi + "%");
        }
        
        if (edadMinima != null) {
            query.setParameter("edadMinima", edadMinima);
        }
        
        if (edadMaxima != null) {
            query.setParameter("edadMaxima", edadMaxima);
        }
        
        return query.getResultList();
    }
}