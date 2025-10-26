package com.proyectofinal.examenfinal.controllers;

import com.proyectofinal.examenfinal.enums.RolUsuario;
import com.proyectofinal.examenfinal.models.Usuario;
import com.proyectofinal.examenfinal.security.RequireRole;
import com.proyectofinal.examenfinal.security.SecurityContext;
import com.proyectofinal.examenfinal.services.UsuarioService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import java.io.IOException;
import java.io.Serializable;
import java.util.*;

@Named
@ViewScoped
public class UsuarioBean implements Serializable {

    @Inject
    private UsuarioService usuarioService;

    @Inject
    private Validator validator;
    
    @Inject
    private SecurityContext securityContext;

    private Usuario selected;
    private boolean dialogVisible;
    private String filtroNombre;
    private String contrasenaActual;
    private String nuevaContrasena;
    private String confirmarContrasena;
    private boolean dialogCambioContrasenaVisible;

    @PostConstruct
    public void init() {
        // Verificar acceso de administrador
        if (!securityContext.isAuthenticated() || !securityContext.isAdmin()) {
            try {
                FacesContext.getCurrentInstance().getExternalContext()
                    .redirect(FacesContext.getCurrentInstance().getExternalContext()
                    .getRequestContextPath() + "/access-denied.xhtml");
                return;
            } catch (IOException e) {
                // Log error
            }
        }
        
        selected = new Usuario();
        dialogVisible = false;
        dialogCambioContrasenaVisible = false;
    }

    /**
     * Obtiene la lista de usuarios
     */
    public List<Usuario> getList() {
        if (filtroNombre != null && !filtroNombre.trim().isEmpty()) {
            return usuarioService.buscarPorNombre(filtroNombre);
        }
        return usuarioService.obtenerTodos();
    }

    /**
     * Obtiene todos los roles disponibles
     */
    public RolUsuario[] getRoles() {
        return RolUsuario.values();
    }

    /**
     * Abre el diálogo para crear un nuevo usuario
     */
    public void newItem() {
        clearFacesMessages();
        selected = new Usuario();
        selected.setActivo(true);
        dialogVisible = true;
    }

    /**
     * Abre el diálogo para editar un usuario existente
     */
    public void edit(Usuario usuario) {
        clearFacesMessages();
        this.selected = new Usuario(); // Crear nueva instancia para evitar modificaciones directas
        this.selected.setId(usuario.getId());
        this.selected.setUsername(usuario.getUsername());
        this.selected.setNombreCompleto(usuario.getNombreCompleto());
        this.selected.setEmail(usuario.getEmail());
        this.selected.setRol(usuario.getRol());
        this.selected.setActivo(usuario.getActivo());
        // No copiar la contraseña por seguridad
        dialogVisible = true;
    }

    /**
     * Guarda el usuario (crear o actualizar)
     */
    public void save() {
        try {
            // Validación específica para usuarios nuevos
            if (selected.getId() == null && (selected.getPassword() == null || selected.getPassword().trim().isEmpty())) {
                FacesContext.getCurrentInstance().addMessage("frmUsuario:password",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "La contraseña es requerida para usuarios nuevos", null));
                FacesContext.getCurrentInstance().validationFailed();
                return;
            }

            // Validaciones básicas (excluyendo contraseña para edición)
            Set<ConstraintViolation<Usuario>> violations = validator.validate(selected);
            
            // Filtrar violaciones de contraseña para usuarios existentes
            if (selected.getId() != null) {
                violations = violations.stream()
                    .filter(v -> !v.getPropertyPath().toString().equals("password"))
                    .collect(java.util.stream.Collectors.toSet());
            }

            if (!violations.isEmpty()) {
                mostrarErroresValidacion(violations);
                return;
            }

            usuarioService.guardar(selected);
            dialogVisible = false;
            mostrarMensajeExito("Usuario guardado exitosamente");
            selected = new Usuario();
        } catch (IllegalArgumentException e) {
            System.err.println("Error de validación: " + e.getMessage());
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
            FacesContext.getCurrentInstance().validationFailed();
        } catch (Exception e) {
            System.err.println("Error al guardar usuario: " + e.getMessage());
            e.printStackTrace();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Error al guardar el usuario: " + e.getMessage()));
            FacesContext.getCurrentInstance().validationFailed();
        }
    }

    /**
     * Elimina un usuario (desactivación)
     */
    public void delete(Usuario usuario) {
        try {
            usuarioService.eliminar(usuario.getId());
            mostrarMensajeExito("Usuario desactivado exitosamente");
        } catch (Exception e) {
            mostrarMensajeError("Error al desactivar el usuario");
        }
    }

    /**
     * Activa un usuario
     */
    public void activar(Usuario usuario) {
        try {
            usuarioService.cambiarEstado(usuario.getId(), true);
            mostrarMensajeExito("Usuario activado exitosamente");
        } catch (Exception e) {
            mostrarMensajeError("Error al activar el usuario");
        }
    }

    /**
     * Abre el diálogo para cambio de contraseña
     */
    public void abrirCambioContrasena(Usuario usuario) {
        clearFacesMessages();
        this.selected = usuario;
        this.contrasenaActual = "";
        this.nuevaContrasena = "";
        this.confirmarContrasena = "";
        this.dialogCambioContrasenaVisible = true;
    }

    /**
     * Cambia la contraseña del usuario
     */
    public void cambiarContrasena() {
        // Validaciones
        if (contrasenaActual == null || contrasenaActual.trim().isEmpty()) {
            mostrarMensajeError("La contraseña actual es requerida");
            return;
        }

        if (nuevaContrasena == null || nuevaContrasena.trim().isEmpty()) {
            mostrarMensajeError("La nueva contraseña es requerida");
            return;
        }

        if (nuevaContrasena.length() < 6) {
            mostrarMensajeError("La nueva contraseña debe tener al menos 6 caracteres");
            return;
        }

        if (!nuevaContrasena.equals(confirmarContrasena)) {
            mostrarMensajeError("Las contraseñas no coinciden");
            return;
        }

        try {
            boolean exito = usuarioService.cambiarContrasena(selected.getId(), contrasenaActual, nuevaContrasena);
            if (exito) {
                dialogCambioContrasenaVisible = false;
                mostrarMensajeExito("Contraseña cambiada exitosamente");
            } else {
                mostrarMensajeError("La contraseña actual no es correcta");
            }
        } catch (Exception e) {
            mostrarMensajeError("Error al cambiar la contraseña");
        }
    }

    /**
     * Resetea la contraseña de un usuario
     */
    public void resetearContrasena(Usuario usuario) {
        try {
            String nuevaContrasena = usuarioService.resetearContrasena(usuario.getId());
            mostrarMensajeInfo("Contraseña reseteada. Nueva contraseña temporal: " + nuevaContrasena);
        } catch (Exception e) {
            mostrarMensajeError("Error al resetear la contraseña");
        }
    }

    /**
     * Cancela el diálogo principal
     */
    public void cancelar() {
        dialogVisible = false;
        selected = new Usuario();
    }

    /**
     * Cancela el diálogo de cambio de contraseña
     */
    public void cancelarCambioContrasena() {
        dialogCambioContrasenaVisible = false;
        contrasenaActual = "";
        nuevaContrasena = "";
        confirmarContrasena = "";
    }

    /**
     * Cambia el estado del usuario (activa o desactiva según el estado actual)
     */
    public void cambiarEstadoUsuario(Usuario usuario) {
        try {
            if (usuario.getActivo()) {
                usuarioService.eliminar(usuario.getId());
                mostrarMensajeExito("Usuario desactivado exitosamente");
            } else {
                usuarioService.cambiarEstado(usuario.getId(), true);
                mostrarMensajeExito("Usuario activado exitosamente");
            }
        } catch (Exception e) {
            mostrarMensajeError("Error al cambiar el estado del usuario");
        }
    }

    // Métodos auxiliares
    private void mostrarErroresValidacion(Set<ConstraintViolation<Usuario>> violations) {
        for (ConstraintViolation<Usuario> violation : violations) {
            String field = violation.getPropertyPath().toString();
            String message = violation.getMessage();
            String label = getFieldLabel(field);

            FacesContext.getCurrentInstance().addMessage("frmUsuario:" + field,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, label + ": " + message, null));
        }
        FacesContext.getCurrentInstance().validationFailed();
    }

    private void clearFacesMessages() {
        FacesContext ctx = FacesContext.getCurrentInstance();
        if (ctx == null) return;
        for (Iterator<FacesMessage> it = ctx.getMessages(); it.hasNext(); ) {
            it.next();
            it.remove();
        }
    }

    private String getFieldLabel(String fieldName) {
        Map<String, String> labels = new HashMap<>();
        labels.put("username", "Nombre de Usuario");
        labels.put("password", "Contraseña");
        labels.put("nombreCompleto", "Nombre Completo");
        labels.put("email", "Email");
        labels.put("rol", "Rol");

        return labels.getOrDefault(fieldName, fieldName);
    }

    private void mostrarMensajeExito(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", mensaje));
    }

    private void mostrarMensajeError(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", mensaje));
    }

    private void mostrarMensajeInfo(String mensaje) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Información", mensaje));
    }

    // Getters and Setters
    public Usuario getSelected() {
        return selected;
    }

    public void setSelected(Usuario selected) {
        this.selected = selected;
    }

    public boolean isDialogVisible() {
        return dialogVisible;
    }

    public void setDialogVisible(boolean dialogVisible) {
        this.dialogVisible = dialogVisible;
    }

    public String getFiltroNombre() {
        return filtroNombre;
    }

    public void setFiltroNombre(String filtroNombre) {
        this.filtroNombre = filtroNombre;
    }

    public String getContrasenaActual() {
        return contrasenaActual;
    }

    public void setContrasenaActual(String contrasenaActual) {
        this.contrasenaActual = contrasenaActual;
    }

    public String getNuevaContrasena() {
        return nuevaContrasena;
    }

    public void setNuevaContrasena(String nuevaContrasena) {
        this.nuevaContrasena = nuevaContrasena;
    }

    public String getConfirmarContrasena() {
        return confirmarContrasena;
    }

    public void setConfirmarContrasena(String confirmarContrasena) {
        this.confirmarContrasena = confirmarContrasena;
    }

    public boolean isDialogCambioContrasenaVisible() {
        return dialogCambioContrasenaVisible;
    }

    public void setDialogCambioContrasenaVisible(boolean dialogCambioContrasenaVisible) {
        this.dialogCambioContrasenaVisible = dialogCambioContrasenaVisible;
    }
}