package com.proyectofinal.examenfinal.controllers;

import com.proyectofinal.examenfinal.services.UsuarioService;
import com.proyectofinal.examenfinal.security.SecurityContext;
import com.proyectofinal.examenfinal.security.LoginRequired;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;

/**
 * Managed Bean para cambio de contraseña.
 */
@Named
@RequestScoped
@LoginRequired
public class ChangePasswordBean implements Serializable {
    
    @Inject
    private UsuarioService usuarioService;
    
    @Inject
    private SecurityContext securityContext;
    
    private String currentPassword;
    private String newPassword;
    private String confirmPassword;
    
    /**
     * Procesa el cambio de contraseña
     */
    @LoginRequired
    public void changePassword() {
        // Validaciones
        if (currentPassword == null || currentPassword.trim().isEmpty()) {
            addErrorMessage("La contraseña actual es requerida");
            return;
        }
        
        if (newPassword == null || newPassword.trim().isEmpty()) {
            addErrorMessage("La nueva contraseña es requerida");
            return;
        }
        
        if (newPassword.length() < 6) {
            addErrorMessage("La nueva contraseña debe tener al menos 6 caracteres");
            return;
        }
        
        if (confirmPassword == null || !newPassword.equals(confirmPassword)) {
            addErrorMessage("La confirmación de contraseña no coincide");
            return;
        }
        
        if (currentPassword.equals(newPassword)) {
            addErrorMessage("La nueva contraseña debe ser diferente a la actual");
            return;
        }
        
        // Intentar cambiar contraseña
        if (securityContext.isAuthenticated() && 
            usuarioService.cambiarContrasena(securityContext.getUsuarioActual().getId(), currentPassword, newPassword)) {
            addInfoMessage("Contraseña cambiada exitosamente");
            clearForm();
        } else {
            addErrorMessage("La contraseña actual es incorrecta");
        }
    }
    
    /**
     * Limpia el formulario
     */
    public void clearForm() {
        currentPassword = null;
        newPassword = null;
        confirmPassword = null;
    }
    
    private void addErrorMessage(String message) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", message));
    }
    
    private void addInfoMessage(String message) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", message));
    }
    
    // Getters y setters
    public String getCurrentPassword() {
        return currentPassword;
    }
    
    public void setCurrentPassword(String currentPassword) {
        this.currentPassword = currentPassword;
    }
    
    public String getNewPassword() {
        return newPassword;
    }
    
    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
    
    public String getConfirmPassword() {
        return confirmPassword;
    }
    
    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}