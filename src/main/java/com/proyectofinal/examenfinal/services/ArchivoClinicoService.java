package com.proyectofinal.examenfinal.services;

import com.proyectofinal.examenfinal.models.*;
import com.proyectofinal.examenfinal.enums.TipoArchivoClinico;
import com.proyectofinal.examenfinal.repositories.ArchivoClinicoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.primefaces.model.file.UploadedFile;
import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.Arrays;

@ApplicationScoped
public class ArchivoClinicoService {

    @Inject
    private ArchivoClinicoRepository archivoClinicoRepository;

    // Configuración de archivos
    private static final String DIRECTORIO_BASE = System.getProperty("user.home") + "/clinica-archivos";
    private static final long TAMAÑO_MAXIMO_ARCHIVO = 10 * 1024 * 1024; // 10 MB
    private static final List<String> TIPOS_MIME_PERMITIDOS = Arrays.asList(
        "image/jpeg", "image/png", "image/gif", "image/bmp", "image/tiff",
        "application/pdf", "application/msword", 
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "text/plain", "application/rtf"
    );

    @Transactional
    public ArchivoClinico subirArchivo(UploadedFile archivo, TipoArchivoClinico tipoArchivo, 
                                     String descripcion, String etiquetas, 
                                     Paciente paciente, Usuario usuarioCarga) throws Exception {
        
        System.out.println("ArchivoClinicoService: Iniciando subida de archivo...");
        System.out.println("ArchivoClinicoService: Archivo: " + archivo.getFileName() + " (" + archivo.getSize() + " bytes)");
        System.out.println("ArchivoClinicoService: Tipo: " + tipoArchivo);
        System.out.println("ArchivoClinicoService: Paciente: " + paciente.getNombreCompleto());
        
        // Validaciones
        validarArchivo(archivo);
        
        // Crear directorio si no existe
        crearDirectorioSiNoExiste();
        
        // Generar nombre único para el archivo
        String nombreUnico = generarNombreUnico(archivo.getFileName());
        String rutaCompleta = DIRECTORIO_BASE + File.separator + nombreUnico;
        
        // Calcular hash MD5
        byte[] contenidoArchivo = archivo.getContent();
        String hashMd5 = calcularHashMd5(contenidoArchivo);
        
        // Verificar si ya existe un archivo con el mismo hash
        if (archivoClinicoRepository.existeArchivoPorHash(hashMd5)) {
            throw new IllegalStateException("Ya existe un archivo idéntico en el sistema");
        }
        
        // Guardar archivo físico
        try (FileOutputStream fos = new FileOutputStream(rutaCompleta)) {
            fos.write(contenidoArchivo);
        }
        
        // Crear entidad ArchivoClinico
        ArchivoClinico archivoClinico = new ArchivoClinico();
        archivoClinico.setNombreArchivo(nombreUnico);
        archivoClinico.setNombreOriginal(archivo.getFileName());
        archivoClinico.setRutaArchivo(rutaCompleta);
        archivoClinico.setTipoArchivo(tipoArchivo);
        archivoClinico.setTipoMime(archivo.getContentType());
        archivoClinico.setTamanoBytes((long) archivo.getSize());
        archivoClinico.setDescripcion(descripcion);
        archivoClinico.setEtiquetas(etiquetas);
        archivoClinico.setPaciente(paciente);
        archivoClinico.setUsuarioCarga(usuarioCarga);
        archivoClinico.setHashMd5(hashMd5);
        
        System.out.println("ArchivoClinicoService: Guardando en base de datos...");
        ArchivoClinico resultado = archivoClinicoRepository.save(archivoClinico);
        System.out.println("ArchivoClinicoService: Archivo guardado con ID: " + resultado.getId());
        
        return resultado;
    }

    public byte[] descargarArchivo(Long archivoId) throws Exception {
        ArchivoClinico archivo = archivoClinicoRepository.find(archivoId);
        if (archivo == null || !archivo.getActivo()) {
            throw new IllegalArgumentException("Archivo no encontrado o inactivo");
        }
        
        Path rutaArchivo = Paths.get(archivo.getRutaArchivo());
        if (!Files.exists(rutaArchivo)) {
            throw new FileNotFoundException("El archivo físico no existe: " + archivo.getRutaArchivo());
        }
        
        return Files.readAllBytes(rutaArchivo);
    }

    @Transactional
    public ArchivoClinico eliminarArchivo(Long archivoId, Usuario usuario, String motivo) {
        ArchivoClinico archivo = archivoClinicoRepository.find(archivoId);
        if (archivo == null) {
            throw new IllegalArgumentException("Archivo no encontrado");
        }
        
        if (!archivo.getActivo()) {
            throw new IllegalStateException("El archivo ya está eliminado");
        }
        
        archivo.marcarComoEliminado(usuario, motivo);
        return archivoClinicoRepository.save(archivo);
    }

    @Transactional
    public ArchivoClinico restaurarArchivo(Long archivoId) {
        ArchivoClinico archivo = archivoClinicoRepository.find(archivoId);
        if (archivo == null) {
            throw new IllegalArgumentException("Archivo no encontrado");
        }
        
        if (archivo.getActivo()) {
            throw new IllegalStateException("El archivo no está eliminado");
        }
        
        archivo.restaurar();
        return archivoClinicoRepository.save(archivo);
    }

    @Transactional
    public ArchivoClinico actualizarMetadatos(Long archivoId, String descripcion, String etiquetas, 
                                            TipoArchivoClinico tipoArchivo) {
        System.out.println("ArchivoClinicoService: Actualizando metadatos para archivo ID: " + archivoId);
        
        ArchivoClinico archivo = archivoClinicoRepository.find(archivoId);
        if (archivo == null) {
            System.out.println("ArchivoClinicoService: Error - Archivo no encontrado");
            throw new IllegalArgumentException("Archivo no encontrado");
        }
        
        if (!archivo.getActivo()) {
            System.out.println("ArchivoClinicoService: Error - Archivo no activo");
            throw new IllegalStateException("No se pueden actualizar archivos eliminados");
        }
        
        System.out.println("ArchivoClinicoService: Valores anteriores - descripcion: " + archivo.getDescripcion() + 
                          ", etiquetas: " + archivo.getEtiquetas() + ", tipo: " + archivo.getTipoArchivo());
        
        archivo.setDescripcion(descripcion);
        archivo.setEtiquetas(etiquetas);
        archivo.setTipoArchivo(tipoArchivo);
        
        System.out.println("ArchivoClinicoService: Valores nuevos - descripcion: " + descripcion + 
                          ", etiquetas: " + etiquetas + ", tipo: " + tipoArchivo);
        
        ArchivoClinico resultado = archivoClinicoRepository.save(archivo);
        System.out.println("ArchivoClinicoService: Metadatos actualizados exitosamente");
        
        return resultado;
    }

    public void eliminarArchivoFisico(Long archivoId) throws Exception {
        ArchivoClinico archivo = archivoClinicoRepository.find(archivoId);
        if (archivo == null) {
            throw new IllegalArgumentException("Archivo no encontrado");
        }
        
        Path rutaArchivo = Paths.get(archivo.getRutaArchivo());
        if (Files.exists(rutaArchivo)) {
            Files.delete(rutaArchivo);
        }
    }

    private void validarArchivo(UploadedFile archivo) throws Exception {
        System.out.println("ArchivoClinicoService: Validando archivo...");
        
        if (archivo == null) {
            System.out.println("ArchivoClinicoService: Error - Archivo es null");
            throw new IllegalArgumentException("No se ha seleccionado ningún archivo");
        }
        
        if (archivo.getSize() == 0) {
            System.out.println("ArchivoClinicoService: Error - Archivo vacío");
            throw new IllegalArgumentException("El archivo está vacío");
        }
        
        System.out.println("ArchivoClinicoService: Tamaño del archivo: " + archivo.getSize() + " bytes");
        
        if (archivo.getSize() > TAMAÑO_MAXIMO_ARCHIVO) {
            System.out.println("ArchivoClinicoService: Error - Archivo demasiado grande");
            throw new IllegalArgumentException("El archivo excede el tamaño máximo permitido de " + 
                (TAMAÑO_MAXIMO_ARCHIVO / 1024 / 1024) + " MB");
        }
        
        String tipoMime = archivo.getContentType();
        System.out.println("ArchivoClinicoService: Tipo MIME: " + tipoMime);
        
        if (tipoMime == null || !TIPOS_MIME_PERMITIDOS.contains(tipoMime.toLowerCase())) {
            System.out.println("ArchivoClinicoService: Error - Tipo MIME no permitido: " + tipoMime);
            throw new IllegalArgumentException("Tipo de archivo no permitido: " + tipoMime + 
                ". Tipos permitidos: " + String.join(", ", TIPOS_MIME_PERMITIDOS));
        }
        
        String nombreArchivo = archivo.getFileName();
        System.out.println("ArchivoClinicoService: Nombre del archivo: " + nombreArchivo);
        
        if (nombreArchivo == null || nombreArchivo.trim().isEmpty()) {
            System.out.println("ArchivoClinicoService: Error - Nombre de archivo inválido");
            throw new IllegalArgumentException("El nombre del archivo es inválido");
        }
        
        // Validar extensión
        String extension = obtenerExtension(nombreArchivo);
        System.out.println("ArchivoClinicoService: Extensión: " + extension);
        
        if (!esExtensionPermitida(extension)) {
            System.out.println("ArchivoClinicoService: Error - Extensión no permitida: " + extension);
            throw new IllegalArgumentException("Extensión de archivo no permitida: " + extension);
        }
        
        System.out.println("ArchivoClinicoService: Validación completada exitosamente");
    }

    private void crearDirectorioSiNoExiste() throws IOException {
        Path directorio = Paths.get(DIRECTORIO_BASE);
        System.out.println("ArchivoClinicoService: Verificando directorio: " + DIRECTORIO_BASE);
        
        if (!Files.exists(directorio)) {
            System.out.println("ArchivoClinicoService: Creando directorio: " + DIRECTORIO_BASE);
            Files.createDirectories(directorio);
            System.out.println("ArchivoClinicoService: Directorio creado exitosamente");
        } else {
            System.out.println("ArchivoClinicoService: Directorio ya existe");
        }
        
        // Verificar permisos de escritura
        if (!Files.isWritable(directorio)) {
            throw new IOException("No se tienen permisos de escritura en el directorio: " + DIRECTORIO_BASE);
        }
    }

    private String generarNombreUnico(String nombreOriginal) {
        String extension = obtenerExtension(nombreOriginal);
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String uuid = UUID.randomUUID().toString().substring(0, 8);
        return timestamp + "_" + uuid + "." + extension;
    }

    private String obtenerExtension(String nombreArchivo) {
        if (nombreArchivo != null && nombreArchivo.contains(".")) {
            return nombreArchivo.substring(nombreArchivo.lastIndexOf(".") + 1).toLowerCase();
        }
        return "";
    }

    private boolean esExtensionPermitida(String extension) {
        List<String> extensionesPermitidas = Arrays.asList(
            "jpg", "jpeg", "png", "gif", "bmp", "tiff", "tif",
            "pdf", "doc", "docx", "txt", "rtf"
        );
        return extensionesPermitidas.contains(extension.toLowerCase());
    }

    private String calcularHashMd5(byte[] contenido) throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] hash = md.digest(contenido);
        StringBuilder sb = new StringBuilder();
        for (byte b : hash) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    // Métodos de consulta
    public List<ArchivoClinico> buscarPorPaciente(Long pacienteId) {
        return archivoClinicoRepository.buscarPorPaciente(pacienteId);
    }

    public List<ArchivoClinico> buscarPorPacienteYTipo(Long pacienteId, TipoArchivoClinico tipoArchivo) {
        return archivoClinicoRepository.buscarPorPacienteYTipo(pacienteId, tipoArchivo);
    }

    public List<ArchivoClinico> buscarPorTipo(TipoArchivoClinico tipoArchivo) {
        return archivoClinicoRepository.buscarPorTipo(tipoArchivo);
    }

    public List<ArchivoClinico> buscarPorEtiquetas(String etiqueta) {
        return archivoClinicoRepository.buscarPorEtiquetas(etiqueta);
    }

    public List<ArchivoClinico> buscarPorNombreArchivo(String nombreArchivo) {
        return archivoClinicoRepository.buscarPorNombreArchivo(nombreArchivo);
    }

    public List<ArchivoClinico> buscarPorPeriodo(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        return archivoClinicoRepository.buscarPorPeriodo(fechaInicio, fechaFin);
    }

    public List<ArchivoClinico> buscarArchivosRecientes(int limite) {
        return archivoClinicoRepository.buscarArchivosRecientes(limite);
    }

    public List<ArchivoClinico> buscarArchivosEliminados() {
        return archivoClinicoRepository.buscarArchivosEliminados();
    }

    public Long contarPorPaciente(Long pacienteId) {
        return archivoClinicoRepository.contarPorPaciente(pacienteId);
    }

    public Long calcularTamanoTotalPorPaciente(Long pacienteId) {
        return archivoClinicoRepository.calcularTamanoTotalPorPaciente(pacienteId);
    }

    public List<Object[]> obtenerEstadisticasPorTipo() {
        return archivoClinicoRepository.obtenerEstadisticasPorTipo();
    }

    public ArchivoClinico buscarPorId(Long id) {
        return archivoClinicoRepository.find(id);
    }

    public List<ArchivoClinico> listarTodos() {
        return archivoClinicoRepository.findAll();
    }

    // Métodos de utilidad
    public String formatearTamano(Long bytes) {
        if (bytes == null || bytes == 0) return "0 B";
        
        String[] unidades = {"B", "KB", "MB", "GB"};
        double tamaño = bytes.doubleValue();
        int unidadIndex = 0;
        
        while (tamaño >= 1024 && unidadIndex < unidades.length - 1) {
            tamaño /= 1024;
            unidadIndex++;
        }
        
        return String.format("%.1f %s", tamaño, unidades[unidadIndex]);
    }

    public boolean esArchivoImagen(String tipoMime) {
        return tipoMime != null && tipoMime.startsWith("image/");
    }

    public boolean esArchivoPdf(String tipoMime) {
        return "application/pdf".equals(tipoMime);
    }
}