package com.proyectofinal.examenfinal.security;

import com.proyectofinal.examenfinal.services.SessionService;
import jakarta.inject.Inject;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * Filtro de autenticación para páginas JSF.
 * Verifica que el usuario esté autenticado antes de acceder a páginas protegidas.
 */
@WebFilter(urlPatterns = {"*.xhtml"})
public class AuthenticationFilter implements Filter {
    
    @Inject
    private SessionService sessionService;
    
    // Páginas que no requieren autenticación
    private static final List<String> PUBLIC_PAGES = Arrays.asList(
        "login.xhtml",
        "auth.xhtml",
        "index.xhtml",
        "error.xhtml",
        "access-denied.xhtml"
    );
    
    // Recursos que no requieren autenticación
    private static final List<String> PUBLIC_RESOURCES = Arrays.asList(
        "/jakarta.faces.resource/",
        "/resources/",
        "/css/",
        "/js/",
        "/images/"
    );
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Inicialización del filtro
    }
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        String requestURI = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();
        String page = requestURI.substring(contextPath.length());
        
        // Debug logs removidos para producción
        
        // Permitir acceso a recursos públicos
        if (isPublicResource(page)) {
            chain.doFilter(request, response);
            return;
        }
        
        // Permitir acceso a páginas públicas
        if (isPublicPage(page)) {
            chain.doFilter(request, response);
            return;
        }
        
        // Verificar autenticación y validez de sesión
        if (sessionService == null || !sessionService.isSessionValid(httpRequest)) {
            // Redirigir a auth
            httpResponse.sendRedirect(contextPath + "/auth.xhtml");
            return;
        }
        // Usuario autenticado, continuar con la cadena de filtros
        chain.doFilter(request, response);
    }
    
    @Override
    public void destroy() {
        // Limpieza del filtro
    }
    
    private boolean isPublicPage(String page) {
        return PUBLIC_PAGES.stream().anyMatch(page::endsWith);
    }
    
    private boolean isPublicResource(String page) {
        return PUBLIC_RESOURCES.stream().anyMatch(page::contains);
    }
}