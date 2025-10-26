package com.proyectofinal.examenfinal.repositories;

import com.proyectofinal.examenfinal.models.Notificacion;
import com.proyectofinal.examenfinal.models.TipoNotificacion;
import com.proyectofinal.examenfinal.models.PrioridadNotificacion;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class NotificacionRepository {
    @PersistenceContext
    private EntityManager em;

    @Transactional
    public void save(Notificacion notificacion) {
        if (notificacion.getId() == null) {
            em.persist(notificacion);
        } else {
            em.merge(notificacion);
        }
    }

    public Optional<Notificacion> findById(Long id) {
        return Optional.ofNullable(em.find(Notificacion.class, id));
    }

    public List<Notificacion> findAll() {
        return em.createQuery("SELECT n FROM Notificacion n ORDER BY n.fechaCreacion DESC", Notificacion.class)
                .getResultList();
    }

    public List<Notificacion> findByUsuario(String usuario) {
        return em.createQuery(
            "SELECT n FROM Notificacion n " +
            "WHERE (n.usuarioDestinatario = :usuario OR n.usuarioDestinatario IS NULL) " +
            "AND (n.fechaExpiracion IS NULL OR n.fechaExpiracion > :now) " +
            "ORDER BY n.prioridad DESC, n.fechaCreacion DESC", 
            Notificacion.class)
            .setParameter("usuario", usuario)
            .setParameter("now", LocalDateTime.now())
            .getResultList();
    }

    public List<Notificacion> findNoLeidasByUsuario(String usuario) {
        return em.createQuery(
            "SELECT n FROM Notificacion n " +
            "WHERE (n.usuarioDestinatario = :usuario OR n.usuarioDestinatario IS NULL) " +
            "AND n.leida = false " +
            "AND (n.fechaExpiracion IS NULL OR n.fechaExpiracion > :now) " +
            "ORDER BY n.prioridad DESC, n.fechaCreacion DESC", 
            Notificacion.class)
            .setParameter("usuario", usuario)
            .setParameter("now", LocalDateTime.now())
            .getResultList();
    }

    public long countNoLeidasByUsuario(String usuario) {
        return em.createQuery(
            "SELECT COUNT(n) FROM Notificacion n " +
            "WHERE (n.usuarioDestinatario = :usuario OR n.usuarioDestinatario IS NULL) " +
            "AND n.leida = false " +
            "AND (n.fechaExpiracion IS NULL OR n.fechaExpiracion > :now)", 
            Long.class)
            .setParameter("usuario", usuario)
            .setParameter("now", LocalDateTime.now())
            .getSingleResult();
    }

    @Transactional
    public void marcarComoLeida(Long id) {
        Notificacion notificacion = em.find(Notificacion.class, id);
        if (notificacion != null && !notificacion.getLeida()) {
            notificacion.marcarComoLeida();
            em.merge(notificacion);
        }
    }

    @Transactional
    public void marcarTodasComoLeidas(String usuario) {
        em.createQuery(
            "UPDATE Notificacion n SET n.leida = true, n.fechaLeida = :now " +
            "WHERE (n.usuarioDestinatario = :usuario OR n.usuarioDestinatario IS NULL) " +
            "AND n.leida = false")
            .setParameter("usuario", usuario)
            .setParameter("now", LocalDateTime.now())
            .executeUpdate();
    }

    @Transactional
    public void eliminarExpiradas() {
        em.createQuery(
            "DELETE FROM Notificacion n WHERE n.fechaExpiracion IS NOT NULL AND n.fechaExpiracion < :now")
            .setParameter("now", LocalDateTime.now())
            .executeUpdate();
    }

    @Transactional
    public void eliminarAntiguasLeidas(int diasAntiguedad) {
        LocalDateTime fechaLimite = LocalDateTime.now().minusDays(diasAntiguedad);
        em.createQuery(
            "DELETE FROM Notificacion n WHERE n.leida = true AND n.fechaLeida < :fechaLimite")
            .setParameter("fechaLimite", fechaLimite)
            .executeUpdate();
    }

    @Transactional
    public void delete(Long id) {
        Notificacion notificacion = em.find(Notificacion.class, id);
        if (notificacion != null) {
            em.remove(notificacion);
        }
    }
}