package com.proyectofinal.examenfinal.repositories;

import com.proyectofinal.examenfinal.enums.RolUsuario;
import com.proyectofinal.examenfinal.models.Usuario;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class UsuarioRepository extends BaseRepository<Usuario, Long> {

    @Override
    protected Class<Usuario> entity() {
        return Usuario.class;
    }

    /**
     * Busca un usuario por su username
     */
    public Optional<Usuario> findByUsername(String username) {
        try {
            TypedQuery<Usuario> query = em.createQuery(
                "SELECT u FROM Usuario u WHERE u.username = :username", Usuario.class);
            query.setParameter("username", username);
            return Optional.of(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    /**
     * Busca un usuario por su email
     */
    public Optional<Usuario> findByEmail(String email) {
        try {
            TypedQuery<Usuario> query = em.createQuery(
                "SELECT u FROM Usuario u WHERE u.email = :email", Usuario.class);
            query.setParameter("email", email);
            return Optional.of(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    /**
     * Obtiene todos los usuarios activos
     */
    public List<Usuario> findAllActive() {
        return em.createQuery(
            "SELECT u FROM Usuario u WHERE u.activo = true ORDER BY u.nombreCompleto", Usuario.class)
            .getResultList();
    }

    /**
     * Obtiene todos los usuarios ordenados por estado (activos primero)
     */
    public List<Usuario> findAllOrderedByStatus() {
        return em.createQuery(
            "SELECT u FROM Usuario u ORDER BY u.activo DESC, u.nombreCompleto", Usuario.class)
            .getResultList();
    }

    /**
     * Obtiene usuarios por rol
     */
    public List<Usuario> findByRol(RolUsuario rol) {
        return em.createQuery(
            "SELECT u FROM Usuario u WHERE u.rol = :rol AND u.activo = true ORDER BY u.nombreCompleto", Usuario.class)
            .setParameter("rol", rol)
            .getResultList();
    }

    /**
     * Verifica si existe un usuario ACTIVO con el username dado (excluyendo el ID especificado)
     */
    public boolean existsByUsernameAndIdNot(String username, Long id) {
        Long count = em.createQuery(
            "SELECT COUNT(u) FROM Usuario u WHERE u.username = :username AND u.id != :id AND u.activo = true", Long.class)
            .setParameter("username", username)
            .setParameter("id", id != null ? id : -1L)
            .getSingleResult();
        return count > 0;
    }

    /**
     * Verifica si existe un usuario ACTIVO con el email dado (excluyendo el ID especificado)
     */
    public boolean existsByEmailAndIdNot(String email, Long id) {
        Long count = em.createQuery(
            "SELECT COUNT(u) FROM Usuario u WHERE u.email = :email AND u.id != :id AND u.activo = true", Long.class)
            .setParameter("email", email)
            .setParameter("id", id != null ? id : -1L)
            .getSingleResult();
        return count > 0;
    }

    /**
     * Busca usuarios por nombre completo (búsqueda parcial) - incluye activos e inactivos
     */
    public List<Usuario> findByNombreContaining(String nombre) {
        return em.createQuery(
            "SELECT u FROM Usuario u WHERE LOWER(u.nombreCompleto) LIKE LOWER(:nombre) ORDER BY u.activo DESC, u.nombreCompleto", Usuario.class)
            .setParameter("nombre", "%" + nombre + "%")
            .getResultList();
    }

    /**
     * Cuenta usuarios por rol
     */
    public long countByRol(RolUsuario rol) {
        return em.createQuery(
            "SELECT COUNT(u) FROM Usuario u WHERE u.rol = :rol AND u.activo = true", Long.class)
            .setParameter("rol", rol)
            .getSingleResult();
    }
}