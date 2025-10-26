package com.proyectofinal.examenfinal.repositories;

import com.proyectofinal.examenfinal.models.ArchivoClinico;
import com.proyectofinal.examenfinal.enums.TipoArchivoClinico;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class ArchivoClinicoRepository extends BaseRepository<ArchivoClinico, Long> {

    @Override
    protected Class<ArchivoClinico> entity() {
        return ArchivoClinico.class;
    }

    public List<ArchivoClinico> buscarPorPaciente(Long pacienteId) {
        TypedQuery<ArchivoClinico> query = em.createQuery(
            "SELECT a FROM ArchivoClinico a WHERE a.paciente.id = :pacienteId AND a.activo = true ORDER BY a.fechaCarga DESC", 
            ArchivoClinico.class
        );
        query.setParameter("pacienteId", pacienteId);
        return query.getResultList();
    }

    public List<ArchivoClinico> buscarPorPacienteYTipo(Long pacienteId, TipoArchivoClinico tipoArchivo) {
        TypedQuery<ArchivoClinico> query = em.createQuery(
            "SELECT a FROM ArchivoClinico a WHERE a.paciente.id = :pacienteId AND a.tipoArchivo = :tipoArchivo AND a.activo = true ORDER BY a.fechaCarga DESC", 
            ArchivoClinico.class
        );
        query.setParameter("pacienteId", pacienteId);
        query.setParameter("tipoArchivo", tipoArchivo);
        return query.getResultList();
    }

    public List<ArchivoClinico> buscarPorTipo(TipoArchivoClinico tipoArchivo) {
        TypedQuery<ArchivoClinico> query = em.createQuery(
            "SELECT a FROM ArchivoClinico a WHERE a.tipoArchivo = :tipoArchivo AND a.activo = true ORDER BY a.fechaCarga DESC", 
            ArchivoClinico.class
        );
        query.setParameter("tipoArchivo", tipoArchivo);
        return query.getResultList();
    }

    public List<ArchivoClinico> buscarPorUsuarioCarga(Long usuarioId) {
        TypedQuery<ArchivoClinico> query = em.createQuery(
            "SELECT a FROM ArchivoClinico a WHERE a.usuarioCarga.id = :usuarioId AND a.activo = true ORDER BY a.fechaCarga DESC", 
            ArchivoClinico.class
        );
        query.setParameter("usuarioId", usuarioId);
        return query.getResultList();
    }

    public List<ArchivoClinico> buscarPorPeriodo(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        TypedQuery<ArchivoClinico> query = em.createQuery(
            "SELECT a FROM ArchivoClinico a WHERE a.fechaCarga BETWEEN :fechaInicio AND :fechaFin AND a.activo = true ORDER BY a.fechaCarga DESC", 
            ArchivoClinico.class
        );
        query.setParameter("fechaInicio", fechaInicio);
        query.setParameter("fechaFin", fechaFin);
        return query.getResultList();
    }

    public List<ArchivoClinico> buscarPorEtiquetas(String etiqueta) {
        TypedQuery<ArchivoClinico> query = em.createQuery(
            "SELECT a FROM ArchivoClinico a WHERE LOWER(a.etiquetas) LIKE LOWER(:etiqueta) AND a.activo = true ORDER BY a.fechaCarga DESC", 
            ArchivoClinico.class
        );
        query.setParameter("etiqueta", "%" + etiqueta + "%");
        return query.getResultList();
    }

    public List<ArchivoClinico> buscarPorNombreArchivo(String nombreArchivo) {
        TypedQuery<ArchivoClinico> query = em.createQuery(
            "SELECT a FROM ArchivoClinico a WHERE LOWER(a.nombreOriginal) LIKE LOWER(:nombreArchivo) AND a.activo = true ORDER BY a.fechaCarga DESC", 
            ArchivoClinico.class
        );
        query.setParameter("nombreArchivo", "%" + nombreArchivo + "%");
        return query.getResultList();
    }

    public ArchivoClinico buscarPorHashMd5(String hashMd5) {
        TypedQuery<ArchivoClinico> query = em.createQuery(
            "SELECT a FROM ArchivoClinico a WHERE a.hashMd5 = :hashMd5 AND a.activo = true", 
            ArchivoClinico.class
        );
        query.setParameter("hashMd5", hashMd5);
        List<ArchivoClinico> resultados = query.getResultList();
        return resultados.isEmpty() ? null : resultados.get(0);
    }

    public Long contarPorPaciente(Long pacienteId) {
        TypedQuery<Long> query = em.createQuery(
            "SELECT COUNT(a) FROM ArchivoClinico a WHERE a.paciente.id = :pacienteId AND a.activo = true", 
            Long.class
        );
        query.setParameter("pacienteId", pacienteId);
        return query.getSingleResult();
    }

    public Long contarPorTipo(TipoArchivoClinico tipoArchivo) {
        TypedQuery<Long> query = em.createQuery(
            "SELECT COUNT(a) FROM ArchivoClinico a WHERE a.tipoArchivo = :tipoArchivo AND a.activo = true", 
            Long.class
        );
        query.setParameter("tipoArchivo", tipoArchivo);
        return query.getSingleResult();
    }

    public Long calcularTamanoTotalPorPaciente(Long pacienteId) {
        TypedQuery<Long> query = em.createQuery(
            "SELECT COALESCE(SUM(a.tamanoBytes), 0) FROM ArchivoClinico a WHERE a.paciente.id = :pacienteId AND a.activo = true", 
            Long.class
        );
        query.setParameter("pacienteId", pacienteId);
        Long resultado = query.getSingleResult();
        return resultado != null ? resultado : 0L;
    }

    public List<Object[]> obtenerEstadisticasPorTipo() {
        TypedQuery<Object[]> query = em.createQuery(
            "SELECT a.tipoArchivo, COUNT(a), SUM(a.tamanoBytes) FROM ArchivoClinico a WHERE a.activo = true GROUP BY a.tipoArchivo ORDER BY COUNT(a) DESC", 
            Object[].class
        );
        return query.getResultList();
    }

    public List<ArchivoClinico> buscarArchivosGrandes(Long tamanoMinimo) {
        TypedQuery<ArchivoClinico> query = em.createQuery(
            "SELECT a FROM ArchivoClinico a WHERE a.tamanoBytes >= :tamanoMinimo AND a.activo = true ORDER BY a.tamanoBytes DESC", 
            ArchivoClinico.class
        );
        query.setParameter("tamanoMinimo", tamanoMinimo);
        return query.getResultList();
    }

    public List<ArchivoClinico> buscarArchivosEliminados() {
        TypedQuery<ArchivoClinico> query = em.createQuery(
            "SELECT a FROM ArchivoClinico a WHERE a.activo = false ORDER BY a.fechaEliminacion DESC", 
            ArchivoClinico.class
        );
        return query.getResultList();
    }

    public List<ArchivoClinico> buscarArchivosRecientes(int limite) {
        TypedQuery<ArchivoClinico> query = em.createQuery(
            "SELECT a FROM ArchivoClinico a WHERE a.activo = true ORDER BY a.fechaCarga DESC", 
            ArchivoClinico.class
        );
        query.setMaxResults(limite);
        return query.getResultList();
    }

    public boolean existeArchivoPorHash(String hashMd5) {
        TypedQuery<Long> query = em.createQuery(
            "SELECT COUNT(a) FROM ArchivoClinico a WHERE a.hashMd5 = :hashMd5 AND a.activo = true", 
            Long.class
        );
        query.setParameter("hashMd5", hashMd5);
        return query.getSingleResult() > 0;
    }
}