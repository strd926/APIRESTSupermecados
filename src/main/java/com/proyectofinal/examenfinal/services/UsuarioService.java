package com.proyectofinal.examenfinal.services;

import com.proyectofinal.examenfinal.config.PasswordUtil;
import com.proyectofinal.examenfinal.enums.RolUsuario;
import com.proyectofinal.examenfinal.models.Usuario;
import com.proyectofinal.examenfinal.repositories.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class UsuarioService {

    @Inject
    private UsuarioRepository usuarioRepository;

    /**
     * Obtiene todos los usuarios (activos e inactivos)
     */
    public List<Usuario> obtenerTodos() {
        return usuarioRepository.findAllOrderedByStatus();
    }

    /**
     * Obtiene todos los usuarios activos
     */
    public List<Usuario> obtenerActivos() {
        return usuarioRepository.findAllActive();
    }

    /**
     * Busca un usuario por ID
     */
    public Usuario obtenerPorId(Long id) {
        return usuarioRepository.find(id);
    }

    /**
     * Busca un usuario por username
     */
    public Optional<Usuario> obtenerPorUsername(String username) {
        return usuarioRepository.findByUsername(username);
    }

    /**
     * Busca un usuario por email
     */
    public Optional<Usuario> obtenerPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    /**
     * Obtiene usuarios por rol
     */
    public List<Usuario> obtenerPorRol(RolUsuario rol) {
        return usuarioRepository.findByRol(rol);
    }

    /**
     * Autentica un usuario con username y contraseña
     */
    public Optional<Usuario> autenticar(String username, String password) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByUsername(username);
        
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            
            // Verificar que el usuario esté activo
            if (!usuario.getActivo()) {
                return Optional.empty();
            }
            
            // Verificar contraseña
            if (PasswordUtil.verifyPassword(password, usuario.getPassword())) {
                // Actualizar último acceso
                usuario.actualizarUltimoAcceso();
                usuarioRepository.save(usuario);
                return Optional.of(usuario);
            }
        }
        
        return Optional.empty();
    }

    /**
     * Guarda un usuario (crear o actualizar)
     */
    public Usuario guardar(Usuario usuario) {
        try {
            System.out.println("Guardando usuario: " + usuario.toString());
            
            // Validar unicidad de username
            if (usuarioRepository.existsByUsernameAndIdNot(usuario.getUsername(), usuario.getId())) {
                throw new IllegalArgumentException("Ya existe un usuario con ese nombre de usuario");
            }

            // Validar unicidad de email
            if (usuarioRepository.existsByEmailAndIdNot(usuario.getEmail(), usuario.getId())) {
                throw new IllegalArgumentException("Ya existe un usuario con ese email");
            }

            // Manejar contraseña
            if (usuario.getId() == null) {
                // Usuario nuevo: la contraseña es obligatoria
                if (usuario.getPassword() == null || usuario.getPassword().trim().isEmpty()) {
                    throw new IllegalArgumentException("La contraseña es requerida para usuarios nuevos");
                }
                System.out.println("Hasheando contraseña para usuario nuevo");
                String hashedPassword = PasswordUtil.hashPassword(usuario.getPassword());
                usuario.setPassword(hashedPassword);
            } else {
                // Usuario existente: solo hashear si se proporciona nueva contraseña
                if (usuario.getPassword() != null && !usuario.getPassword().trim().isEmpty()) {
                    // Se proporcionó nueva contraseña, hashearla
                    System.out.println("Hasheando nueva contraseña para usuario existente");
                    String hashedPassword = PasswordUtil.hashPassword(usuario.getPassword());
                    usuario.setPassword(hashedPassword);
                } else {
                    // No se proporcionó nueva contraseña, mantener la existente
                    Usuario usuarioExistente = usuarioRepository.find(usuario.getId());
                    if (usuarioExistente != null) {
                        usuario.setPassword(usuarioExistente.getPassword());
                    }
                }
            }

            System.out.println("Llamando a usuarioRepository.save()");
            Usuario usuarioGuardado = usuarioRepository.save(usuario);
            System.out.println("Usuario guardado exitosamente con ID: " + usuarioGuardado.getId());
            return usuarioGuardado;
            
        } catch (Exception e) {
            System.err.println("Error en UsuarioService.guardar(): " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    /**
     * Cambia la contraseña de un usuario
     */
    public boolean cambiarContrasena(Long usuarioId, String contrasenaActual, String nuevaContrasena) {
        Usuario usuario = usuarioRepository.find(usuarioId);
        if (usuario == null) {
            return false;
        }

        // Verificar contraseña actual
        if (!PasswordUtil.verifyPassword(contrasenaActual, usuario.getPassword())) {
            return false;
        }

        // Establecer nueva contraseña
        String hashedPassword = PasswordUtil.hashPassword(nuevaContrasena);
        usuario.setPassword(hashedPassword);
        usuarioRepository.save(usuario);

        return true;
    }

    /**
     * Resetea la contraseña de un usuario y genera una temporal
     */
    public String resetearContrasena(Long usuarioId) {
        Usuario usuario = usuarioRepository.find(usuarioId);
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario no encontrado");
        }

        String nuevaContrasena = PasswordUtil.generateTemporaryPassword();
        String hashedPassword = PasswordUtil.hashPassword(nuevaContrasena);
        usuario.setPassword(hashedPassword);
        usuarioRepository.save(usuario);

        return nuevaContrasena;
    }

    /**
     * Activa o desactiva un usuario
     */
    public void cambiarEstado(Long usuarioId, boolean activo) {
        Usuario usuario = usuarioRepository.find(usuarioId);
        if (usuario != null) {
            usuario.setActivo(activo);
            usuarioRepository.save(usuario);
        }
    }

    /**
     * Elimina un usuario (soft delete - lo desactiva)
     */
    public void eliminar(Long usuarioId) {
        System.out.println("Desactivando usuario con ID: " + usuarioId);
        cambiarEstado(usuarioId, false);
    }

    /**
     * Busca usuarios por nombre
     */
    public List<Usuario> buscarPorNombre(String nombre) {
        return usuarioRepository.findByNombreContaining(nombre);
    }

    /**
     * Obtiene estadísticas de usuarios por rol
     */
    public long contarPorRol(RolUsuario rol) {
        return usuarioRepository.countByRol(rol);
    }

    /**
     * Verifica si la contraseña ha cambiado (método auxiliar)
     */
    private boolean isPasswordChanged(Usuario usuario) {
        if (usuario.getId() == null) {
            return true; // Usuario nuevo
        }

        Usuario usuarioExistente = usuarioRepository.find(usuario.getId());
        return usuarioExistente != null && 
               !usuarioExistente.getPassword().equals(usuario.getPassword());
    }

    /**
     * Crea el usuario administrador por defecto si no existe
     */
    public void crearAdministradorPorDefecto() {
        Optional<Usuario> adminExistente = usuarioRepository.findByUsername("admin");
        
        if (adminExistente.isEmpty()) {
            Usuario admin = new Usuario();
            admin.setUsername("admin");
            admin.setPassword("admin123"); // Se hasheará automáticamente en guardar()
            admin.setNombreCompleto("Administrador del Sistema");
            admin.setEmail("admin@clinica.com");
            admin.setRol(RolUsuario.ADMINISTRADOR);
            admin.setActivo(true);
            
            guardar(admin);
        }
    }

    /**
     * Inicializa datos básicos del sistema
     */
    @jakarta.annotation.PostConstruct
    public void inicializarDatos() {
        try {
            crearAdministradorPorDefecto();
        } catch (Exception e) {
            // Log del error pero no fallar la aplicación
            System.err.println("Error al crear usuario administrador por defecto: " + e.getMessage());
        }
    }
}