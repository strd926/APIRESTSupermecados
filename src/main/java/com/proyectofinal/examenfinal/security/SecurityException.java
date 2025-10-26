package com.proyectofinal.examenfinal.security;

/**
 * Excepción personalizada para errores de seguridad.
 */
public class SecurityException extends RuntimeException {
    
    public SecurityException(String message) {
        super(message);
    }
    
    public SecurityException(String message, Throwable cause) {
        super(message, cause);
    }
}