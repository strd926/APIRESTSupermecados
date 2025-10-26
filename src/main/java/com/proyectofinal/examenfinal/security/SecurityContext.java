package com.proyectofinal.examenfinal.security;

import com.proyectofinal.examenfinal.enums.RolUsuario;
import com.proyectofinal.examenfinal.models.Usuario;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;

import java.io.Serializable;

/**
 * Contexto de seguridad que mantiene la información del usuario autenticado
 * durante la sesión.
 */
@Named
@SessionScoped
public class SecurityContext implements Serializable {
    
    private Usuario usuarioActual;
    private boolean autenticado = false;
    
    /**
     * Establece el usuario autenticado
     */
    public void login(Usuario usuario) {
        this.usuarioActual = usuario;
        this.autenticado = true;
        if (usuario != null) {
            usuario.actualizarUltimoAcceso();
        }
    }
    
    /**
     * Cierra la sesión del usuario
     */
    public void logout() {
        this.usuarioActual = null;
        this.autenticado = false;
    }
    
    /**
     * Verifica si el usuario está autenticado
     */
    public boolean isAuthenticated() {
        return autenticado && usuarioActual != null && usuarioActual.getActivo();
    }
    
    /**
     * Verifica si el usuario tiene un rol específico
     */
    public boolean hasRole(RolUsuario rol) {
        return isAuthenticated() && usuarioActual.getRol() == rol;
    }
    
    /**
     * Verifica si el usuario es administrador
     */
    public boolean isAdmin() {
        return hasRole(RolUsuario.ADMINISTRADOR);
    }
    
    /**
     * Verifica si el usuario es odontólogo
     */
    public boolean isOdontologo() {
        return hasRole(RolUsuario.ODONTOLOGO);
    }
    
    /**
     * Verifica si el usuario es recepcionista
     */
    public boolean isRecepcionista() {
        return hasRole(RolUsuario.RECEPCIONISTA);
    }
    
    /**
     * Verifica si el usuario tiene al menos uno de los roles especificados
     */
    public boolean hasAnyRole(RolUsuario... roles) {
        if (!isAuthenticated()) {
            return false;
        }
        
        for (RolUsuario rol : roles) {
            if (hasRole(rol)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Obtiene el nombre de usuario actual
     */
    public String getCurrentUsername() {
        return isAuthenticated() ? usuarioActual.getUsername() : null;
    }
    
    /**
     * Obtiene el nombre completo del usuario actual
     */
    public String getCurrentUserFullName() {
        return isAuthenticated() ? usuarioActual.getNombreCompleto() : null;
    }
    
    /**
     * Obtiene el rol del usuario actual como string
     */
    public String getCurrentUserRole() {
        return isAuthenticated() ? usuarioActual.getRol().getDisplayName() : null;
    }
    
    // Getters y setters
    public Usuario getUsuarioActual() {
        return usuarioActual;
    }
    
    public void setUsuarioActual(Usuario usuarioActual) {
        this.usuarioActual = usuarioActual;
    }
    
    public boolean isAutenticado() {
        return autenticado;
    }
    
    public void setAutenticado(boolean autenticado) {
        this.autenticado = autenticado;
    }
}