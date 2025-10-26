package com.proyectofinal.examenfinal.utils;

import com.proyectofinal.examenfinal.config.PasswordUtil;

/**
 * Utilidad para generar hashes de contraseñas para el script de datos iniciales
 */
public class GenerarHashesContraseñas {
    
    public static void main(String[] args) {
        System.out.println("=== HASHES DE CONTRASEÑAS PARA DATOS INICIALES ===");
        System.out.println();
        
        // Generar hashes para las contraseñas del sistema
        String[] contraseñas = {"admin123", "doctor123", "recep123", "123456"};
        
        for (String contraseña : contraseñas) {
            String hash = PasswordUtil.hashPassword(contraseña);
            System.out.println("Contraseña: " + contraseña);
            System.out.println("Hash: " + hash);
            System.out.println();
        }
        
        System.out.println("=== SCRIPT SQL PARA ACTUALIZAR ===");
        System.out.println();
        
        // Generar hashes específicos para cada usuario
        String hashAdmin = PasswordUtil.hashPassword("admin123");
        String hashDoctor = PasswordUtil.hashPassword("doctor123");
        String hashRecep = PasswordUtil.hashPassword("recep123");
        String hashSimple = PasswordUtil.hashPassword("123456");
        
        System.out.println("-- Actualizar contraseñas con hashes correctos");
        System.out.println("UPDATE usuario SET password = '" + hashAdmin + "' WHERE username = 'admin';");
        System.out.println("UPDATE usuario SET password = '" + hashDoctor + "' WHERE username = 'dr.martinez';");
        System.out.println("UPDATE usuario SET password = '" + hashDoctor + "' WHERE username = 'dra.lopez';");
        System.out.println("UPDATE usuario SET password = '" + hashRecep + "' WHERE username = 'recepcion1';");
        System.out.println();
        System.out.println("-- O usar contraseña simple '123456' para todos:");
        System.out.println("UPDATE usuario SET password = '" + hashSimple + "' WHERE username = 'admin';");
        System.out.println("UPDATE usuario SET password = '" + hashSimple + "' WHERE username = 'dr.martinez';");
        System.out.println("UPDATE usuario SET password = '" + hashSimple + "' WHERE username = 'dra.lopez';");
        System.out.println("UPDATE usuario SET password = '" + hashSimple + "' WHERE username = 'recepcion1';");
        System.out.println("COMMIT;");
    }
}