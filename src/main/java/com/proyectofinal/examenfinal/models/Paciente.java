package com.proyectofinal.examenfinal.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "paciente")
public class Paciente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre completo es requerido")
    @Size(max = 100, message = "El nombre completo no puede exceder 100 caracteres")
    @Column(name = "nombre_completo")
    private String nombreCompleto;

    @NotBlank(message = "El DPI es requerido")
    @Pattern(regexp = "\\d{13}", message = "El DPI debe tener exactamente 13 dígitos")
    @Column(name = "dpi", unique = true)
    private String dpi;

    @NotNull(message = "La fecha de nacimiento es requerida")
    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "edad")
    private Integer edad;

    @Pattern(regexp = "^\\+?\\d{8,15}$", message = "El formato del teléfono no es válido")
    @Column(name = "telefono")
    private String telefono;

    @Size(max = 200, message = "La dirección no puede exceder 200 caracteres")
    @Column(name = "direccion")
    private String direccion;

    @Lob
    @Column(name = "alergias")
    private String alergias;

    @Lob
    @Column(name = "condiciones_medicas")
    private String condicionesMedicas;

    @Lob
    @Column(name = "observaciones")
    private String observaciones;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_creacion")
    private Date fechaCreacion;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "fecha_actualizacion")
    private Date fechaActualizacion;

    // Relaciones (se implementarán cuando creemos las otras entidades)
    // @OneToMany(mappedBy = "paciente", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    // private List<Cita> citas = new ArrayList<>();

    // @OneToMany(mappedBy = "paciente", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    // private List<ArchivoClinico> archivos = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        fechaCreacion = new Date();
        fechaActualizacion = new Date();
        calcularEdad();
    }

    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = new Date();
        calcularEdad();
    }

    // Constructors
    public Paciente() {}

    public Paciente(String nombreCompleto, String dpi, LocalDate fechaNacimiento) {
        this.nombreCompleto = nombreCompleto;
        this.dpi = dpi;
        this.fechaNacimiento = fechaNacimiento;
        calcularEdad();
    }

    // Métodos de utilidad
    public void calcularEdad() {
        if (fechaNacimiento != null) {
            this.edad = Period.between(fechaNacimiento, LocalDate.now()).getYears();
        }
    }

    public String getNombreCorto() {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            return "";
        }
        String[] partes = nombreCompleto.trim().split("\\s+");
        if (partes.length >= 2) {
            return partes[0] + " " + partes[partes.length - 1];
        }
        return partes[0];
    }

    public boolean tieneAlergias() {
        return alergias != null && !alergias.trim().isEmpty();
    }

    public boolean tieneCondicionesMedicas() {
        return condicionesMedicas != null && !condicionesMedicas.trim().isEmpty();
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

    public String getDpi() {
        return dpi;
    }

    public void setDpi(String dpi) {
        this.dpi = dpi;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
        calcularEdad(); // Recalcular edad cuando cambie la fecha
    }

    public Integer getEdad() {
        return edad;
    }

    public void setEdad(Integer edad) {
        this.edad = edad;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getAlergias() {
        return alergias;
    }

    public void setAlergias(String alergias) {
        this.alergias = alergias;
    }

    public String getCondicionesMedicas() {
        return condicionesMedicas;
    }

    public void setCondicionesMedicas(String condicionesMedicas) {
        this.condicionesMedicas = condicionesMedicas;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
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

    @Override
    public String toString() {
        return "Paciente{" +
                "id=" + id +
                ", nombreCompleto='" + nombreCompleto + '\'' +
                ", dpi='" + dpi + '\'' +
                ", fechaNacimiento=" + fechaNacimiento +
                ", edad=" + edad +
                ", telefono='" + telefono + '\'' +
                ", fechaCreacion=" + fechaCreacion +
                '}';
    }
}