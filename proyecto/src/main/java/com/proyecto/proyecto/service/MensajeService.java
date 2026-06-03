package com.proyecto.proyecto.service;

import com.proyecto.proyecto.model.Mensaje;
import com.proyecto.proyecto.model.Usuario;
import com.proyecto.proyecto.repository.MensajeRepository;
import com.proyecto.proyecto.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class MensajeService {
    
    @Autowired
    private MensajeRepository mensajeRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    public Mensaje guardarMensaje(Long usuarioId, String contenido, String tipo) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);
        if (usuarioOpt.isPresent()) {
            Mensaje mensaje = new Mensaje();
            mensaje.setUsuario(usuarioOpt.get());
            mensaje.setContenido(contenido);
            mensaje.setTipo(tipo);
            return mensajeRepository.save(mensaje);
        }
        return null;
    }
    
    public List<Mensaje> obtenerTodosMensajes() {
        return mensajeRepository.findAllByOrderByFechaEnvioAsc();
    }
    
    public List<Mensaje> obtenerMensajesNoLeidos() {
        return mensajeRepository.findByLeidoFalseOrderByFechaEnvioAsc(false);
    }
    
    public Mensaje marcarComoLeido(Long mensajeId) {
        Optional<Mensaje> mensajeOpt = mensajeRepository.findById(mensajeId);
        if (mensajeOpt.isPresent()) {
            Mensaje mensaje = mensajeOpt.get();
            mensaje.setLeido(true);
            return mensajeRepository.save(mensaje);
        }
        return null;
    }
}
