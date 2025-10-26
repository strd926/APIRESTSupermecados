package com.proyectofinal.examenfinal.controllers;

import com.proyectofinal.examenfinal.services.SessionService;
import com.proyectofinal.examenfinal.security.LoginRequired;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Managed Bean para mostrar información de la sesión actual.
 */
@Named
@RequestScoped
@LoginRequired
public class SessionInfoBean implements Serializable {
    
    @Inject
    private SessionService sessionService;
    
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
    
    /**
     * Obtiene información de la sesión actual
     */
    @LoginRequired
    public SessionService.SessionInfo getSessionInfo() {
        return sessionService.getSessionInfo();
    }
    
    /**
     * Obtiene el tiempo restante de la sesión en formato legible
     */
    @LoginRequired
    public String getTimeRemainingFormatted() {
        long minutes = sessionService.getSessionTimeRemaining();
        
        if (minutes <= 0) {
            return "Sesión expirada";
        }
        
        if (minutes < 60) {
            return minutes + " minuto" + (minutes != 1 ? "s" : "");
        }
        
        long hours = minutes / 60;
        long remainingMinutes = minutes % 60;
        
        return hours + " hora" + (hours != 1 ? "s" : "") + 
               (remainingMinutes > 0 ? " y " + remainingMinutes + " minuto" + (remainingMinutes != 1 ? "s" : "") : "");
    }
    
    /**
     * Formatea una fecha para mostrar
     */
    public String formatDate(Date date) {
        return date != null ? DATE_FORMAT.format(date) : "N/A";
    }
    
    /**
     * Renueva la sesión actual
     */
    @LoginRequired
    public void renewSession() {
        sessionService.renewSession();
    }
    
    /**
     * Verifica si la sesión está próxima a expirar (menos de 5 minutos)
     */
    @LoginRequired
    public boolean isSessionExpiringSoon() {
        return sessionService.getSessionTimeRemaining() <= 5;
    }
    
    /**
     * Obtiene el color del indicador de tiempo según el tiempo restante
     */
    @LoginRequired
    public String getTimeIndicatorColor() {
        long minutes = sessionService.getSessionTimeRemaining();
        
        if (minutes <= 5) {
            return "red";
        } else if (minutes <= 10) {
            return "orange";
        } else {
            return "green";
        }
    }
}