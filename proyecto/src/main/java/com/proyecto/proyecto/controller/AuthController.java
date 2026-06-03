package com.proyecto.proyecto.controller;

import com.proyecto.proyecto.model.Usuario;
import com.proyecto.proyecto.model.RolUsuario;
import com.proyecto.proyecto.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import java.util.Optional;

@Controller
@RequestMapping("/")
public class AuthController {
    
    @Autowired
    private UsuarioService usuarioService;
    
    @GetMapping("login")
    public String mostrarLogin() {
        return "login";
    }
    
    @GetMapping("registro")
    public String mostrarRegistro() {
        return "registro";
    }
    
    @PostMapping("registrar")
    public String registrar(@RequestParam String email, 
                           @RequestParam String nombre,
                           @RequestParam String contraseña,
                           @RequestParam(defaultValue = "CLIENTE") String rol,
                           HttpSession session) {
        try {
            Usuario usuario = usuarioService.registrar(email, nombre, contraseña, RolUsuario.valueOf(rol));
            session.setAttribute("usuarioId", usuario.getId());
            session.setAttribute("usuarioNombre", usuario.getNombre());
            session.setAttribute("usuarioRol", usuario.getRol());
            return "redirect:/";
        } catch (Exception e) {
            return "redirect:/registro?error=true";
        }
    }
    
    @PostMapping("login")
    public String login(@RequestParam String email, 
                       @RequestParam String contraseña,
                       HttpSession session,
                       Model model) {
        Optional<Usuario> usuario = usuarioService.autenticar(email, contraseña);
        if (usuario.isPresent()) {
            session.setAttribute("usuarioId", usuario.get().getId());
            session.setAttribute("usuarioNombre", usuario.get().getNombre());
            session.setAttribute("usuarioRol", usuario.get().getRol());
            return "redirect:/";
        } else {
            model.addAttribute("error", "Credenciales inválidas");
            return "login";
        }
    }
    
    @GetMapping("logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
