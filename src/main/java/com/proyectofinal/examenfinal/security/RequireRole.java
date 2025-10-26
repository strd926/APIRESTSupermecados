package com.proyectofinal.examenfinal.security;

import com.proyectofinal.examenfinal.enums.RolUsuario;
import jakarta.enterprise.util.Nonbinding;
import jakarta.interceptor.InterceptorBinding;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Anotación para requerir roles específicos en métodos o clases.
 * Se usa junto con el AuthorizationInterceptor para controlar el acceso.
 */
@InterceptorBinding
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {
    /**
     * Roles requeridos para acceder al método o clase.
     * Si se especifican múltiples roles, el usuario debe tener al menos uno de ellos.
     */
    @Nonbinding
    RolUsuario[] value();
    
    /**
     * Mensaje personalizado para mostrar cuando se deniega el acceso.
     */
    @Nonbinding
    String message() default "No tienes permisos para realizar esta acción";
}