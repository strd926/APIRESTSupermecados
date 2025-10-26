package com.proyectofinal.examenfinal.controllers;

import com.proyectofinal.examenfinal.models.*;
import com.proyectofinal.examenfinal.enums.TipoArchivoClinico;
import com.proyectofinal.examenfinal.services.ArchivoClinicoService;
import com.proyectofinal.examenfinal.services.PacienteService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletResponse;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

@Named
@ViewScoped
public class ArchivoClinicoBean implements Serializable {

    @Inject
    private ArchivoClinicoService archivoClinicoService;
    
    @Inject
    private PacienteService pacienteService;

    private List<ArchivoClinico> archivos;
    private List<ArchivoClinico> archivosFiltrados;
    private ArchivoClinico archivoSeleccionado;
    
    // Para subir archivos
    private Long pacienteSeleccionadoId;
    private TipoArchivoClinico tipoArchivoSeleccionado;
    private String descripcionArchivo;
    private String etiquetasArchivo;
    private jakarta.servlet.http.Part archivoSubido;
    private UploadedFile uploadedFile;
    
    // Para editar metadatos
    private String nuevaDescripcion;
    private String nuevasEtiquetas;
    private TipoArchivoClinico nuevoTipoArchivo;
    
    // Para eliminar archivos
    private String motivoEliminacion;
    
    // Filtros
    private Long pacienteFiltroId;
    private TipoArchivoClinico tipoArchivoFiltro;
    private String etiquetasFiltro;
    private String nombreArchivoFiltro;
    private LocalDateTime fechaInicioFiltro;
    private LocalDateTime fechaFinFiltro;
    private Boolean soloEliminadosFiltro = false;
    
    // Búsqueda rápida
    private String busquedaRapida;
    
    // Listas para dropdowns
    private List<Paciente> pacientes;

    @PostConstruct
    public void init() {
        System.out.println("ArchivoClinicoBean: Iniciando @PostConstruct...");
        cargarArchivos();
        cargarPacientes();
        inicializarObjetos();
        System.out.println("ArchivoClinicoBean: @PostConstruct completado");
    }

    private void inicializarObjetos() {
        descripcionArchivo = "";
        etiquetasArchivo = "";
        motivoEliminacion = "";
    }
    
    private Usuario obtenerUsuarioActual() {
        // TODO: Implementar obtención del usuario de la sesión
        // Por ahora retornamos un usuario dummy
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombreCompleto("Usuario Sistema");
        usuario.setEmail("sistema@clinica.com");
        return usuario;
    }

    public void cargarArchivos() {
        try {
            System.out.println("ArchivoClinicoBean: Iniciando carga de archivos...");
            if (soloEliminadosFiltro) {
                archivos = archivoClinicoService.buscarArchivosEliminados();
            } else {
                archivos = archivoClinicoService.listarTodos();
                // Filtrar solo activos si no se muestran eliminados
                archivos.removeIf(archivo -> !archivo.getActivo());
            }
            System.out.println("ArchivoClinicoBean: Archivos cargados: " + (archivos != null ? archivos.size() : "null"));
            archivosFiltrados = new ArrayList<>(archivos);
        } catch (Exception e) {
            System.err.println("ArchivoClinicoBean: Error al cargar archivos: " + e.getMessage());
            e.printStackTrace();
            mostrarMensajeError("Error al cargar archivos: " + e.getMessage());
            archivos = new ArrayList<>();
            archivosFiltrados = new ArrayList<>();
        }
    }
    
    public void cargarPacientes() {
        try {
            pacientes = pacienteService.obtenerTodos();
        } catch (Exception e) {
            mostrarMensajeError("Error al cargar pacientes: " + e.getMessage());
            pacientes = new ArrayList<>();
        }
    }

    public void onFileUpload(FileUploadEvent event) {
        try {
            System.out.println("ArchivoClinicoBean: Iniciando subida de archivo...");
            System.out.println("ArchivoClinicoBean: DEBUG - pacienteSeleccionadoId = " + pacienteSeleccionadoId);
            System.out.println("ArchivoClinicoBean: DEBUG - tipoArchivoSeleccionado = " + tipoArchivoSeleccionado);
            System.out.println("ArchivoClinicoBean: DEBUG - descripcionArchivo = " + descripcionArchivo);
            System.out.println("ArchivoClinicoBean: DEBUG - etiquetasArchivo = " + etiquetasArchivo);
            
            // Validaciones previas
            if (pacienteSeleccionadoId == null) {
                System.out.println("ArchivoClinicoBean: Error - Paciente no seleccionado");
                mostrarMensajeError("Debe seleccionar un paciente");
                return;
            }
            
            if (tipoArchivoSeleccionado == null) {
                System.out.println("ArchivoClinicoBean: Error - Tipo de archivo no seleccionado");
                mostrarMensajeError("Debe seleccionar el tipo de archivo");
                return;
            }
            
            UploadedFile archivo = event.getFile();
            if (archivo == null || archivo.getSize() == 0) {
                System.out.println("ArchivoClinicoBean: Error - Archivo vacío o nulo");
                mostrarMensajeError("Debe seleccionar un archivo válido");
                return;
            }
            
            System.out.println("ArchivoClinicoBean: Archivo recibido: " + archivo.getFileName() + " (" + archivo.getSize() + " bytes)");
            System.out.println("ArchivoClinicoBean: Buscando paciente con ID: " + pacienteSeleccionadoId);
            
            Paciente paciente = pacienteService.obtenerPorId(pacienteSeleccionadoId);
            if (paciente == null) {
                System.out.println("ArchivoClinicoBean: Error - Paciente no encontrado");
                mostrarMensajeError("Paciente no encontrado");
                return;
            }
            
            System.out.println("ArchivoClinicoBean: Paciente encontrado: " + paciente.getNombreCompleto());
            
            Usuario usuarioActual = obtenerUsuarioActual();
            
            ArchivoClinico archivoGuardado = archivoClinicoService.subirArchivo(
                archivo, 
                tipoArchivoSeleccionado, 
                descripcionArchivo != null ? descripcionArchivo : "", 
                etiquetasArchivo != null ? etiquetasArchivo : "", 
                paciente, 
                usuarioActual
            );
            
            System.out.println("ArchivoClinicoBean: Archivo guardado exitosamente con ID: " + archivoGuardado.getId());
            mostrarMensajeExito("Archivo subido exitosamente: " + archivoGuardado.getNombreOriginal());
            
            cargarArchivos();
            limpiarFormularioSubida();
            
        } catch (IllegalArgumentException e) {
            System.err.println("ArchivoClinicoBean: Error de validación: " + e.getMessage());
            mostrarMensajeError("Error de validación: " + e.getMessage());
        } catch (IllegalStateException e) {
            System.err.println("ArchivoClinicoBean: Error de estado: " + e.getMessage());
            mostrarMensajeError("Error: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("ArchivoClinicoBean: Error inesperado al subir archivo: " + e.getMessage());
            e.printStackTrace();
            mostrarMensajeError("Error inesperado al subir archivo. Por favor, intente nuevamente.");
        }
    }

    public void descargarArchivo(ArchivoClinico archivo) {
        try {
            byte[] contenido = archivoClinicoService.descargarArchivo(archivo.getId());
            
            FacesContext facesContext = FacesContext.getCurrentInstance();
            HttpServletResponse response = (HttpServletResponse) facesContext.getExternalContext().getResponse();
            
            response.setContentType(archivo.getTipoMime());
            response.setContentLength(contenido.length);
            response.setHeader("Content-Disposition", "attachment; filename=\"" + archivo.getNombreOriginal() + "\"");
            
            try (OutputStream output = response.getOutputStream()) {
                output.write(contenido);
                output.flush();
            }
            
            facesContext.responseComplete();
            
        } catch (Exception e) {
            mostrarMensajeError("Error al descargar archivo: " + e.getMessage());
        }
    }

    public void visualizarArchivo(ArchivoClinico archivo) {
        try {
            if (!archivo.esImagen() && !archivo.esPdf()) {
                mostrarMensajeError("Este tipo de archivo no se puede visualizar en el navegador");
                return;
            }
            
            byte[] contenido = archivoClinicoService.descargarArchivo(archivo.getId());
            
            FacesContext facesContext = FacesContext.getCurrentInstance();
            HttpServletResponse response = (HttpServletResponse) facesContext.getExternalContext().getResponse();
            
            response.setContentType(archivo.getTipoMime());
            response.setContentLength(contenido.length);
            response.setHeader("Content-Disposition", "inline; filename=\"" + archivo.getNombreOriginal() + "\"");
            
            try (OutputStream output = response.getOutputStream()) {
                output.write(contenido);
                output.flush();
            }
            
            facesContext.responseComplete();
            
        } catch (Exception e) {
            mostrarMensajeError("Error al visualizar archivo: " + e.getMessage());
        }
    }

    public void probarValores() {
        System.out.println("ArchivoClinicoBean: === PROBANDO VALORES ===");
        System.out.println("ArchivoClinicoBean: pacienteSeleccionadoId = " + pacienteSeleccionadoId);
        System.out.println("ArchivoClinicoBean: tipoArchivoSeleccionado = " + tipoArchivoSeleccionado);
        System.out.println("ArchivoClinicoBean: descripcionArchivo = " + descripcionArchivo);
        System.out.println("ArchivoClinicoBean: etiquetasArchivo = " + etiquetasArchivo);
        System.out.println("ArchivoClinicoBean: pacientes.size() = " + (pacientes != null ? pacientes.size() : "null"));
        
        // Probar creación de directorio
        try {
            String directorioBase = System.getProperty("user.home") + "/clinica-archivos";
            System.out.println("ArchivoClinicoBean: Directorio base: " + directorioBase);
            
            java.nio.file.Path directorio = java.nio.file.Paths.get(directorioBase);
            if (!java.nio.file.Files.exists(directorio)) {
                java.nio.file.Files.createDirectories(directorio);
                System.out.println("ArchivoClinicoBean: Directorio creado exitosamente");
            } else {
                System.out.println("ArchivoClinicoBean: Directorio ya existe");
            }
            
            mostrarMensajeExito("Directorio verificado: " + directorioBase);
        } catch (Exception e) {
            System.err.println("ArchivoClinicoBean: Error al crear directorio: " + e.getMessage());
            mostrarMensajeError("Error al crear directorio: " + e.getMessage());
        }
        
        if (pacienteSeleccionadoId != null) {
            mostrarMensajeExito("Paciente seleccionado: ID " + pacienteSeleccionadoId);
        } else {
            mostrarMensajeError("No hay paciente seleccionado");
        }
    }

    public void seleccionarArchivo(ArchivoClinico archivo) {
        System.out.println("ArchivoClinicoBean: Seleccionando archivo: " + (archivo != null ? archivo.getNombreOriginal() : "null"));
        this.archivoSeleccionado = archivo;
        if (archivo != null) {
            this.nuevaDescripcion = archivo.getDescripcion() != null ? archivo.getDescripcion() : "";
            this.nuevasEtiquetas = archivo.getEtiquetas() != null ? archivo.getEtiquetas() : "";
            this.nuevoTipoArchivo = archivo.getTipoArchivo();
            System.out.println("ArchivoClinicoBean: Archivo seleccionado correctamente");
            System.out.println("ArchivoClinicoBean: nuevaDescripcion = " + nuevaDescripcion);
            System.out.println("ArchivoClinicoBean: nuevasEtiquetas = " + nuevasEtiquetas);
            System.out.println("ArchivoClinicoBean: nuevoTipoArchivo = " + nuevoTipoArchivo);
        }
    }

    public void actualizarMetadatos() {
        try {
            System.out.println("ArchivoClinicoBean: Iniciando actualización de metadatos...");
            if (archivoSeleccionado == null) {
                System.out.println("ArchivoClinicoBean: Error - No hay archivo seleccionado");
                mostrarMensajeError("Debe seleccionar un archivo");
                return;
            }
            
            System.out.println("ArchivoClinicoBean: Actualizando archivo ID: " + archivoSeleccionado.getId());
            System.out.println("ArchivoClinicoBean: nuevaDescripcion: " + nuevaDescripcion);
            System.out.println("ArchivoClinicoBean: nuevasEtiquetas: " + nuevasEtiquetas);
            System.out.println("ArchivoClinicoBean: nuevoTipoArchivo: " + nuevoTipoArchivo);
            
            ArchivoClinico archivoActualizado = archivoClinicoService.actualizarMetadatos(
                archivoSeleccionado.getId(), 
                nuevaDescripcion, 
                nuevasEtiquetas, 
                nuevoTipoArchivo
            );
            
            System.out.println("ArchivoClinicoBean: Metadatos actualizados exitosamente");
            mostrarMensajeExito("Metadatos actualizados exitosamente");
            
            // Actualizar el archivo seleccionado con los nuevos datos
            this.archivoSeleccionado = archivoActualizado;
            cargarArchivos();
            
        } catch (Exception e) {
            System.err.println("ArchivoClinicoBean: Error al actualizar metadatos: " + e.getMessage());
            e.printStackTrace();
            mostrarMensajeError("Error al actualizar metadatos: " + e.getMessage());
        }
    }

    public void eliminarArchivo() {
        try {
            if (archivoSeleccionado == null) {
                mostrarMensajeError("Debe seleccionar un archivo");
                return;
            }
            
            if (motivoEliminacion == null || motivoEliminacion.trim().isEmpty()) {
                mostrarMensajeError("Debe especificar el motivo de eliminación");
                return;
            }
            
            Usuario usuarioActual = obtenerUsuarioActual();
            
            archivoClinicoService.eliminarArchivo(archivoSeleccionado.getId(), usuarioActual, motivoEliminacion);
            mostrarMensajeExito("Archivo eliminado exitosamente");
            
            cargarArchivos();
            motivoEliminacion = "";
            
        } catch (Exception e) {
            mostrarMensajeError("Error al eliminar archivo: " + e.getMessage());
        }
    }

    public void restaurarArchivo() {
        try {
            if (archivoSeleccionado == null) {
                mostrarMensajeError("Debe seleccionar un archivo");
                return;
            }
            
            archivoClinicoService.restaurarArchivo(archivoSeleccionado.getId());
            mostrarMensajeExito("Archivo restaurado exitosamente");
            
            cargarArchivos();
            
        } catch (Exception e) {
            mostrarMensajeError("Error al restaurar archivo: " + e.getMessage());
        }
    }

    public void aplicarFiltros() {
        try {
            archivosFiltrados = new ArrayList<>(archivos);
            
            // Búsqueda rápida (busca en nombre, paciente y etiquetas)
            if (busquedaRapida != null && !busquedaRapida.trim().isEmpty()) {
                String filtro = busquedaRapida.toLowerCase().trim();
                archivosFiltrados.removeIf(a -> {
                    String nombreArchivo = a.getNombreOriginal() != null ? a.getNombreOriginal().toLowerCase() : "";
                    String nombrePaciente = a.getPaciente() != null && a.getPaciente().getNombreCompleto() != null ? 
                        a.getPaciente().getNombreCompleto().toLowerCase() : "";
                    String etiquetas = a.getEtiquetas() != null ? a.getEtiquetas().toLowerCase() : "";
                    
                    return !nombreArchivo.contains(filtro) && 
                           !nombrePaciente.contains(filtro) && 
                           !etiquetas.contains(filtro);
                });
            }
            
            // Filtro por paciente
            if (pacienteFiltroId != null) {
                archivosFiltrados.removeIf(a -> !a.getPaciente().getId().equals(pacienteFiltroId));
            }
            
            // Filtro por tipo
            if (tipoArchivoFiltro != null) {
                archivosFiltrados.removeIf(a -> !a.getTipoArchivo().equals(tipoArchivoFiltro));
            }
            
            // Filtro específico por etiquetas
            if (etiquetasFiltro != null && !etiquetasFiltro.trim().isEmpty()) {
                String filtro = etiquetasFiltro.toLowerCase();
                archivosFiltrados.removeIf(a -> a.getEtiquetas() == null || 
                    !a.getEtiquetas().toLowerCase().contains(filtro));
            }
            
            // Filtro específico por nombre
            if (nombreArchivoFiltro != null && !nombreArchivoFiltro.trim().isEmpty()) {
                String filtro = nombreArchivoFiltro.toLowerCase();
                archivosFiltrados.removeIf(a -> !a.getNombreOriginal().toLowerCase().contains(filtro));
            }
            
            // Filtro por fechas
            if (fechaInicioFiltro != null) {
                archivosFiltrados.removeIf(a -> a.getFechaCarga().toLocalDate().isBefore(fechaInicioFiltro.toLocalDate()));
            }
            
            if (fechaFinFiltro != null) {
                archivosFiltrados.removeIf(a -> a.getFechaCarga().toLocalDate().isAfter(fechaFinFiltro.toLocalDate()));
            }
            
            System.out.println("ArchivoClinicoBean: Filtros aplicados. Resultados: " + archivosFiltrados.size());
            
        } catch (Exception e) {
            System.err.println("ArchivoClinicoBean: Error al aplicar filtros: " + e.getMessage());
            e.printStackTrace();
            mostrarMensajeError("Error al aplicar filtros: " + e.getMessage());
        }
    }
    
    public void buscarEnTiempoReal() {
        aplicarFiltros();
    }

    public void limpiarFiltros() {
        busquedaRapida = null;
        pacienteFiltroId = null;
        tipoArchivoFiltro = null;
        etiquetasFiltro = null;
        nombreArchivoFiltro = null;
        fechaInicioFiltro = null;
        fechaFinFiltro = null;
        soloEliminadosFiltro = false;
        cargarArchivos();
    }

    public void cambiarVistaEliminados() {
        cargarArchivos();
    }

    private void limpiarFormularioSubida() {
        pacienteSeleccionadoId = null;
        tipoArchivoSeleccionado = null;
        descripcionArchivo = "";
        etiquetasArchivo = "";
        archivoSubido = null;
        uploadedFile = null;
    }
    
    // Clase interna para adaptar Part a UploadedFile
    private static class UploadedFileWrapper implements org.primefaces.model.file.UploadedFile {
        private final jakarta.servlet.http.Part part;
        
        public UploadedFileWrapper(jakarta.servlet.http.Part part) {
            this.part = part;
        }
        
        @Override
        public String getFileName() {
            return part.getSubmittedFileName();
        }
        
        @Override
        public java.io.InputStream getInputStream() throws java.io.IOException {
            return part.getInputStream();
        }
        
        @Override
        public long getSize() {
            return part.getSize();
        }
        
        @Override
        public byte[] getContent() {
            try (java.io.InputStream is = part.getInputStream()) {
                return is.readAllBytes();
            } catch (java.io.IOException e) {
                throw new RuntimeException(e);
            }
        }
        
        @Override
        public String getContentType() {
            return part.getContentType();
        }
        
        @Override
        public void write(String fileName) throws Exception {
            part.write(fileName);
        }
        
        @Override
        public void delete() {
            try {
                part.delete();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
    
    public void prepararSubida() {
        System.out.println("ArchivoClinicoBean: Preparando formulario de subida...");
        limpiarFormularioSubida();
    }
    
    public void validarYSubir() {
        try {
            System.out.println("ArchivoClinicoBean: === VALIDANDO ANTES DE SUBIR ===");
            System.out.println("ArchivoClinicoBean: pacienteSeleccionadoId = " + pacienteSeleccionadoId);
            System.out.println("ArchivoClinicoBean: tipoArchivoSeleccionado = " + tipoArchivoSeleccionado);
            System.out.println("ArchivoClinicoBean: descripcionArchivo = " + descripcionArchivo);
            System.out.println("ArchivoClinicoBean: etiquetasArchivo = " + etiquetasArchivo);
            System.out.println("ArchivoClinicoBean: uploadedFile = " + (uploadedFile != null ? uploadedFile.getFileName() : "null"));
            
            // Validaciones
            if (pacienteSeleccionadoId == null) {
                mostrarMensajeError("Debe seleccionar un paciente");
                return;
            }
            
            if (tipoArchivoSeleccionado == null) {
                mostrarMensajeError("Debe seleccionar el tipo de archivo");
                return;
            }
            
            if (uploadedFile == null || uploadedFile.getSize() == 0) {
                mostrarMensajeError("Debe seleccionar un archivo");
                return;
            }
            
            // Buscar paciente
            Paciente paciente = pacienteService.obtenerPorId(pacienteSeleccionadoId);
            if (paciente == null) {
                mostrarMensajeError("Paciente no encontrado");
                return;
            }
            
            // Subir archivo
            Usuario usuarioActual = obtenerUsuarioActual();
            
            ArchivoClinico archivoGuardado = archivoClinicoService.subirArchivo(
                uploadedFile, 
                tipoArchivoSeleccionado, 
                descripcionArchivo != null ? descripcionArchivo : "", 
                etiquetasArchivo != null ? etiquetasArchivo : "", 
                paciente, 
                usuarioActual
            );
            
            System.out.println("ArchivoClinicoBean: Archivo guardado exitosamente con ID: " + archivoGuardado.getId());
            mostrarMensajeExito("Archivo subido exitosamente: " + archivoGuardado.getNombreOriginal());
            
            cargarArchivos();
            limpiarFormularioSubida();
            
        } catch (Exception e) {
            System.err.println("ArchivoClinicoBean: Error al subir archivo: " + e.getMessage());
            e.printStackTrace();
            mostrarMensajeError("Error al subir archivo: " + e.getMessage());
        }
    }
    
    public void limpiarFormularioEdicion() {
        archivoSeleccionado = null;
        nuevaDescripcion = "";
        nuevasEtiquetas = "";
        nuevoTipoArchivo = null;
    }

    public boolean puedeVisualizar(ArchivoClinico archivo) {
        return archivo != null && (archivo.esImagen() || archivo.esPdf());
    }

    public boolean puedeEditar(ArchivoClinico archivo) {
        return archivo != null && archivo.getActivo();
    }

    public boolean puedeEliminar(ArchivoClinico archivo) {
        return archivo != null && archivo.getActivo();
    }

    public boolean puedeRestaurar(ArchivoClinico archivo) {
        return archivo != null && !archivo.getActivo();
    }

    public String getIconoTipoArchivo(ArchivoClinico archivo) {
        if (archivo.esImagen()) {
            return "pi pi-image";
        } else if (archivo.esPdf()) {
            return "pi pi-file-pdf";
        } else {
            return "pi pi-file";
        }
    }

    private void mostrarMensajeExito(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", mensaje));
    }

    private void mostrarMensajeError(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(null, 
            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", mensaje));
    }

    // Getters y Setters
    public List<ArchivoClinico> getArchivos() { return archivos; }
    public void setArchivos(List<ArchivoClinico> archivos) { this.archivos = archivos; }

    public List<ArchivoClinico> getArchivosFiltrados() { return archivosFiltrados; }
    public void setArchivosFiltrados(List<ArchivoClinico> archivosFiltrados) { this.archivosFiltrados = archivosFiltrados; }

    public ArchivoClinico getArchivoSeleccionado() { return archivoSeleccionado; }
    public void setArchivoSeleccionado(ArchivoClinico archivoSeleccionado) { this.archivoSeleccionado = archivoSeleccionado; }

    public Long getPacienteSeleccionadoId() { return pacienteSeleccionadoId; }
    public void setPacienteSeleccionadoId(Long pacienteSeleccionadoId) { this.pacienteSeleccionadoId = pacienteSeleccionadoId; }

    public TipoArchivoClinico getTipoArchivoSeleccionado() { return tipoArchivoSeleccionado; }
    public void setTipoArchivoSeleccionado(TipoArchivoClinico tipoArchivoSeleccionado) { this.tipoArchivoSeleccionado = tipoArchivoSeleccionado; }

    public String getDescripcionArchivo() { return descripcionArchivo; }
    public void setDescripcionArchivo(String descripcionArchivo) { this.descripcionArchivo = descripcionArchivo; }

    public String getEtiquetasArchivo() { return etiquetasArchivo; }
    public void setEtiquetasArchivo(String etiquetasArchivo) { this.etiquetasArchivo = etiquetasArchivo; }

    public String getNuevaDescripcion() { return nuevaDescripcion; }
    public void setNuevaDescripcion(String nuevaDescripcion) { this.nuevaDescripcion = nuevaDescripcion; }

    public String getNuevasEtiquetas() { return nuevasEtiquetas; }
    public void setNuevasEtiquetas(String nuevasEtiquetas) { this.nuevasEtiquetas = nuevasEtiquetas; }

    public TipoArchivoClinico getNuevoTipoArchivo() { return nuevoTipoArchivo; }
    public void setNuevoTipoArchivo(TipoArchivoClinico nuevoTipoArchivo) { this.nuevoTipoArchivo = nuevoTipoArchivo; }

    public String getMotivoEliminacion() { return motivoEliminacion; }
    public void setMotivoEliminacion(String motivoEliminacion) { this.motivoEliminacion = motivoEliminacion; }

    public Long getPacienteFiltroId() { return pacienteFiltroId; }
    public void setPacienteFiltroId(Long pacienteFiltroId) { this.pacienteFiltroId = pacienteFiltroId; }

    public TipoArchivoClinico getTipoArchivoFiltro() { return tipoArchivoFiltro; }
    public void setTipoArchivoFiltro(TipoArchivoClinico tipoArchivoFiltro) { this.tipoArchivoFiltro = tipoArchivoFiltro; }

    public String getEtiquetasFiltro() { return etiquetasFiltro; }
    public void setEtiquetasFiltro(String etiquetasFiltro) { this.etiquetasFiltro = etiquetasFiltro; }

    public String getNombreArchivoFiltro() { return nombreArchivoFiltro; }
    public void setNombreArchivoFiltro(String nombreArchivoFiltro) { this.nombreArchivoFiltro = nombreArchivoFiltro; }

    public LocalDateTime getFechaInicioFiltro() { return fechaInicioFiltro; }
    public void setFechaInicioFiltro(LocalDateTime fechaInicioFiltro) { this.fechaInicioFiltro = fechaInicioFiltro; }

    public LocalDateTime getFechaFinFiltro() { return fechaFinFiltro; }
    public void setFechaFinFiltro(LocalDateTime fechaFinFiltro) { this.fechaFinFiltro = fechaFinFiltro; }

    public Boolean getSoloEliminadosFiltro() { return soloEliminadosFiltro; }
    public void setSoloEliminadosFiltro(Boolean soloEliminadosFiltro) { this.soloEliminadosFiltro = soloEliminadosFiltro; }

    public List<Paciente> getPacientes() { return pacientes; }
    public TipoArchivoClinico[] getTiposArchivo() { return TipoArchivoClinico.values(); }
    
    public String getBusquedaRapida() { return busquedaRapida; }
    public void setBusquedaRapida(String busquedaRapida) { this.busquedaRapida = busquedaRapida; }
    
    public jakarta.servlet.http.Part getArchivoSubido() { return archivoSubido; }
    public void setArchivoSubido(jakarta.servlet.http.Part archivoSubido) { this.archivoSubido = archivoSubido; }
    
    public UploadedFile getUploadedFile() { return uploadedFile; }
    public void setUploadedFile(UploadedFile uploadedFile) { this.uploadedFile = uploadedFile; }
}