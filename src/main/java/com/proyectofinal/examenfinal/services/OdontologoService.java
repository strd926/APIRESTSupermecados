package com.proyectofinal.examenfinal.services;

import com.proyectofinal.examenfinal.enums.DiaSemana;
import com.proyectofinal.examenfinal.models.EspecialidadOdontologica;
import com.proyectofinal.examenfinal.models.Odontologo;
import com.proyectofinal.examenfinal.repositories.OdontologoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class OdontologoService {

    @Inject
    private OdontologoRepository odontologoRepository;

    /**
     * Obtiene todos los odontólogos
     */
    public List<Odontologo> obtenerTodos() {
        return odontologoRepository.findAllOrderedByStatus();
    }

    /**
     * Obtiene todos los odontólogos activos
     */
    public List<Odontologo> obtenerActivos() {
        return odontologoRepository.findAllActive();
    }

    /**
     * Busca un odontólogo por ID
     */
    public Odontologo obtenerPorId(Long id) {
        return odontologoRepository.find(id);
    }

    /**
     * Busca un odontólogo por número de licencia
     */
    public Optional<Odontologo> obtenerPorNumeroLicencia(String numeroLicencia) {
        return odontologoRepository.findByNumeroLicencia(numeroLicencia);
    }

    /**
     * Guarda un odontólogo (crear o actualizar)
     */
    public Odontologo guardar(Odontologo odontologo) {
        try {
            System.out.println("Guardando odontólogo: " + odontologo.toString());
            
            // Validar unicidad de número de licencia
            if (odontologoRepository.existsByNumeroLicenciaAndIdNot(odontologo.getNumeroLicencia(), odontologo.getId())) {
                throw new IllegalArgumentException("Ya existe un odontólogo con ese número de licencia");
            }

            // Validaciones adicionales
            validarOdontologo(odontologo);

            System.out.println("Llamando a odontologoRepository.save()");
            Odontologo odontologoGuardado = odontologoRepository.save(odontologo);
            System.out.println("Odontólogo guardado exitosamente con ID: " + odontologoGuardado.getId());
            return odontologoGuardado;
            
        } catch (Exception e) {
            System.err.println("Error en OdontologoService.guardar(): " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    /**
     * Activa o desactiva un odontólogo
     */
    public void cambiarEstado(Long odontologoId, boolean activo) {
        Odontologo odontologo = odontologoRepository.find(odontologoId);
        if (odontologo != null) {
            odontologo.setActivo(activo);
            odontologoRepository.save(odontologo);
        }
    }

    /**
     * Elimina un odontólogo (desactivación)
     */
    public void eliminar(Long odontologoId) {
        cambiarEstado(odontologoId, false);
    }

    /**
     * Busca odontólogos por nombre
     */
    public List<Odontologo> buscarPorNombre(String nombre) {
        return odontologoRepository.findByNombreContaining(nombre);
    }

    /**
     * Busca odontólogos por múltiples criterios
     */
    public List<Odontologo> buscarPorCriterios(String nombre, EspecialidadOdontologica especialidad, Boolean activo) {
        return odontologoRepository.buscarPorCriterios(nombre, especialidad, activo);
    }

    /**
     * Obtiene odontólogos por especialidad
     */
    public List<Odontologo> obtenerPorEspecialidad(EspecialidadOdontologica especialidad) {
        return odontologoRepository.findByEspecialidad(especialidad);
    }

    /**
     * Obtiene odontólogos disponibles en un horario
     */
    public List<Odontologo> obtenerDisponiblesEnHorario(LocalTime horaInicio, LocalTime horaFin) {
        return odontologoRepository.findDisponiblesEnHorario(horaInicio, horaFin);
    }

    /**
     * Obtiene odontólogos que trabajan en un día específico
     */
    public List<Odontologo> obtenerPorDiaLaboral(DiaSemana dia) {
        return odontologoRepository.findByDiaLaboral(dia.name());
    }

    /**
     * Verifica si un odontólogo está disponible en un horario y día específico
     */
    public boolean estaDisponible(Long odontologoId, DiaSemana dia, LocalTime horaInicio, LocalTime horaFin) {
        Odontologo odontologo = obtenerPorId(odontologoId);
        
        if (odontologo == null || !odontologo.estaActivo()) {
            return false;
        }

        // Verificar si trabaja ese día
        if (!odontologo.trabajaEnDia(dia.name())) {
            return false;
        }

        // Verificar horario laboral
        if (!odontologo.tieneHorarioCompleto()) {
            return false;
        }

        LocalTime inicioJornada = odontologo.getHoraInicioJornada();
        LocalTime finJornada = odontologo.getHoraFinJornada();

        // Verificar que el horario solicitado esté dentro de la jornada laboral
        return !horaInicio.isBefore(inicioJornada) && !horaFin.isAfter(finJornada);
    }

    /**
     * Cuenta el total de odontólogos
     */
    public long contarTotal() {
        return odontologoRepository.countTotal();
    }

    /**
     * Cuenta odontólogos activos
     */
    public long contarActivos() {
        return odontologoRepository.countActivos();
    }

    /**
     * Cuenta odontólogos por especialidad
     */
    public long contarPorEspecialidad(EspecialidadOdontologica especialidad) {
        return odontologoRepository.countByEspecialidad(especialidad);
    }

    /**
     * Valida los datos del odontólogo
     */
    public void validarOdontologo(Odontologo odontologo) {
        if (odontologo.getNombreCompleto() == null || odontologo.getNombreCompleto().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo es requerido");
        }

        if (odontologo.getNumeroLicencia() == null || odontologo.getNumeroLicencia().trim().isEmpty()) {
            throw new IllegalArgumentException("El número de licencia es requerido");
        }

        // Validar email si se proporciona
        if (odontologo.getEmail() != null && !odontologo.getEmail().trim().isEmpty()) {
            if (!odontologo.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                throw new IllegalArgumentException("El formato del email no es válido");
            }
        }

        // Validar teléfono si se proporciona
        if (odontologo.getTelefono() != null && !odontologo.getTelefono().trim().isEmpty()) {
            if (!odontologo.getTelefono().matches("^\\+?\\d{8,15}$")) {
                throw new IllegalArgumentException("El formato del teléfono no es válido");
            }
        }

        // Validar horario laboral
        if (odontologo.getHoraInicioJornada() != null && odontologo.getHoraFinJornada() != null) {
            if (!odontologo.esHorarioValido()) {
                throw new IllegalArgumentException("La hora de inicio debe ser anterior a la hora de fin");
            }
        }

        // Validar que tenga al menos una especialidad
        if (odontologo.getEspecialidades() == null || odontologo.getEspecialidades().isEmpty()) {
            throw new IllegalArgumentException("El odontólogo debe tener al menos una especialidad");
        }
    }

    /**
     * Obtiene estadísticas de odontólogos
     */
    public OdontologoEstadisticas obtenerEstadisticas() {
        long total = contarTotal();
        long activos = contarActivos();
        long conHorarioCompleto = odontologoRepository.findConHorarioCompleto().size();
        long conEspecialidades = odontologoRepository.findOdontologosConEspecialidades().size();

        return new OdontologoEstadisticas(total, activos, conHorarioCompleto, conEspecialidades);
    }

    /**
     * Clase interna para estadísticas de odontólogos
     */
    public static class OdontologoEstadisticas {
        private final long totalOdontologos;
        private final long activos;
        private final long conHorarioCompleto;
        private final long conEspecialidades;

        public OdontologoEstadisticas(long totalOdontologos, long activos, long conHorarioCompleto, long conEspecialidades) {
            this.totalOdontologos = totalOdontologos;
            this.activos = activos;
            this.conHorarioCompleto = conHorarioCompleto;
            this.conEspecialidades = conEspecialidades;
        }

        // Getters
        public long getTotalOdontologos() { return totalOdontologos; }
        public long getActivos() { return activos; }
        public long getConHorarioCompleto() { return conHorarioCompleto; }
        public long getConEspecialidades() { return conEspecialidades; }
    }
}