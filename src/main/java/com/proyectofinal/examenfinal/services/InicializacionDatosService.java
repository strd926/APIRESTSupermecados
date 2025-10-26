package com.proyectofinal.examenfinal.services;

import com.proyectofinal.examenfinal.models.EspecialidadOdontologica;
import com.proyectofinal.examenfinal.models.TratamientoOdontologico;
import com.proyectofinal.examenfinal.repositories.EspecialidadOdontologicaRepository;
import com.proyectofinal.examenfinal.repositories.TratamientoOdontologicoRepository;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.math.BigDecimal;

@ApplicationScoped
public class InicializacionDatosService {

    @Inject
    private EspecialidadOdontologicaRepository especialidadRepository;

    @Inject
    private TratamientoOdontologicoRepository tratamientoRepository;

    @PostConstruct
    public void inicializarDatos() {
        try {
            crearEspecialidadesPorDefecto();
            crearTratamientosPorDefecto();
        } catch (Exception e) {
            System.err.println("Error al inicializar datos: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void crearEspecialidadesPorDefecto() {
        // Verificar si ya existen especialidades
        if (especialidadRepository.countActivas() > 0) {
            System.out.println("Las especialidades ya están inicializadas");
            return;
        }

        System.out.println("Creando especialidades odontológicas por defecto...");

        String[] especialidades = {
            "Odontología General",
            "Ortodoncia",
            "Endodoncia",
            "Periodoncia",
            "Cirugía Oral y Maxilofacial",
            "Prostodoncia",
            "Odontopediatría",
            "Implantología",
            "Estética Dental",
            "Radiología Oral"
        };

        String[] descripciones = {
            "Atención dental integral y preventiva",
            "Corrección de malposiciones dentales y maxilares",
            "Tratamiento de conductos radiculares",
            "Tratamiento de enfermedades de las encías",
            "Cirugías de boca, dientes y maxilares",
            "Rehabilitación con prótesis dentales",
            "Odontología especializada en niños",
            "Colocación de implantes dentales",
            "Mejora de la apariencia dental",
            "Diagnóstico por imágenes dentales"
        };

        for (int i = 0; i < especialidades.length; i++) {
            try {
                EspecialidadOdontologica especialidad = new EspecialidadOdontologica();
                especialidad.setNombre(especialidades[i]);
                especialidad.setDescripcion(descripciones[i]);
                especialidad.setActivo(true);
                
                especialidadRepository.save(especialidad);
                System.out.println("Especialidad creada: " + especialidades[i]);
            } catch (Exception e) {
                System.err.println("Error al crear especialidad " + especialidades[i] + ": " + e.getMessage());
            }
        }

        System.out.println("Especialidades odontológicas inicializadas correctamente");
    }

    private void crearTratamientosPorDefecto() {
        // Verificar si ya existen tratamientos
        if (tratamientoRepository.countActivos() > 0) {
            System.out.println("Los tratamientos ya están inicializados");
            return;
        }

        System.out.println("Creando tratamientos odontológicos por defecto...");

        // Obtener especialidades para asignar a los tratamientos
        EspecialidadOdontologica general = especialidadRepository.findByNombreContaining("General").stream().findFirst().orElse(null);
        EspecialidadOdontologica ortodoncia = especialidadRepository.findByNombreContaining("Ortodoncia").stream().findFirst().orElse(null);
        EspecialidadOdontologica endodoncia = especialidadRepository.findByNombreContaining("Endodoncia").stream().findFirst().orElse(null);
        EspecialidadOdontologica cirugia = especialidadRepository.findByNombreContaining("Cirugía").stream().findFirst().orElse(null);
        EspecialidadOdontologica estetica = especialidadRepository.findByNombreContaining("Estética").stream().findFirst().orElse(null);

        // Tratamientos por defecto
        Object[][] tratamientos = {
            // {nombre, descripcion, duracion, costo, especialidad}
            {"Limpieza Dental", "Profilaxis y limpieza dental completa", 45, new BigDecimal("150.00"), general},
            {"Consulta General", "Evaluación y diagnóstico dental", 30, new BigDecimal("100.00"), general},
            {"Empaste Dental", "Restauración con resina compuesta", 60, new BigDecimal("200.00"), general},
            {"Extracción Simple", "Extracción de pieza dental simple", 30, new BigDecimal("180.00"), cirugia},
            {"Extracción Compleja", "Extracción quirúrgica de pieza dental", 90, new BigDecimal("350.00"), cirugia},
            {"Tratamiento de Conducto", "Endodoncia completa", 120, new BigDecimal("800.00"), endodoncia},
            {"Corona Dental", "Corona de porcelana o metal-porcelana", 90, new BigDecimal("1200.00"), general},
            {"Brackets Metálicos", "Ortodoncia con brackets convencionales", 60, new BigDecimal("3500.00"), ortodoncia},
            {"Brackets Estéticos", "Ortodoncia con brackets de cerámica", 60, new BigDecimal("4500.00"), ortodoncia},
            {"Blanqueamiento Dental", "Blanqueamiento profesional en consultorio", 90, new BigDecimal("600.00"), estetica},
            {"Carillas de Porcelana", "Carillas estéticas de porcelana", 120, new BigDecimal("1800.00"), estetica},
            {"Implante Dental", "Colocación de implante titanio", 90, new BigDecimal("2500.00"), cirugia},
            {"Puente Dental", "Puente fijo de 3 piezas", 120, new BigDecimal("2200.00"), general},
            {"Prótesis Parcial", "Prótesis removible parcial", 60, new BigDecimal("1500.00"), general},
            {"Prótesis Total", "Prótesis completa superior o inferior", 90, new BigDecimal("2800.00"), general}
        };

        for (Object[] datos : tratamientos) {
            try {
                TratamientoOdontologico tratamiento = new TratamientoOdontologico();
                tratamiento.setNombre((String) datos[0]);
                tratamiento.setDescripcion((String) datos[1]);
                tratamiento.setDuracionMinutos((Integer) datos[2]);
                tratamiento.setCosto((BigDecimal) datos[3]);
                tratamiento.setEspecialidad((EspecialidadOdontologica) datos[4]);
                tratamiento.setActivo(true);
                
                tratamientoRepository.save(tratamiento);
                System.out.println("Tratamiento creado: " + datos[0]);
            } catch (Exception e) {
                System.err.println("Error al crear tratamiento " + datos[0] + ": " + e.getMessage());
            }
        }

        System.out.println("Tratamientos odontológicos inicializados correctamente");
    }
}