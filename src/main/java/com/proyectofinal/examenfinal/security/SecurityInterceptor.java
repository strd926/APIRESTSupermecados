package com.proyectofinal.examenfinal.security;

import com.proyectofinal.examenfinal.enums.RolUsuario;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;

import java.io.Serializable;
import java.lang.reflect.Method;

/**
 * Interceptor CDI para validar roles y autenticación en métodos anotados.
 */
@Interceptor
@RoleRequired(RolUsuario.ADMINISTRADOR) // Binding por defecto
@LoginRequired // Binding por defecto
public class SecurityInterceptor implements Serializable {
    
    @Inject
    private SecurityContext securityContext;
    
    @AroundInvoke
    public Object checkSecurity(InvocationContext context) throws Exception {
        Method method = context.getMethod();
        
        // Verificar si requiere login
        LoginRequired loginRequired = method.getAnnotation(LoginRequired.class);
        if (loginRequired == null) {
            loginRequired = method.getDeclaringClass().getAnnotation(LoginRequired.class);
        }
        
        if (loginRequired != null && !securityContext.isAuthenticated()) {
            handleSecurityViolation(loginRequired.message());
            return null;
        }
        
        // Verificar rol requerido
        RoleRequired roleRequired = method.getAnnotation(RoleRequired.class);
        if (roleRequired == null) {
            roleRequired = method.getDeclaringClass().getAnnotation(RoleRequired.class);
        }
        
        if (roleRequired != null) {
            if (!securityContext.isAuthenticated()) {
                handleSecurityViolation("Debe iniciar sesión para acceder a esta funcionalidad.");
                return null;
            }
            
            if (!securityContext.hasRole(roleRequired.value())) {
                handleSecurityViolation(roleRequired.message());
                return null;
            }
        }
        
        return context.proceed();
    }
    
    private void handleSecurityViolation(String message) {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        if (facesContext != null) {
            facesContext.addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error de Seguridad", message));
            
            // Redirigir a login si no está autenticado
            if (!securityContext.isAuthenticated()) {
                try {
                    facesContext.getExternalContext().redirect("login.xhtml");
                } catch (Exception e) {
                    // Log error but don't throw
                    System.err.println("Error redirecting to login: " + e.getMessage());
                }
            }
        } else {
            // Si no hay contexto JSF, lanzar excepción
            throw new SecurityException(message);
        }
    }
}