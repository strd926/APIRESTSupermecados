package com.proyectofinal.examenfinal.services;

import com.proyectofinal.examenfinal.models.Paciente;
import com.proyectofinal.examenfinal.repositories.PacienteRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class PacienteService {

    @Inject
    private PacienteRepository pacienteRepository;

    @Inject
    private NotificacionService notificacionService;

    /**
     * Obtiene todos los pacientes
     */
    public List<Paciente> obtenerTodos() {
        return pacienteRepository.findAllOrderedByName();
    }

    /**
     * Busca un paciente por ID
     */
    public Paciente obtenerPorId(Long id) {
        return pacienteRepository.find(id);
    }

    /**
     * Busca un paciente por DPI
     */
    public Optional<Paciente> obtenerPorDpi(String dpi) {
        return pacienteRepository.findByDpi(dpi);
    }

    /**
     * Guarda un paciente (crear o actualizar)
     */
    public Paciente guardar(Paciente paciente) {
        try {
            System.out.println("Guardando paciente: " + paciente.toString());
            
            // Validar unicidad de DPI
            if (pacienteRepository.existsByDpiAndIdNot(paciente.getDpi(), paciente.getId())) {
                throw new IllegalArgumentException("Ya existe un paciente con ese DPI");
            }

            // Asegurar que la edad esté calculada
            paciente.calcularEdad();

            System.out.println("Llamando a pacienteRepository.save()");
            boolean esNuevoPaciente = paciente.getId() == null;
            Paciente pacienteGuardado = pacienteRepository.save(paciente);
            System.out.println("Paciente guardado exitosamente con ID: " + pacienteGuardado.getId());
            
            // Crear notificación para nuevo paciente
            if (esNuevoPaciente) {
                try {
                    notificacionService.crearNotificacionNuevoPaciente(pacienteGuardado);
                } catch (Exception e) {
                    System.err.println("Error al crear notificación de nuevo paciente: " + e.getMessage());
                }
            }
            
            return pacienteGuardado;
            
        } catch (Exception e) {
            System.err.println("Error en PacienteService.guardar(): " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    /**
     * Elimina un paciente
     */
    public void eliminar(Long pacienteId) {
        Paciente paciente = pacienteRepository.find(pacienteId);
        if (paciente != null) {
            pacienteRepository.delete(paciente);
        }
    }

    /**
     * Busca pacientes por nombre
     */
    public List<Paciente> buscarPorNombre(String nombre) {
        return pacienteRepository.findByNombreContaining(nombre);
    }

    /**
     * Busca pacientes por DPI
     */
    public List<Paciente> buscarPorDpi(String dpi) {
        return pacienteRepository.findByDpiContaining(dpi);
    }

    /**
     * Busca pacientes por múltiples criterios
     */
    public List<Paciente> buscarPorCriterios(String nombre, String dpi, Integer edadMinima, Integer edadMaxima) {
        return pacienteRepository.buscarPorCriterios(nombre, dpi, edadMinima, edadMaxima);
    }

    /**
     * Obtiene pacientes nuevos en la última semana
     */
    public List<Paciente> obtenerPacientesNuevosEnSemana() {
        return pacienteRepository.findPacientesNuevosEnSemana();
    }

    /**
     * Obtiene pacientes por rango de edad
     */
    public List<Paciente> obtenerPorRangoEdad(int edadMinima, int edadMaxima) {
        return pacienteRepository.findByRangoEdad(edadMinima, edadMaxima);
    }

    /**
     * Obtiene pacientes con alergias
     */
    public List<Paciente> obtenerPacientesConAlergias() {
        return pacienteRepository.findPacientesConAlergias();
    }

    /**
     * Obtiene pacientes con condiciones médicas
     */
    public List<Paciente> obtenerPacientesConCondicionesMedicas() {
        return pacienteRepository.findPacientesConCondicionesMedicas();
    }

    /**
     * Cuenta el total de pacientes
     */
    public long contarTotalPacientes() {
        return pacienteRepository.countTotalPacientes();
    }

    /**
     * Cuenta pacientes nuevos en los últimos días
     */
    public long contarPacientesNuevosEnDias(int dias) {
        return pacienteRepository.countPacientesNuevosEnDias(dias);
    }

    /**
     * Cuenta pacientes nuevos en la última semana
     */
    public long contarPacientesNuevosEnSemana() {
        return contarPacientesNuevosEnDias(7);
    }

    /**
     * Valida los datos del paciente
     */
    public void validarPaciente(Paciente paciente) {
        if (paciente.getNombreCompleto() == null || paciente.getNombreCompleto().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo es requerido");
        }

        if (paciente.getDpi() == null || paciente.getDpi().trim().isEmpty()) {
            throw new IllegalArgumentException("El DPI es requerido");
        }

        if (!paciente.getDpi().matches("\\d{13}")) {
            throw new IllegalArgumentException("El DPI debe tener exactamente 13 dígitos");
        }

        if (paciente.getFechaNacimiento() == null) {
            throw new IllegalArgumentException("La fecha de nacimiento es requerida");
        }

        if (paciente.getFechaNacimiento().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura");
        }

        // Validar edad mínima (por ejemplo, no menor a 0 años)
        LocalDate fechaLimite = LocalDate.now().minusYears(120);
        if (paciente.getFechaNacimiento().isBefore(fechaLimite)) {
            throw new IllegalArgumentException("La fecha de nacimiento no es válida");
        }

        if (paciente.getTelefono() != null && !paciente.getTelefono().trim().isEmpty()) {
            if (!paciente.getTelefono().matches("^\\+?\\d{8,15}$")) {
                throw new IllegalArgumentException("El formato del teléfono no es válido");
            }
        }
    }

    /**
     * Obtiene estadísticas básicas de pacientes
     */
    public PacienteEstadisticas obtenerEstadisticas() {
        long total = contarTotalPacientes();
        long nuevosEstaSemana = contarPacientesNuevosEnSemana();
        long nuevosEsteMes = contarPacientesNuevosEnDias(30);
        long conAlergias = obtenerPacientesConAlergias().size();
        long conCondicionesMedicas = obtenerPacientesConCondicionesMedicas().size();

        return new PacienteEstadisticas(total, nuevosEstaSemana, nuevosEsteMes, conAlergias, conCondicionesMedicas);
    }

    /**
     * Clase interna para estadísticas de pacientes
     */
    public static class PacienteEstadisticas {
        private final long totalPacientes;
        private final long nuevosEstaSemana;
        private final long nuevosEsteMes;
        private final long conAlergias;
        private final long conCondicionesMedicas;

        public PacienteEstadisticas(long totalPacientes, long nuevosEstaSemana, long nuevosEsteMes, 
                                  long conAlergias, long conCondicionesMedicas) {
            this.totalPacientes = totalPacientes;
            this.nuevosEstaSemana = nuevosEstaSemana;
            this.nuevosEsteMes = nuevosEsteMes;
            this.conAlergias = conAlergias;
            this.conCondicionesMedicas = conCondicionesMedicas;
        }

        // Getters
        public long getTotalPacientes() { return totalPacientes; }
        public long getNuevosEstaSemana() { return nuevosEstaSemana; }
        public long getNuevosEsteMes() { return nuevosEsteMes; }
        public long getConAlergias() { return conAlergias; }
        public long getConCondicionesMedicas() { return conCondicionesMedicas; }
    }
}