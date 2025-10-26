package com.proyectofinal.examenfinal.services;

import com.proyectofinal.examenfinal.enums.DiaSemana;
import com.proyectofinal.examenfinal.enums.EstadoCita;
import com.proyectofinal.examenfinal.models.Cita;
import com.proyectofinal.examenfinal.models.Odontologo;
import com.proyectofinal.examenfinal.models.Paciente;
import com.proyectofinal.examenfinal.models.TratamientoOdontologico;
import com.proyectofinal.examenfinal.repositories.CitaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@ApplicationScoped
public class CitaService {

    @Inject
    private CitaRepository citaRepository;

    @Inject
    private OdontologoService odontologoService;

    @Inject
    private NotificacionService notificacionService;

    /**
     * Obtiene todas las citas
     */
    public List<Cita> obtenerTodas() {
        return citaRepository.findAllOrderedByDate();
    }

    /**
     * Busca una cita por ID
     */
    public Cita obtenerPorId(Long id) {
        return citaRepository.find(id);
    }

    /**
     * Guarda una cita (crear o actualizar)
     */
    public Cita guardar(Cita cita) {
        try {
            System.out.println("Guardando cita: " + cita.toString());
            
            // Validaciones
            validarCita(cita);

            System.out.println("Llamando a citaRepository.save()");
            Cita citaGuardada = citaRepository.save(cita);
            System.out.println("Cita guardada exitosamente con ID: " + citaGuardada.getId());
            return citaGuardada;
            
        } catch (Exception e) {
            System.err.println("Error en CitaService.guardar(): " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    /**
     * Programa una nueva cita
     */
    public Cita programarCita(Paciente paciente, Odontologo odontologo, TratamientoOdontologico tratamiento, 
                             LocalDateTime fechaHora, String motivoConsulta, String observaciones) {
        
        // Validar disponibilidad
        if (!validarDisponibilidad(odontologo, fechaHora, tratamiento.getDuracionMinutos(), null)) {
            throw new IllegalArgumentException("El odontólogo no está disponible en el horario solicitado");
        }

        Cita cita = new Cita(paciente, odontologo, tratamiento, fechaHora);
        cita.setMotivoConsulta(motivoConsulta);
        cita.setObservaciones(observaciones);
        cita.setEstado(EstadoCita.PENDIENTE);

        Cita citaGuardada = guardar(cita);
        
        // Crear notificación de nueva cita
        try {
            notificacionService.crearNotificacionNuevaCita(citaGuardada);
        } catch (Exception e) {
            System.err.println("Error al crear notificación de nueva cita: " + e.getMessage());
        }

        return citaGuardada;
    }

    /**
     * Confirma una cita
     */
    public void confirmarCita(Long citaId, String motivo, String usuario) {
        Cita cita = obtenerPorId(citaId);
        if (cita != null && cita.puedeSerConfirmada()) {
            cita.cambiarEstado(EstadoCita.CONFIRMADA, motivo, usuario);
            citaRepository.save(cita);
        } else {
            throw new IllegalArgumentException("La cita no puede ser confirmada en su estado actual");
        }
    }

    /**
     * Cancela una cita
     */
    public void cancelarCita(Long citaId, String motivo, String usuario) {
        Cita cita = obtenerPorId(citaId);
        if (cita != null && cita.puedeSerCancelada()) {
            cita.cambiarEstado(EstadoCita.CANCELADA, motivo, usuario);
            citaRepository.save(cita);
            
            // Crear notificación de cita cancelada
            try {
                notificacionService.crearNotificacionCitaCancelada(cita, motivo);
            } catch (Exception e) {
                System.err.println("Error al crear notificación de cita cancelada: " + e.getMessage());
            }
        } else {
            throw new IllegalArgumentException("La cita no puede ser cancelada en su estado actual");
        }
    }

    /**
     * Reprograma una cita
     */
    public void reprogramarCita(Long citaId, LocalDateTime nuevaFechaHora, String motivo, String usuario) {
        Cita cita = obtenerPorId(citaId);
        if (cita == null) {
            throw new IllegalArgumentException("Cita no encontrada");
        }

        if (!cita.puedeSerReprogramada()) {
            throw new IllegalArgumentException("La cita no puede ser reprogramada en su estado actual");
        }

        // Validar nueva disponibilidad
        if (!validarDisponibilidad(cita.getOdontologo(), nuevaFechaHora, 
                                 cita.getTratamiento().getDuracionMinutos(), cita.getId())) {
            throw new IllegalArgumentException("El odontólogo no está disponible en el nuevo horario");
        }

        cita.setFechaHora(nuevaFechaHora);
        cita.cambiarEstado(EstadoCita.REPROGRAMADA, motivo, usuario);
        citaRepository.save(cita);
    }

    /**
     * Marca una cita como atendida
     */
    public void marcarComoAtendida(Long citaId, String diagnostico, String tratamientoRealizado, String usuario) {
        Cita cita = obtenerPorId(citaId);
        if (cita != null && cita.puedeSerAtendida()) {
            cita.setDiagnostico(diagnostico);
            cita.setTratamientoRealizado(tratamientoRealizado);
            cita.cambiarEstado(EstadoCita.ATENDIDA, "Cita atendida", usuario);
            citaRepository.save(cita);
        } else {
            throw new IllegalArgumentException("La cita no puede ser marcada como atendida en su estado actual");
        }
    }

    /**
     * Valida la disponibilidad de un odontólogo
     */
    public boolean validarDisponibilidad(Odontologo odontologo, LocalDateTime fechaHora, Integer duracionMinutos, Long citaIdExcluir) {
        // Verificar si el odontólogo está activo
        if (!odontologo.estaActivo()) {
            return false;
        }

        // Verificar día laboral
        DiaSemana diaSemana = convertirDayOfWeekADiaSemana(fechaHora.getDayOfWeek());
        if (!odontologo.trabajaEnDia(diaSemana.name())) {
            return false;
        }

        // Verificar horario laboral
        LocalTime horaInicio = fechaHora.toLocalTime();
        LocalTime horaFin = horaInicio.plusMinutes(duracionMinutos);
        
        if (odontologo.getHoraInicioJornada() != null && odontologo.getHoraFinJornada() != null) {
            if (horaInicio.isBefore(odontologo.getHoraInicioJornada()) || 
                horaFin.isAfter(odontologo.getHoraFinJornada())) {
                return false;
            }
        }

        // Verificar conflictos con otras citas
        return !tieneConflictoHorario(odontologo, fechaHora, duracionMinutos, citaIdExcluir);
    }

    /**
     * Obtiene citas por fecha
     */
    public List<Cita> obtenerPorFecha(LocalDate fecha) {
        return citaRepository.findByFecha(fecha);
    }

    /**
     * Obtiene citas del día actual
     */
    public List<Cita> obtenerCitasDelDia() {
        return citaRepository.findCitasDelDia();
    }

    /**
     * Obtiene citas pendientes del día
     */
    public List<Cita> obtenerCitasPendientesDelDia() {
        return citaRepository.findCitasPendientesDelDia();
    }

    /**
     * Obtiene citas por paciente
     */
    public List<Cita> obtenerPorPaciente(Paciente paciente) {
        return citaRepository.findByPaciente(paciente);
    }

    /**
     * Obtiene citas por odontólogo
     */
    public List<Cita> obtenerPorOdontologo(Odontologo odontologo) {
        return citaRepository.findByOdontologo(odontologo);
    }

    /**
     * Obtiene citas por estado
     */
    public List<Cita> obtenerPorEstado(EstadoCita estado) {
        return citaRepository.findByEstado(estado);
    }

    /**
     * Busca citas por múltiples criterios
     */
    public List<Cita> buscarPorCriterios(Paciente paciente, Odontologo odontologo, EstadoCita estado, 
                                        LocalDate fechaInicio, LocalDate fechaFin) {
        return citaRepository.buscarPorCriterios(paciente, odontologo, estado, fechaInicio, fechaFin);
    }

    /**
     * Cuenta citas por estado
     */
    public long contarPorEstado(EstadoCita estado) {
        return citaRepository.countByEstado(estado);
    }

    /**
     * Cuenta citas del día por estado
     */
    public long contarCitasDelDiaPorEstado(EstadoCita estado) {
        return citaRepository.countCitasDelDiaPorEstado(estado);
    }

    /**
     * Valida los datos de la cita
     */
    public void validarCita(Cita cita) {
        if (cita.getPaciente() == null) {
            throw new IllegalArgumentException("El paciente es requerido");
        }

        if (cita.getOdontologo() == null) {
            throw new IllegalArgumentException("El odontólogo es requerido");
        }

        if (cita.getTratamiento() == null) {
            throw new IllegalArgumentException("El tratamiento es requerido");
        }

        if (cita.getFechaHora() == null) {
            throw new IllegalArgumentException("La fecha y hora son requeridas");
        }

        // Validar que la fecha no sea en el pasado (excepto para edición)
        if (cita.getId() == null && cita.getFechaHora().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("No se pueden programar citas en el pasado");
        }

        // Validar disponibilidad solo para citas nuevas o cambios de horario
        if (cita.getId() == null) {
            if (!validarDisponibilidad(cita.getOdontologo(), cita.getFechaHora(), 
                                     cita.getTratamiento().getDuracionMinutos(), cita.getId())) {
                throw new IllegalArgumentException("El odontólogo no está disponible en el horario solicitado");
            }
        }
    }

    /**
     * Obtiene estadísticas de citas
     */
    public CitaEstadisticas obtenerEstadisticas() {
        long totalCitas = citaRepository.findAll().size();
        long citasHoy = obtenerCitasDelDia().size();
        long citasPendientes = contarPorEstado(EstadoCita.PENDIENTE);
        long citasConfirmadas = contarPorEstado(EstadoCita.CONFIRMADA);
        long citasCanceladas = contarPorEstado(EstadoCita.CANCELADA);
        long citasAtendidas = contarPorEstado(EstadoCita.ATENDIDA);

        return new CitaEstadisticas(totalCitas, citasHoy, citasPendientes, 
                                  citasConfirmadas, citasCanceladas, citasAtendidas);
    }

    /**
     * Verifica si hay conflicto de horario de manera más robusta
     */
    private boolean tieneConflictoHorario(Odontologo odontologo, LocalDateTime fechaHora, Integer duracionMinutos, Long citaIdExcluir) {
        LocalDate fecha = fechaHora.toLocalDate();
        List<Cita> citasDelDia = citaRepository.findByOdontologoAndFecha(odontologo, fecha);
        
        LocalDateTime inicioNuevo = fechaHora;
        LocalDateTime finNuevo = fechaHora.plusMinutes(duracionMinutos);
        
        for (Cita cita : citasDelDia) {
            // Excluir la cita actual si estamos editando
            if (citaIdExcluir != null && cita.getId().equals(citaIdExcluir)) {
                continue;
            }
            
            // Excluir citas canceladas
            if (cita.esCancelada()) {
                continue;
            }
            
            LocalDateTime inicioExistente = cita.getFechaHora();
            LocalDateTime finExistente = cita.getFechaHoraFin();
            
            // Verificar solapamiento
            if (inicioNuevo.isBefore(finExistente) && finNuevo.isAfter(inicioExistente)) {
                return true; // Hay conflicto
            }
        }
        
        return false; // No hay conflicto
    }

    /**
     * Convierte DayOfWeek de Java a nuestro enum DiaSemana
     */
    private DiaSemana convertirDayOfWeekADiaSemana(java.time.DayOfWeek dayOfWeek) {
        switch (dayOfWeek) {
            case MONDAY: return DiaSemana.LUNES;
            case TUESDAY: return DiaSemana.MARTES;
            case WEDNESDAY: return DiaSemana.MIERCOLES;
            case THURSDAY: return DiaSemana.JUEVES;
            case FRIDAY: return DiaSemana.VIERNES;
            case SATURDAY: return DiaSemana.SABADO;
            case SUNDAY: return DiaSemana.DOMINGO;
            default: throw new IllegalArgumentException("Día de la semana no válido: " + dayOfWeek);
        }
    }

    /**
     * Clase interna para estadísticas de citas
     */
    public static class CitaEstadisticas {
        private final long totalCitas;
        private final long citasHoy;
        private final long citasPendientes;
        private final long citasConfirmadas;
        private final long citasCanceladas;
        private final long citasAtendidas;

        public CitaEstadisticas(long totalCitas, long citasHoy, long citasPendientes, 
                              long citasConfirmadas, long citasCanceladas, long citasAtendidas) {
            this.totalCitas = totalCitas;
            this.citasHoy = citasHoy;
            this.citasPendientes = citasPendientes;
            this.citasConfirmadas = citasConfirmadas;
            this.citasCanceladas = citasCanceladas;
            this.citasAtendidas = citasAtendidas;
        }

        // Getters
        public long getTotalCitas() { return totalCitas; }
        public long getCitasHoy() { return citasHoy; }
        public long getCitasPendientes() { return citasPendientes; }
        public long getCitasConfirmadas() { return citasConfirmadas; }
        public long getCitasCanceladas() { return citasCanceladas; }
        public long getCitasAtendidas() { return citasAtendidas; }
    }
}