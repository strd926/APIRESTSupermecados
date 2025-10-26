package com.proyectofinal.examenfinal.repositories;

import com.proyectofinal.examenfinal.models.EspecialidadOdontologica;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class EspecialidadOdontologicaRepository extends BaseRepository<EspecialidadOdontologica, Long> {

    @Override
    protected Class<EspecialidadOdontologica> entity() {
        return EspecialidadOdontologica.class;
    }

    /**
     * Obtiene todas las especialidades activas
     */
    public List<EspecialidadOdontologica> findAllActive() {
        return em.createQuery(
            "SELECT e FROM EspecialidadOdontologica e WHERE e.activo = true ORDER BY e.nombre", EspecialidadOdontologica.class)
            .getResultList();
    }

    /**
     * Obtiene todas las especialidades ordenadas por estado (activas primero)
     */
    public List<EspecialidadOdontologica> findAllOrderedByStatus() {
        return em.createQuery(
            "SELECT e FROM EspecialidadOdontologica e ORDER BY e.activo DESC, e.nombre", EspecialidadOdontologica.class)
            .getResultList();
    }

    /**
     * Busca especialidades por nombre
     */
    public List<EspecialidadOdontologica> findByNombreContaining(String nombre) {
        return em.createQuery(
            "SELECT e FROM EspecialidadOdontologica e WHERE LOWER(e.nombre) LIKE LOWER(:nombre) ORDER BY e.activo DESC, e.nombre", EspecialidadOdontologica.class)
            .setParameter("nombre", "%" + nombre + "%")
            .getResultList();
    }

    /**
     * Verifica si existe una especialidad con el nombre dado (excluyendo el ID especificado)
     */
    public boolean existsByNombreAndIdNot(String nombre, Long id) {
        Long count = em.createQuery(
            "SELECT COUNT(e) FROM EspecialidadOdontologica e WHERE LOWER(e.nombre) = LOWER(:nombre) AND e.id != :id", Long.class)
            .setParameter("nombre", nombre)
            .setParameter("id", id != null ? id : -1L)
            .getSingleResult();
        return count > 0;
    }

    /**
     * Cuenta especialidades activas
     */
    public long countActivas() {
        return em.createQuery(
            "SELECT COUNT(e) FROM EspecialidadOdontologica e WHERE e.activo = true", Long.class)
            .getSingleResult();
    }
}