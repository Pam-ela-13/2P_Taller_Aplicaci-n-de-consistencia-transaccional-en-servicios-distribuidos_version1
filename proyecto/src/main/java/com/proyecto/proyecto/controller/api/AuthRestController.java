package com.proyecto.proyecto.controller.api;

import com.proyecto.proyecto.model.Usuario;
import com.proyecto.proyecto.model.RolUsuario;
import com.proyecto.proyecto.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthRestController {

    @Autowired
    private UsuarioService usuarioService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        Optional<Usuario> usuario = usuarioService.autenticar(
            credentials.get("email"),
            obtenerContrasena(credentials)
        );

        if (usuario.isPresent()) {
            Map<String, Object> response = new HashMap<>();
            response.put("usuario", usuario.get());
            return ResponseEntity.ok(response);
        }

        return ResponseEntity.badRequest().build();
    }

    @PostMapping("/registro")
    public ResponseEntity<?> registro(@RequestBody Map<String, String> data) {
        try {
            Usuario usuario = usuarioService.registrar(
                data.get("email"),
                data.get("nombre"),
                obtenerContrasena(data),
                RolUsuario.valueOf(data.get("rol"))
            );

            Map<String, Object> response = new HashMap<>();
            response.put("usuario", usuario);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    private String obtenerContrasena(Map<String, String> data) {
        String contrasena = data.get("contrasena");
        return contrasena != null ? contrasena : data.get("contraseña");
    }
}
