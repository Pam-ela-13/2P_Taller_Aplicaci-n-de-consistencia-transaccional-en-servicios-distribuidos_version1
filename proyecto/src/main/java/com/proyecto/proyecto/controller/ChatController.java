package com.proyecto.proyecto.controller;

import com.proyecto.proyecto.model.Mensaje;
import com.proyecto.proyecto.service.MensajeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/chat")
public class ChatController {
    
    @Autowired
    private MensajeService mensajeService;
    
    @GetMapping
    public String mostrarChat(Model model, HttpSession session) {
        Long usuarioId = (Long) session.getAttribute("usuarioId");
        if (usuarioId == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("mensajes", mensajeService.obtenerTodosMensajes());
        model.addAttribute("usuarioId", usuarioId);
        model.addAttribute("usuarioNombre", session.getAttribute("usuarioNombre"));
        
        return "chat";
    }
    
    @PostMapping("/enviar")
    @ResponseBody
    public Mensaje enviarMensaje(@RequestParam Long usuarioId,
                                @RequestParam String contenido) {
        return mensajeService.guardarMensaje(usuarioId, contenido, "cliente");
    }
}
