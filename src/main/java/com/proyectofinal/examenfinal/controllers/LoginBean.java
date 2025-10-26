package com.proyectofinal.examenfinal.controllers;

import com.proyectofinal.examenfinal.services.SessionService;
import com.proyectofinal.examenfinal.security.SecurityContext;
import com.proyectofinal.examenfinal.enums.RolUsuario;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.IOException;
import java.io.Serializable;


/**
 * Managed Bean para gestionar el login y logout de usuarios.
 */
@Named
@RequestScoped
public class LoginBean implements Serializable {
    
    @Inject
    private SessionService sessionService;
    
    @Inject
    private SecurityContext securityContext;
    
    private String username;
    private String password;
    
    /**
     * Inicialización del bean - se ejecuta después de la construcción
     */
    @PostConstruct
    public void init() {
        // Solo limpiar formulario si viene de logout
        FacesContext facesContext = FacesContext.getCurrentInstance();
        if (facesContext != null) {
            String logoutParam = facesContext.getExternalContext().getRequestParameterMap().get("logout");
            
            if ("true".equals(logoutParam)) {
                clearForm();
                addInfoMessage("Sesión cerrada exitosamente");
            }
        }
    }
    
    /**
     * Procesa el login del usuario
     */
    public String login() {
        if (username == null || username.trim().isEmpty()) {
            addErrorMessage("El nombre de usuario es requerido");
            return null;
        }
        
        if (password == null || password.trim().isEmpty()) {
            addErrorMessage("La contraseña es requerida");
            return null;
        }
        
        boolean authResult = sessionService.startSession(username.trim(), password);
        
        if (authResult) {
            addInfoMessage("Bienvenido al sistema");
            
            // Redirigir según el rol del usuario
            return redirectBasedOnRole();
        } else {
            addErrorMessage("Usuario o contraseña incorrectos");
            // Limpiar contraseña por seguridad
            password = null;
            return null;
        }
    }
    
    /**
     * Procesa el logout del usuario
     */
    public String logout() {
        try {
            // Terminar sesión
            sessionService.endSession();
            
            // Invalidar completamente la sesión HTTP
            FacesContext facesContext = FacesContext.getCurrentInstance();
            if (facesContext != null && facesContext.getExternalContext().getSession(false) != null) {
                facesContext.getExternalContext().invalidateSession();
            }
            
            // Redirigir con recarga completa para limpiar ViewState
            String timestamp = String.valueOf(System.currentTimeMillis());
            String redirectUrl = facesContext.getExternalContext().getRequestContextPath() + "/auth.xhtml?logout=true&t=" + timestamp + "&refresh=true";
            
            // Usar JavaScript para forzar recarga completa
            facesContext.getPartialViewContext().getEvalScripts().add(
                "window.location.replace('" + redirectUrl + "');"
            );
            
            return null;
            
        } catch (Exception e) {
            // Fallback si la redirección falla
            addInfoMessage("Sesión cerrada exitosamente");
            return "auth?faces-redirect=true&logout=true";
        }
    }
    
    /**
     * Limpia los campos del formulario de login
     */
    public void clearForm() {
        this.username = null;
        this.password = null;
    }
    
    /**
     * Verifica si el usuario está autenticado
     */
    public boolean isAuthenticated() {
        return sessionService.isSessionValid();
    }
    
    /**
     * Redirige al usuario según su rol después del login
     */
    private String redirectBasedOnRole() {
        try {
            String redirectUrl = "home.xhtml";
            
            if (securityContext.isAuthenticated()) {
                RolUsuario rol = securityContext.getUsuarioActual().getRol();
                
                switch (rol) {
                    case ADMINISTRADOR:
                        redirectUrl = "home.xhtml"; // Dashboard administrativo
                        break;
                    case ODONTOLOGO:
                        redirectUrl = "citas.xhtml"; // Agenda de citas
                        break;
                    case RECEPCIONISTA:
                        redirectUrl = "pacientes.xhtml"; // Gestión de pacientes
                        break;
                    default:
                        redirectUrl = "home.xhtml";
                        break;
                }
            }
            
            FacesContext.getCurrentInstance().getExternalContext().redirect(redirectUrl);
            return null;
            
        } catch (IOException e) {
            addErrorMessage("Error al redirigir: " + e.getMessage());
            return null;
        }
    }
    
    private void addErrorMessage(String message) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", message));
    }
    
    private void addInfoMessage(String message) {
        FacesContext.getCurrentInstance().addMessage(null,
            new FacesMessage(FacesMessage.SEVERITY_INFO, "Información", message));
    }
    
    // Getters y setters
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
}