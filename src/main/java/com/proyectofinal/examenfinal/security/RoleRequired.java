package com.proyectofinal.examenfinal.security;

import com.proyectofinal.examenfinal.enums.RolUsuario;
import jakarta.interceptor.InterceptorBinding;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Anotación para controlar el acceso basado en roles.
 * Se puede aplicar a métodos o clases para requerir un rol específico.
 */
@InterceptorBinding
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RoleRequired {
    /**
     * Rol requerido para acceder al método o clase anotada
     */
    RolUsuario value();
    
    /**
     * Mensaje personalizado cuando se deniega el acceso
     */
    String message() default "Acceso denegado. No tiene permisos suficientes.";
}