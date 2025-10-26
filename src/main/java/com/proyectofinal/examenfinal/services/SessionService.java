package com.proyectofinal.examenfinal.services;

import com.proyectofinal.examenfinal.models.Usuario;
import com.proyectofinal.examenfinal.security.SecurityContext;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * Servicio para gestión avanzada de sesiones con timeout automático.
 */
@ApplicationScoped
public class SessionService {
    
    @Inject
    private SecurityContext securityContext;
    
    @Inject
    private UsuarioService usuarioService;
    
    // Timeout de sesión en minutos (24 horas = 1440 minutos)
    private static final int SESSION_TIMEOUT_MINUTES = 1440;
    
    /**
     * Inicia una sesión para el usuario
     */
    public boolean startSession(String username, String password) {
        try {
            var usuarioOpt = usuarioService.autenticar(username, password);
            
            if (usuarioOpt.isPresent()) {
                Usuario usuario = usuarioOpt.get();
                
                // Establecer contexto de seguridad
                securityContext.login(usuario);
                
                // Configurar sesión HTTP
                configureHttpSession(usuario);
                
                return true;
            }
            
            return false;
            
        } catch (Exception e) {
            System.err.println("Error al iniciar sesión: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Termina la sesión actual
     */
    public void endSession() {
        try {
            // Limpiar contexto de seguridad
            securityContext.logout();
            
            // Invalidar sesión HTTP
            FacesContext facesContext = FacesContext.getCurrentInstance();
            if (facesContext != null) {
                HttpSession session = (HttpSession) facesContext.getExternalContext().getSession(false);
                if (session != null) {
                    session.invalidate();
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error al cerrar sesión: " + e.getMessage());
        }
    }
    
    /**
     * Verifica si la sesión está activa y válida
     */
    public boolean isSessionValid() {
        if (!securityContext.isAuthenticated()) {
            return false;
        }
        
        try {
            FacesContext facesContext = FacesContext.getCurrentInstance();
            
            if (facesContext != null) {
                HttpSession session = (HttpSession) facesContext.getExternalContext().getSession(false);
                
                if (session != null) {
                    // Verificar timeout
                    long lastAccessTime = session.getLastAccessedTime();
                    long currentTime = System.currentTimeMillis();
                    long timeDiff = currentTime - lastAccessTime;
                    
                    if (timeDiff > TimeUnit.MINUTES.toMillis(SESSION_TIMEOUT_MINUTES)) {
                        endSession();
                        return false;
                    }
                    
                    return true;
                }
            }
            
            return false;
            
        } catch (Exception e) {
            System.err.println("Error al verificar sesión: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Verifica si la sesión está activa y válida usando HttpServletRequest
     * (para uso en filtros donde FacesContext no está disponible)
     */
    public boolean isSessionValid(HttpServletRequest request) {
        if (!securityContext.isAuthenticated()) {
            return false;
        }
        
        try {
            HttpSession session = request.getSession(false);
            
            if (session != null) {
                // Verificar timeout
                long lastAccessTime = session.getLastAccessedTime();
                long currentTime = System.currentTimeMillis();
                long timeDiff = currentTime - lastAccessTime;
                
                if (timeDiff > TimeUnit.MINUTES.toMillis(SESSION_TIMEOUT_MINUTES)) {
                    return false;
                }
                
                return true;
            }
            
            return false;
            
        } catch (Exception e) {
            System.err.println("Error al verificar sesión: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Renueva la sesión actual (actualiza el tiempo de último acceso)
     */
    public void renewSession() {
        if (securityContext.isAuthenticated()) {
            try {
                FacesContext facesContext = FacesContext.getCurrentInstance();
                if (facesContext != null) {
                    HttpSession session = (HttpSession) facesContext.getExternalContext().getSession(false);
                    if (session != null) {
                        // Simplemente acceder a la sesión actualiza el lastAccessedTime
                        session.getAttribute("user");
                        
                        // Actualizar último acceso en el usuario
                        Usuario usuario = securityContext.getUsuarioActual();
                        if (usuario != null) {
                            usuario.actualizarUltimoAcceso();
                            usuarioService.guardar(usuario);
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("Error al renovar sesión: " + e.getMessage());
            }
        }
    }
    
    /**
     * Obtiene el tiempo restante de la sesión en minutos
     */
    public long getSessionTimeRemaining() {
        try {
            FacesContext facesContext = FacesContext.getCurrentInstance();
            if (facesContext != null) {
                HttpSession session = (HttpSession) facesContext.getExternalContext().getSession(false);
                if (session != null) {
                    long lastAccessTime = session.getLastAccessedTime();
                    long currentTime = System.currentTimeMillis();
                    long timeDiff = currentTime - lastAccessTime;
                    long timeoutMillis = TimeUnit.MINUTES.toMillis(SESSION_TIMEOUT_MINUTES);
                    
                    if (timeDiff < timeoutMillis) {
                        return TimeUnit.MILLISECONDS.toMinutes(timeoutMillis - timeDiff);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error al obtener tiempo restante: " + e.getMessage());
        }
        
        return 0;
    }
    
    /**
     * Configura la sesión HTTP con parámetros de seguridad
     */
    private void configureHttpSession(Usuario usuario) {
        try {
            FacesContext facesContext = FacesContext.getCurrentInstance();
            if (facesContext != null) {
                HttpSession session = (HttpSession) facesContext.getExternalContext().getSession(true);
                
                // Configurar timeout
                session.setMaxInactiveInterval(SESSION_TIMEOUT_MINUTES * 60);
                
                // Almacenar información del usuario
                session.setAttribute("user", usuario);
                session.setAttribute("loginTime", new Date());
                session.setAttribute("userRole", usuario.getRol().name());
                
                // Regenerar ID de sesión por seguridad
                // Nota: En JSF esto se maneja automáticamente
            }
        } catch (Exception e) {
            System.err.println("Error al configurar sesión HTTP: " + e.getMessage());
        }
    }
    
    /**
     * Obtiene información de la sesión actual
     */
    public SessionInfo getSessionInfo() {
        try {
            FacesContext facesContext = FacesContext.getCurrentInstance();
            if (facesContext != null && securityContext.isAuthenticated()) {
                HttpSession session = (HttpSession) facesContext.getExternalContext().getSession(false);
                if (session != null) {
                    Date loginTime = (Date) session.getAttribute("loginTime");
                    long timeRemaining = getSessionTimeRemaining();
                    
                    return new SessionInfo(
                        session.getId(),
                        loginTime,
                        new Date(session.getLastAccessedTime()),
                        timeRemaining,
                        securityContext.getUsuarioActual()
                    );
                }
            }
        } catch (Exception e) {
            System.err.println("Error al obtener información de sesión: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Clase para información de sesión
     */
    public static class SessionInfo {
        private final String sessionId;
        private final Date loginTime;
        private final Date lastAccessTime;
        private final long timeRemainingMinutes;
        private final Usuario usuario;
        
        public SessionInfo(String sessionId, Date loginTime, Date lastAccessTime, 
                          long timeRemainingMinutes, Usuario usuario) {
            this.sessionId = sessionId;
            this.loginTime = loginTime;
            this.lastAccessTime = lastAccessTime;
            this.timeRemainingMinutes = timeRemainingMinutes;
            this.usuario = usuario;
        }
        
        // Getters
        public String getSessionId() { return sessionId; }
        public Date getLoginTime() { return loginTime; }
        public Date getLastAccessTime() { return lastAccessTime; }
        public long getTimeRemainingMinutes() { return timeRemainingMinutes; }
        public Usuario getUsuario() { return usuario; }
    }
}