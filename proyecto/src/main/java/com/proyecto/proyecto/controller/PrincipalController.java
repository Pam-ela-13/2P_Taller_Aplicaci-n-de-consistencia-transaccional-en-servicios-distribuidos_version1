package com.proyecto.proyecto.controller;

import com.proyecto.proyecto.model.Producto;
import com.proyecto.proyecto.service.ProductoService;
import com.proyecto.proyecto.service.RecomendacionIAService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/")
public class PrincipalController {
    
    @Autowired
    private ProductoService productoService;
    
    @Autowired
    private RecomendacionIAService recomendacionIAService;
    
    @GetMapping
    public String index(Model model, HttpSession session) {
        if (session.getAttribute("usuarioId") == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("productos", productoService.obtenerDisponibles());
        model.addAttribute("recomendaciones", recomendacionIAService.obtenerRecomendaciones());
        model.addAttribute("usuarioNombre", session.getAttribute("usuarioNombre"));
        model.addAttribute("usuarioId", session.getAttribute("usuarioId"));
        
        return "index";
    }
}
