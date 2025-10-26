package com.proyectofinal.examenfinal.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "odontologo")
public class Odontologo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre completo es requerido")
    @Size(max = 100, message = "El nombre completo no puede exceder 100 caracteres")
    @Column(name = "nombre_completo")
    private String nombreCompleto;

    @NotBlank(message = "El número de licencia es requerido")
    @Size(max = 50, message = "El número de licencia no puede exceder 50 caracteres")
    @Column(name = "numero_licencia", unique = true)
    private String numeroLicencia;

    @Pattern(regexp = "^\\+?\\d{8,15}$", message = "El formato del teléfono no es válido")
    @Column(name = "telefono")
    private String telefono;

    @Size(max = 100, message = "El email no puede exceder 100 caracteres")
    @Pattern(regexp = "^[A-Za-z0-9+_.-]+@(.+)$", message = "El formato del email no es válido")
    @Column(name = "email")
    private String email;

    @Column(name = "hora_inicio_jornada")
    private LocalTime horaInicioJornada;

    @Column(name = "hora_fin_jornada")
    private LocalTime horaFinJornada;

    // Almacenamos los días laborales como JSON string: ["LUNES", "MARTES", ...]
    @Column(name = "dias_laborales", length = 200)
    private String diasLaborales;

    @Column(name = "activo")
    private Boolean activo = true;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_creacion")
    private Date fechaCreacion;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_actualizacion")
    private Date fechaActualizacion;

    // Relación Many-to-Many con EspecialidadOdontologica
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "odontologo_especialidad",
        joinColumns = @JoinColumn(name = "odontologo_id"),
        inverseJoinColumns = @JoinColumn(name = "especialidad_id")
    )
    private List<EspecialidadOdontologica> especialidades = new ArrayList<>();

    // Relaciones futuras (se implementarán cuando creemos las otras entidades)
    // @OneToMany(mappedBy = "odontologo", fetch = FetchType.LAZY)
    // private List<Cita> citas = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        fechaCreacion = new Date();
        fechaActualizacion = new Date();
    }

    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = new Date();
    }

    // Constructors
    public Odontologo() {}

    public Odontologo(String nombreCompleto, String numeroLicencia) {
        this.nombreCompleto = nombreCompleto;
        this.numeroLicencia = numeroLicencia;
    }

    // Métodos de utilidad
    public boolean estaActivo() {
        return activo != null && activo;
    }

    public boolean tieneEspecialidades() {
        return especialidades != null && !especialidades.isEmpty();
    }

    public boolean tieneHorarioCompleto() {
        return horaInicioJornada != null && horaFinJornada != null;
    }

    public String getNombreCorto() {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            return "";
        }
        String[] partes = nombreCompleto.trim().split("\\s+");
        if (partes.length >= 2) {
            return "Dr. " + partes[0] + " " + partes[partes.length - 1];
        }
        return "Dr. " + partes[0];
    }

    public void agregarEspecialidad(EspecialidadOdontologica especialidad) {
        if (especialidades == null) {
            especialidades = new ArrayList<>();
        }
        if (!especialidades.contains(especialidad)) {
            especialidades.add(especialidad);
        }
    }

    public void removerEspecialidad(EspecialidadOdontologica especialidad) {
        if (especialidades != null) {
            especialidades.remove(especialidad);
        }
    }

    public boolean tieneEspecialidad(EspecialidadOdontologica especialidad) {
        return especialidades != null && especialidades.contains(especialidad);
    }

    // Métodos para manejo de días laborales (JSON)
    public List<String> getDiasLaboralesList() {
        if (diasLaborales == null || diasLaborales.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        try {
            // Parsear JSON simple: ["LUNES", "MARTES", ...]
            String clean = diasLaborales.replace("[", "").replace("]", "").replace("\"", "");
            List<String> dias = new ArrayList<>();
            if (!clean.trim().isEmpty()) {
                String[] partes = clean.split(",");
                for (String parte : partes) {
                    dias.add(parte.trim());
                }
            }
            return dias;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public void setDiasLaboralesList(List<String> dias) {
        if (dias == null || dias.isEmpty()) {
            this.diasLaborales = "[]";
        } else {
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < dias.size(); i++) {
                if (i > 0) sb.append(",");
                sb.append("\"").append(dias.get(i)).append("\"");
            }
            sb.append("]");
            this.diasLaborales = sb.toString();
        }
    }

    public boolean trabajaEnDia(String dia) {
        List<String> dias = getDiasLaboralesList();
        return dias.contains(dia.toUpperCase());
    }

    // Validación de horario
    public boolean esHorarioValido() {
        if (horaInicioJornada == null || horaFinJornada == null) {
            return false;
        }
        return horaInicioJornada.isBefore(horaFinJornada);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getNumeroLicencia() {
        return numeroLicencia;
    }

    public void setNumeroLicencia(String numeroLicencia) {
        this.numeroLicencia = numeroLicencia;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalTime getHoraInicioJornada() {
        return horaInicioJornada;
    }

    public void setHoraInicioJornada(LocalTime horaInicioJornada) {
        this.horaInicioJornada = horaInicioJornada;
    }

    public LocalTime getHoraFinJornada() {
        return horaFinJornada;
    }

    public void setHoraFinJornada(LocalTime horaFinJornada) {
        this.horaFinJornada = horaFinJornada;
    }

    public String getDiasLaborales() {
        return diasLaborales;
    }

    public void setDiasLaborales(String diasLaborales) {
        this.diasLaborales = diasLaborales;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public Date getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(Date fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public Date getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(Date fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    public List<EspecialidadOdontologica> getEspecialidades() {
        return especialidades;
    }

    public void setEspecialidades(List<EspecialidadOdontologica> especialidades) {
        this.especialidades = especialidades;
    }

    @Override
    public String toString() {
        return "Odontologo{" +
                "id=" + id +
                ", nombreCompleto='" + nombreCompleto + '\'' +
                ", numeroLicencia='" + numeroLicencia + '\'' +
                ", telefono='" + telefono + '\'' +
                ", email='" + email + '\'' +
                ", activo=" + activo +
                ", fechaCreacion=" + fechaCreacion +
                '}';
    }
}