package com.proyectofinal.examenfinal.repositories;

import com.proyectofinal.examenfinal.models.EspecialidadOdontologica;
import com.proyectofinal.examenfinal.models.TratamientoOdontologico;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.TypedQuery;

import java.math.BigDecimal;
import java.util.List;

@ApplicationScoped
public class TratamientoOdontologicoRepository extends BaseRepository<TratamientoOdontologico, Long> {

    @Override
    protected Class<TratamientoOdontologico> entity() {
        return TratamientoOdontologico.class;
    }

    /**
     * Obtiene todos los tratamientos activos
     */
    public List<TratamientoOdontologico> findAllActive() {
        return em.createQuery(
            "SELECT t FROM TratamientoOdontologico t WHERE t.activo = true ORDER BY t.nombre", TratamientoOdontologico.class)
            .getResultList();
    }

    /**
     * Obtiene todos los tratamientos ordenados por estado (activos primero)
     */
    public List<TratamientoOdontologico> findAllOrderedByStatus() {
        return em.createQuery(
            "SELECT t FROM TratamientoOdontologico t ORDER BY t.activo DESC, t.nombre", TratamientoOdontologico.class)
            .getResultList();
    }

    /**
     * Busca tratamientos por nombre (búsqueda parcial)
     */
    public List<TratamientoOdontologico> findByNombreContaining(String nombre) {
        return em.createQuery(
            "SELECT t FROM TratamientoOdontologico t WHERE LOWER(t.nombre) LIKE LOWER(:nombre) ORDER BY t.activo DESC, t.nombre", TratamientoOdontologico.class)
            .setParameter("nombre", "%" + nombre + "%")
            .getResultList();
    }

    /**
     * Obtiene tratamientos por especialidad
     */
    public List<TratamientoOdontologico> findByEspecialidad(EspecialidadOdontologica especialidad) {
        return em.createQuery(
            "SELECT t FROM TratamientoOdontologico t WHERE t.especialidad = :especialidad ORDER BY t.activo DESC, t.nombre", TratamientoOdontologico.class)
            .setParameter("especialidad", especialidad)
            .getResultList();
    }

    /**
     * Obtiene tratamientos por rango de precio
     */
    public List<TratamientoOdontologico> findByRangoPrecio(BigDecimal precioMinimo, BigDecimal precioMaximo) {
        StringBuilder jpql = new StringBuilder("SELECT t FROM TratamientoOdontologico t WHERE t.activo = true");
        
        if (precioMinimo != null) {
            jpql.append(" AND t.costo >= :precioMinimo");
        }
        
        if (precioMaximo != null) {
            jpql.append(" AND t.costo <= :precioMaximo");
        }
        
        jpql.append(" ORDER BY t.costo, t.nombre");
        
        TypedQuery<TratamientoOdontologico> query = em.createQuery(jpql.toString(), TratamientoOdontologico.class);
        
        if (precioMinimo != null) {
            query.setParameter("precioMinimo", precioMinimo);
        }
        
        if (precioMaximo != null) {
            query.setParameter("precioMaximo", precioMaximo);
        }
        
        return query.getResultList();
    }

    /**
     * Obtiene tratamientos por rango de duración
     */
    public List<TratamientoOdontologico> findByRangoDuracion(Integer duracionMinima, Integer duracionMaxima) {
        StringBuilder jpql = new StringBuilder("SELECT t FROM TratamientoOdontologico t WHERE t.activo = true");
        
        if (duracionMinima != null) {
            jpql.append(" AND t.duracionMinutos >= :duracionMinima");
        }
        
        if (duracionMaxima != null) {
            jpql.append(" AND t.duracionMinutos <= :duracionMaxima");
        }
        
        jpql.append(" ORDER BY t.duracionMinutos, t.nombre");
        
        TypedQuery<TratamientoOdontologico> query = em.createQuery(jpql.toString(), TratamientoOdontologico.class);
        
        if (duracionMinima != null) {
            query.setParameter("duracionMinima", duracionMinima);
        }
        
        if (duracionMaxima != null) {
            query.setParameter("duracionMaxima", duracionMaxima);
        }
        
        return query.getResultList();
    }

    /**
     * Verifica si existe un tratamiento con el nombre dado (excluyendo el ID especificado)
     */
    public boolean existsByNombreAndIdNot(String nombre, Long id) {
        Long count = em.createQuery(
            "SELECT COUNT(t) FROM TratamientoOdontologico t WHERE LOWER(t.nombre) = LOWER(:nombre) AND t.id != :id", Long.class)
            .setParameter("nombre", nombre)
            .setParameter("id", id != null ? id : -1L)
            .getSingleResult();
        return count > 0;
    }

    /**
     * Cuenta tratamientos activos
     */
    public long countActivos() {
        return em.createQuery(
            "SELECT COUNT(t) FROM TratamientoOdontologico t WHERE t.activo = true", Long.class)
            .getSingleResult();
    }

    /**
     * Cuenta tratamientos por especialidad
     */
    public long countByEspecialidad(EspecialidadOdontologica especialidad) {
        return em.createQuery(
            "SELECT COUNT(t) FROM TratamientoOdontologico t WHERE t.especialidad = :especialidad AND t.activo = true", Long.class)
            .setParameter("especialidad", especialidad)
            .getSingleResult();
    }

    /**
     * Obtiene los tratamientos más caros
     */
    public List<TratamientoOdontologico> findMasCaros(int limite) {
        return em.createQuery(
            "SELECT t FROM TratamientoOdontologico t WHERE t.activo = true ORDER BY t.costo DESC", TratamientoOdontologico.class)
            .setMaxResults(limite)
            .getResultList();
    }

    /**
     * Obtiene los tratamientos más baratos
     */
    public List<TratamientoOdontologico> findMasBaratos(int limite) {
        return em.createQuery(
            "SELECT t FROM TratamientoOdontologico t WHERE t.activo = true ORDER BY t.costo ASC", TratamientoOdontologico.class)
            .setMaxResults(limite)
            .getResultList();
    }

    /**
     * Obtiene tratamientos que han tenido cambios de precio
     */
    public List<TratamientoOdontologico> findConCambiosPrecio() {
        return em.createQuery(
            "SELECT t FROM TratamientoOdontologico t WHERE t.fechaUltimoCambioPrecio IS NOT NULL ORDER BY t.fechaUltimoCambioPrecio DESC", TratamientoOdontologico.class)
            .getResultList();
    }

    /**
     * Busca tratamientos por múltiples criterios
     */
    public List<TratamientoOdontologico> buscarPorCriterios(String nombre, EspecialidadOdontologica especialidad, 
                                                          BigDecimal precioMinimo, BigDecimal precioMaximo,
                                                          Integer duracionMinima, Integer duracionMaxima,
                                                          Boolean activo) {
        StringBuilder jpql = new StringBuilder("SELECT t FROM TratamientoOdontologico t WHERE 1=1");
        
        if (nombre != null && !nombre.trim().isEmpty()) {
            jpql.append(" AND LOWER(t.nombre) LIKE LOWER(:nombre)");
        }
        
        if (especialidad != null) {
            jpql.append(" AND t.especialidad = :especialidad");
        }
        
        if (precioMinimo != null) {
            jpql.append(" AND t.costo >= :precioMinimo");
        }
        
        if (precioMaximo != null) {
            jpql.append(" AND t.costo <= :precioMaximo");
        }
        
        if (duracionMinima != null) {
            jpql.append(" AND t.duracionMinutos >= :duracionMinima");
        }
        
        if (duracionMaxima != null) {
            jpql.append(" AND t.duracionMinutos <= :duracionMaxima");
        }
        
        if (activo != null) {
            jpql.append(" AND t.activo = :activo");
        }
        
        jpql.append(" ORDER BY t.activo DESC, t.nombre");
        
        TypedQuery<TratamientoOdontologico> query = em.createQuery(jpql.toString(), TratamientoOdontologico.class);
        
        if (nombre != null && !nombre.trim().isEmpty()) {
            query.setParameter("nombre", "%" + nombre + "%");
        }
        
        if (especialidad != null) {
            query.setParameter("especialidad", especialidad);
        }
        
        if (precioMinimo != null) {
            query.setParameter("precioMinimo", precioMinimo);
        }
        
        if (precioMaximo != null) {
            query.setParameter("precioMaximo", precioMaximo);
        }
        
        if (duracionMinima != null) {
            query.setParameter("duracionMinima", duracionMinima);
        }
        
        if (duracionMaxima != null) {
            query.setParameter("duracionMaxima", duracionMaxima);
        }
        
        if (activo != null) {
            query.setParameter("activo", activo);
        }
        
        return query.getResultList();
    }

    /**
     * Obtiene estadísticas de precios
     */
    public Object[] getEstadisticasPrecios() {
        return em.createQuery(
            "SELECT MIN(t.costo), MAX(t.costo), AVG(t.costo), COUNT(t) FROM TratamientoOdontologico t WHERE t.activo = true", Object[].class)
            .getSingleResult();
    }

    /**
     * Obtiene estadísticas de duración
     */
    public Object[] getEstadisticasDuracion() {
        return em.createQuery(
            "SELECT MIN(t.duracionMinutos), MAX(t.duracionMinutos), AVG(t.duracionMinutos), COUNT(t) FROM TratamientoOdontologico t WHERE t.activo = true", Object[].class)
            .getSingleResult();
    }

    /**
     * Obtiene tratamientos agrupados por especialidad
     */
    public List<Object[]> getTratamientosPorEspecialidad() {
        return em.createQuery(
            "SELECT t.especialidad.nombre, COUNT(t) FROM TratamientoOdontologico t WHERE t.activo = true AND t.especialidad IS NOT NULL GROUP BY t.especialidad.nombre ORDER BY COUNT(t) DESC", Object[].class)
            .getResultList();
    }
}