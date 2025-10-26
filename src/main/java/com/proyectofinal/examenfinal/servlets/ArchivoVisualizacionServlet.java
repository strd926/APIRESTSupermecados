package com.proyectofinal.examenfinal.servlets;

import com.proyectofinal.examenfinal.services.ArchivoClinicoService;
import com.proyectofinal.examenfinal.models.ArchivoClinico;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;

@WebServlet("/archivo/visualizar/*")
public class ArchivoVisualizacionServlet extends HttpServlet {

    @Inject
    private ArchivoClinicoService archivoClinicoService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        try {
            // Obtener el ID del archivo de la URL
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.length() <= 1) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID de archivo requerido");
                return;
            }
            
            String archivoIdStr = pathInfo.substring(1); // Remover el '/' inicial
            Long archivoId;
            
            try {
                archivoId = Long.parseLong(archivoIdStr);
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID de archivo inválido");
                return;
            }
            
            // Obtener el archivo
            ArchivoClinico archivo = archivoClinicoService.buscarPorId(archivoId);
            if (archivo == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Archivo no encontrado");
                return;
            }
            
            // Verificar que el archivo se puede visualizar
            if (!archivo.esImagen() && !archivo.esPdf()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, 
                    "Este tipo de archivo no se puede visualizar en el navegador");
                return;
            }
            
            // Obtener el contenido del archivo
            byte[] contenido = archivoClinicoService.descargarArchivo(archivoId);
            
            // Configurar la respuesta
            response.setContentType(archivo.getTipoMime());
            response.setContentLength(contenido.length);
            response.setHeader("Content-Disposition", 
                "inline; filename=\"" + archivo.getNombreOriginal() + "\"");
            
            // Escribir el contenido
            try (OutputStream output = response.getOutputStream()) {
                output.write(contenido);
                output.flush();
            }
            
        } catch (Exception e) {
            System.err.println("Error al visualizar archivo: " + e.getMessage());
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, 
                "Error interno del servidor");
        }
    }
}