package com.proyectofinal.examenfinal.security;

import com.proyectofinal.examenfinal.enums.RolUsuario;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;

import java.io.IOException;
import java.util.Arrays;

/**
 * Interceptor que verifica los permisos de acceso basados en roles.
 * Se activa cuando se usa la anotación @RequireRole.
 */
@Interceptor
@RequireRole(RolUsuario.ADMINISTRADOR) // Binding del interceptor con valor por defecto
public class AuthorizationInterceptor {
    
    @Inject
    private SecurityContext securityContext;
    
    @AroundInvoke
    public Object checkAuthorization(InvocationContext context) throws Exception {
        try {
            // Obtener la anotación del método o clase
            RequireRole requireRole = getRequireRoleAnnotation(context);
            
            if (requireRole == null) {
                // No hay restricción de rol, continuar
                return context.proceed();
            }
            
            // Verificar si el usuario está autenticado
            if (!securityContext.isAuthenticated()) {
                handleAccessDenied("Debe iniciar sesión para acceder a esta funcionalidad");
                return null;
            }
            
            // Verificar si el usuario tiene alguno de los roles requeridos
            RolUsuario[] rolesRequeridos = requireRole.value();
            boolean tieneAcceso = Arrays.stream(rolesRequeridos)
                    .anyMatch(rol -> securityContext.hasRole(rol));
            
            if (!tieneAcceso) {
                // Acceso denegado
                handleAccessDenied(requireRole.message());
                return null;
            }
            
            // Usuario autorizado, continuar con la ejecución
            return context.proceed();
            
        } catch (Exception e) {
            // En caso de error, denegar acceso por seguridad
            System.err.println("Error in authorization interceptor: " + e.getMessage());
            handleAccessDenied("Error de autorización");
            return null;
        }
    }
    
    private RequireRole getRequireRoleAnnotation(InvocationContext context) {
        try {
            // Primero buscar en el método
            RequireRole methodAnnotation = context.getMethod().getAnnotation(RequireRole.class);
            if (methodAnnotation != null) {
                return methodAnnotation;
            }
            
            // Si no está en el método, buscar en la clase
            return context.getTarget().getClass().getAnnotation(RequireRole.class);
        } catch (Exception e) {
            System.err.println("Error getting RequireRole annotation: " + e.getMessage());
            return null;
        }
    }
    
    private void handleAccessDenied(String message) {
        try {
            FacesContext facesContext = FacesContext.getCurrentInstance();
            if (facesContext != null) {
                // Agregar mensaje de error
                facesContext.addMessage(null, 
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Acceso Denegado", message));
                
                // Redirigir a página de acceso denegado
                String contextPath = facesContext.getExternalContext().getRequestContextPath();
                facesContext.getExternalContext().redirect(contextPath + "/access-denied.xhtml");
            }
        } catch (IOException e) {
            System.err.println("Error handling access denied: " + e.getMessage());
        }
    }
}