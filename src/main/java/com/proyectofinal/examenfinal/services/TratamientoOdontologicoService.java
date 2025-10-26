package com.proyectofinal.examenfinal.services;

import com.proyectofinal.examenfinal.models.EspecialidadOdontologica;
import com.proyectofinal.examenfinal.models.TratamientoOdontologico;
import com.proyectofinal.examenfinal.repositories.TratamientoOdontologicoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.math.BigDecimal;
import java.util.List;

@ApplicationScoped
public class TratamientoOdontologicoService {

    @Inject
    private TratamientoOdontologicoRepository tratamientoRepository;

    /**
     * Obtiene todos los tratamientos
     */
    public List<TratamientoOdontologico> obtenerTodos() {
        return tratamientoRepository.findAllOrderedByStatus();
    }

    /**
     * Obtiene todos los tratamientos activos
     */
    public List<TratamientoOdontologico> obtenerActivos() {
        return tratamientoRepository.findAllActive();
    }

    /**
     * Busca un tratamiento por ID
     */
    public TratamientoOdontologico obtenerPorId(Long id) {
        return tratamientoRepository.find(id);
    }

    /**
     * Guarda un tratamiento (crear o actualizar)
     */
    public TratamientoOdontologico guardar(TratamientoOdontologico tratamiento) {
        try {
            System.out.println("Guardando tratamiento: " + tratamiento.toString());
            
            // Validar unicidad de nombre
            if (tratamientoRepository.existsByNombreAndIdNot(tratamiento.getNombre(), tratamiento.getId())) {
                throw new IllegalArgumentException("Ya existe un tratamiento con ese nombre");
            }

            // Validaciones adicionales
            validarTratamiento(tratamiento);

            System.out.println("Llamando a tratamientoRepository.save()");
            TratamientoOdontologico tratamientoGuardado = tratamientoRepository.save(tratamiento);
            System.out.println("Tratamiento guardado exitosamente con ID: " + tratamientoGuardado.getId());
            return tratamientoGuardado;
            
        } catch (Exception e) {
            System.err.println("Error en TratamientoOdontologicoService.guardar(): " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    /**
     * Activa o desactiva un tratamiento
     */
    public void cambiarEstado(Long tratamientoId, boolean activo) {
        TratamientoOdontologico tratamiento = tratamientoRepository.find(tratamientoId);
        if (tratamiento != null) {
            tratamiento.setActivo(activo);
            tratamientoRepository.save(tratamiento);
        }
    }

    /**
     * Elimina un tratamiento (desactivación)
     */
    public void eliminar(Long tratamientoId) {
        cambiarEstado(tratamientoId, false);
    }

    /**
     * Busca tratamientos por nombre
     */
    public List<TratamientoOdontologico> buscarPorNombre(String nombre) {
        return tratamientoRepository.findByNombreContaining(nombre);
    }

    /**
     * Busca tratamientos por múltiples criterios
     */
    public List<TratamientoOdontologico> buscarPorCriterios(String nombre, EspecialidadOdontologica especialidad, 
                                                          BigDecimal precioMinimo, BigDecimal precioMaximo,
                                                          Integer duracionMinima, Integer duracionMaxima,
                                                          Boolean activo) {
        return tratamientoRepository.buscarPorCriterios(nombre, especialidad, precioMinimo, precioMaximo, 
                                                       duracionMinima, duracionMaxima, activo);
    }

    /**
     * Obtiene tratamientos por especialidad
     */
    public List<TratamientoOdontologico> obtenerPorEspecialidad(EspecialidadOdontologica especialidad) {
        return tratamientoRepository.findByEspecialidad(especialidad);
    }

    /**
     * Obtiene tratamientos por rango de precio
     */
    public List<TratamientoOdontologico> obtenerPorRangoPrecio(BigDecimal precioMinimo, BigDecimal precioMaximo) {
        return tratamientoRepository.findByRangoPrecio(precioMinimo, precioMaximo);
    }

    /**
     * Obtiene tratamientos por rango de duración
     */
    public List<TratamientoOdontologico> obtenerPorRangoDuracion(Integer duracionMinima, Integer duracionMaxima) {
        return tratamientoRepository.findByRangoDuracion(duracionMinima, duracionMaxima);
    }

    /**
     * Obtiene los tratamientos más caros
     */
    public List<TratamientoOdontologico> obtenerMasCaros(int limite) {
        return tratamientoRepository.findMasCaros(limite);
    }

    /**
     * Obtiene los tratamientos más baratos
     */
    public List<TratamientoOdontologico> obtenerMasBaratos(int limite) {
        return tratamientoRepository.findMasBaratos(limite);
    }

    /**
     * Obtiene tratamientos con cambios de precio
     */
    public List<TratamientoOdontologico> obtenerConCambiosPrecio() {
        return tratamientoRepository.findConCambiosPrecio();
    }

    /**
     * Actualiza el precio de un tratamiento
     */
    public void actualizarPrecio(Long tratamientoId, BigDecimal nuevoPrecio) {
        TratamientoOdontologico tratamiento = tratamientoRepository.find(tratamientoId);
        if (tratamiento != null) {
            tratamiento.actualizarCosto(nuevoPrecio);
            tratamientoRepository.save(tratamiento);
        }
    }

    /**
     * Cuenta el total de tratamientos
     */
    public long contarTotal() {
        return tratamientoRepository.findAll().size();
    }

    /**
     * Cuenta tratamientos activos
     */
    public long contarActivos() {
        return tratamientoRepository.countActivos();
    }

    /**
     * Cuenta tratamientos por especialidad
     */
    public long contarPorEspecialidad(EspecialidadOdontologica especialidad) {
        return tratamientoRepository.countByEspecialidad(especialidad);
    }

    /**
     * Valida los datos del tratamiento
     */
    public void validarTratamiento(TratamientoOdontologico tratamiento) {
        if (tratamiento.getNombre() == null || tratamiento.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del tratamiento es requerido");
        }

        if (tratamiento.getCosto() == null) {
            throw new IllegalArgumentException("El costo es requerido");
        }

        if (tratamiento.getCosto().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El costo debe ser mayor a 0");
        }

        if (tratamiento.getDuracionMinutos() == null) {
            throw new IllegalArgumentException("La duración es requerida");
        }

        if (tratamiento.getDuracionMinutos() <= 0) {
            throw new IllegalArgumentException("La duración debe ser mayor a 0 minutos");
        }

        // Validar duración máxima razonable (por ejemplo, 8 horas = 480 minutos)
        if (tratamiento.getDuracionMinutos() > 480) {
            throw new IllegalArgumentException("La duración no puede exceder 8 horas (480 minutos)");
        }

        // Validar costo máximo razonable
        if (tratamiento.getCosto().compareTo(new BigDecimal("100000")) > 0) {
            throw new IllegalArgumentException("El costo no puede exceder Q 100,000.00");
        }
    }

    /**
     * Obtiene estadísticas de tratamientos
     */
    public TratamientoEstadisticas obtenerEstadisticas() {
        long total = contarTotal();
        long activos = contarActivos();
        
        Object[] estadisticasPrecios = tratamientoRepository.getEstadisticasPrecios();
        BigDecimal precioMinimo = (BigDecimal) estadisticasPrecios[0];
        BigDecimal precioMaximo = (BigDecimal) estadisticasPrecios[1];
        BigDecimal precioPromedio = (BigDecimal) estadisticasPrecios[2];
        
        Object[] estadisticasDuracion = tratamientoRepository.getEstadisticasDuracion();
        Integer duracionMinima = (Integer) estadisticasDuracion[0];
        Integer duracionMaxima = (Integer) estadisticasDuracion[1];
        Double duracionPromedio = (Double) estadisticasDuracion[2];

        return new TratamientoEstadisticas(total, activos, precioMinimo, precioMaximo, precioPromedio,
                                         duracionMinima, duracionMaxima, duracionPromedio);
    }

    /**
     * Clase interna para estadísticas de tratamientos
     */
    public static class TratamientoEstadisticas {
        private final long totalTratamientos;
        private final long activos;
        private final BigDecimal precioMinimo;
        private final BigDecimal precioMaximo;
        private final BigDecimal precioPromedio;
        private final Integer duracionMinima;
        private final Integer duracionMaxima;
        private final Double duracionPromedio;

        public TratamientoEstadisticas(long totalTratamientos, long activos, 
                                     BigDecimal precioMinimo, BigDecimal precioMaximo, BigDecimal precioPromedio,
                                     Integer duracionMinima, Integer duracionMaxima, Double duracionPromedio) {
            this.totalTratamientos = totalTratamientos;
            this.activos = activos;
            this.precioMinimo = precioMinimo;
            this.precioMaximo = precioMaximo;
            this.precioPromedio = precioPromedio;
            this.duracionMinima = duracionMinima;
            this.duracionMaxima = duracionMaxima;
            this.duracionPromedio = duracionPromedio;
        }

        // Getters
        public long getTotalTratamientos() { return totalTratamientos; }
        public long getActivos() { return activos; }
        public BigDecimal getPrecioMinimo() { return precioMinimo; }
        public BigDecimal getPrecioMaximo() { return precioMaximo; }
        public BigDecimal getPrecioPromedio() { return precioPromedio; }
        public Integer getDuracionMinima() { return duracionMinima; }
        public Integer getDuracionMaxima() { return duracionMaxima; }
        public Double getDuracionPromedio() { return duracionPromedio; }
    }
}