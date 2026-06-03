package com.proyecto.proyecto.service;

import com.proyecto.proyecto.model.Usuario;
import com.proyecto.proyecto.model.RolUsuario;
import com.proyecto.proyecto.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;
import java.util.List;
import java.time.LocalDateTime;

@Service
public class UsuarioService {
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    public Usuario registrar(String email, String nombre, String contrasena, RolUsuario rol) {
        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        usuario.setNombre(nombre);
        usuario.setContrasena(contrasena);
        usuario.setRol(rol);
        return usuarioRepository.save(usuario);
    }
    
    public Optional<Usuario> autenticar(String email, String contrasena) {
        return usuarioRepository.findByEmailAndContrasena(email, contrasena);
    }
    
    public Optional<Usuario> obtenerPorId(Long id) {
        return usuarioRepository.findById(id);
    }
    
    public Optional<Usuario> obtenerPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }
    
    public Usuario marcarConectado(Long usuarioId) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            usuario.setConectado(true);
            usuario.setUltimaConexion(LocalDateTime.now());
            return usuarioRepository.save(usuario);
        }
        return null;
    }
    
    public Usuario marcarDesconectado(Long usuarioId) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            usuario.setConectado(false);
            usuario.setUltimaConexion(LocalDateTime.now());
            return usuarioRepository.save(usuario);
        }
        return null;
    }
    
    public List<Usuario> obtenerTodos() {
        return usuarioRepository.findAll();
    }
}
