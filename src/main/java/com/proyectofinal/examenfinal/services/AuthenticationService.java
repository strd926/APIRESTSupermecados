package com.proyectofinal.examenfinal.services;

import com.proyectofinal.examenfinal.config.PasswordUtil;
import com.proyectofinal.examenfinal.models.Usuario;
import com.proyectofinal.examenfinal.repositories.UsuarioRepository;
import com.proyectofinal.examenfinal.security.SecurityContext;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.Optional;

/**
 * Servicio de autenticación para validar credenciales y gestionar sesiones.
 */
@ApplicationScoped
public class AuthenticationService {
    
    @Inject
    private UsuarioRepository usuarioRepository;
    
    @Inject
    private SecurityContext securityContext;
    
    /**
     * Autentica un usuario con username y password
     */
    public boolean authenticate(String username, String password) {
        if (username == null || password == null || username.trim().isEmpty() || password.trim().isEmpty()) {
            return false;
        }
        
        try {
            Optional<Usuario> usuarioOpt = usuarioRepository.findByUsername(username);
            
            if (usuarioOpt.isEmpty() || !usuarioOpt.get().getActivo()) {
                return false;
            }
            
            Usuario usuario = usuarioOpt.get();
            
            // Verificar contraseña
            if (PasswordUtil.verifyPassword(password, usuario.getPassword())) {
                securityContext.login(usuario);
                return true;
            }
            
            return false;
            
        } catch (Exception e) {
            System.err.println("Error durante autenticación: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Cierra la sesión del usuario actual
     */
    public void logout() {
        securityContext.logout();
    }
    
    /**
     * Cambia la contraseña del usuario actual
     */
    public boolean changePassword(String currentPassword, String newPassword) {
        if (!securityContext.isAuthenticated()) {
            return false;
        }
        
        Usuario usuario = securityContext.getUsuarioActual();
        
        // Verificar contraseña actual
        if (!PasswordUtil.verifyPassword(currentPassword, usuario.getPassword())) {
            return false;
        }
        
        // Actualizar con nueva contraseña
        usuario.setPassword(PasswordUtil.hashPassword(newPassword));
        usuarioRepository.save(usuario);
        
        return true;
    }
    
    /**
     * Verifica si un usuario está autenticado
     */
    public boolean isAuthenticated() {
        return securityContext.isAuthenticated();
    }
    
    /**
     * Obtiene el usuario actual
     */
    public Usuario getCurrentUser() {
        return securityContext.getUsuarioActual();
    }
}