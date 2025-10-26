package com.proyectofinal.examenfinal.models;

import com.proyectofinal.examenfinal.enums.TipoArchivoClinico;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "archivo_clinico")
public class ArchivoClinico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del archivo es obligatorio")
    @Size(max = 255, message = "El nombre del archivo no puede exceder 255 caracteres")
    @Column(name = "nombre_archivo", nullable = false)
    private String nombreArchivo;

    @NotBlank(message = "El nombre original es obligatorio")
    @Size(max = 255, message = "El nombre original no puede exceder 255 caracteres")
    @Column(name = "nombre_original", nullable = false)
    private String nombreOriginal;

    @NotBlank(message = "La ruta del archivo es obligatoria")
    @Size(max = 500, message = "La ruta del archivo no puede exceder 500 caracteres")
    @Column(name = "ruta_archivo", nullable = false)
    private String rutaArchivo;

    @NotNull(message = "El tipo de archivo es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_archivo", nullable = false)
    private TipoArchivoClinico tipoArchivo;

    @NotBlank(message = "El tipo MIME es obligatorio")
    @Size(max = 100, message = "El tipo MIME no puede exceder 100 caracteres")
    @Column(name = "tipo_mime", nullable = false)
    private String tipoMime;

    @NotNull(message = "El tamaño del archivo es obligatorio")
    @Min(value = 1, message = "El tamaño del archivo debe ser mayor a 0")
    @Column(name = "tamano_bytes", nullable = false)
    private Long tamanoBytes;

    @Size(max = 500, message = "La descripción no puede exceder 500 caracteres")
    @Column(name = "descripcion")
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paciente_id", nullable = false)
    @NotNull(message = "El paciente es obligatorio")
    private Paciente paciente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_carga_id", nullable = false)
    @NotNull(message = "El usuario que carga el archivo es obligatorio")
    private Usuario usuarioCarga;

    @Column(name = "fecha_carga", nullable = false)
    private LocalDateTime fechaCarga;

    @Column(name = "activo", nullable = false)
    private Boolean activo = true;

    @Size(max = 32, message = "El hash MD5 no puede exceder 32 caracteres")
    @Column(name = "hash_md5", length = 32)
    private String hashMd5;

    @Size(max = 100, message = "Las etiquetas no pueden exceder 100 caracteres")
    @Column(name = "etiquetas")
    private String etiquetas;

    @Column(name = "fecha_eliminacion")
    private LocalDateTime fechaEliminacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_eliminacion_id")
    private Usuario usuarioEliminacion;

    @Size(max = 255, message = "El motivo de eliminación no puede exceder 255 caracteres")
    @Column(name = "motivo_eliminacion")
    private String motivoEliminacion;

    // Constructor por defecto
    public ArchivoClinico() {
        this.fechaCarga = LocalDateTime.now();
        this.activo = true;
    }

    // Constructor con parámetros básicos
    public ArchivoClinico(String nombreArchivo, String nombreOriginal, String rutaArchivo, 
                         TipoArchivoClinico tipoArchivo, String tipoMime, Long tamanoBytes, 
                         Paciente paciente, Usuario usuarioCarga) {
        this();
        this.nombreArchivo = nombreArchivo;
        this.nombreOriginal = nombreOriginal;
        this.rutaArchivo = rutaArchivo;
        this.tipoArchivo = tipoArchivo;
        this.tipoMime = tipoMime;
        this.tamanoBytes = tamanoBytes;
        this.paciente = paciente;
        this.usuarioCarga = usuarioCarga;
    }

    // Métodos de utilidad
    public String getTamanoFormateado() {
        if (tamanoBytes == null) return "0 B";
        
        String[] unidades = {"B", "KB", "MB", "GB"};
        double tamaño = tamanoBytes.doubleValue();
        int unidadIndex = 0;
        
        while (tamaño >= 1024 && unidadIndex < unidades.length - 1) {
            tamaño /= 1024;
            unidadIndex++;
        }
        
        return String.format("%.1f %s", tamaño, unidades[unidadIndex]);
    }

    public boolean esImagen() {
        return tipoArchivo == TipoArchivoClinico.IMAGEN || 
               tipoArchivo == TipoArchivoClinico.RADIOGRAFIA ||
               tipoMime.startsWith("image/");
    }

    public boolean esPdf() {
        return "application/pdf".equals(tipoMime);
    }

    public String getExtension() {
        if (nombreOriginal != null && nombreOriginal.contains(".")) {
            return nombreOriginal.substring(nombreOriginal.lastIndexOf(".") + 1).toLowerCase();
        }
        return "";
    }

    public void marcarComoEliminado(Usuario usuario, String motivo) {
        this.activo = false;
        this.fechaEliminacion = LocalDateTime.now();
        this.usuarioEliminacion = usuario;
        this.motivoEliminacion = motivo;
    }

    public void restaurar() {
        this.activo = true;
        this.fechaEliminacion = null;
        this.usuarioEliminacion = null;
        this.motivoEliminacion = null;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombreArchivo() {
        return nombreArchivo;
    }

    public void setNombreArchivo(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }

    public String getNombreOriginal() {
        return nombreOriginal;
    }

    public void setNombreOriginal(String nombreOriginal) {
        this.nombreOriginal = nombreOriginal;
    }

    public String getRutaArchivo() {
        return rutaArchivo;
    }

    public void setRutaArchivo(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }

    public TipoArchivoClinico getTipoArchivo() {
        return tipoArchivo;
    }

    public void setTipoArchivo(TipoArchivoClinico tipoArchivo) {
        this.tipoArchivo = tipoArchivo;
    }

    public String getTipoMime() {
        return tipoMime;
    }

    public void setTipoMime(String tipoMime) {
        this.tipoMime = tipoMime;
    }

    public Long getTamanoBytes() {
        return tamanoBytes;
    }

    public void setTamanoBytes(Long tamanoBytes) {
        this.tamanoBytes = tamanoBytes;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public Usuario getUsuarioCarga() {
        return usuarioCarga;
    }

    public void setUsuarioCarga(Usuario usuarioCarga) {
        this.usuarioCarga = usuarioCarga;
    }

    public LocalDateTime getFechaCarga() {
        return fechaCarga;
    }

    public void setFechaCarga(LocalDateTime fechaCarga) {
        this.fechaCarga = fechaCarga;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public String getHashMd5() {
        return hashMd5;
    }

    public void setHashMd5(String hashMd5) {
        this.hashMd5 = hashMd5;
    }

    public String getEtiquetas() {
        return etiquetas;
    }

    public void setEtiquetas(String etiquetas) {
        this.etiquetas = etiquetas;
    }

    public LocalDateTime getFechaEliminacion() {
        return fechaEliminacion;
    }

    public void setFechaEliminacion(LocalDateTime fechaEliminacion) {
        this.fechaEliminacion = fechaEliminacion;
    }

    public Usuario getUsuarioEliminacion() {
        return usuarioEliminacion;
    }

    public void setUsuarioEliminacion(Usuario usuarioEliminacion) {
        this.usuarioEliminacion = usuarioEliminacion;
    }

    public String getMotivoEliminacion() {
        return motivoEliminacion;
    }

    public void setMotivoEliminacion(String motivoEliminacion) {
        this.motivoEliminacion = motivoEliminacion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ArchivoClinico)) return false;
        ArchivoClinico that = (ArchivoClinico) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "ArchivoClinico{" +
                "id=" + id +
                ", nombreOriginal='" + nombreOriginal + '\'' +
                ", tipoArchivo=" + tipoArchivo +
                ", tamanoBytes=" + tamanoBytes +
                ", fechaCarga=" + fechaCarga +
                ", activo=" + activo +
                '}';
    }
}