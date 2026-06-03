package com.proyecto.proyecto.controller;

import com.proyecto.proyecto.model.Pedido;
import com.proyecto.proyecto.model.EstadoPedido;
import com.proyecto.proyecto.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.Arrays;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {
    
    @Autowired
    private PedidoService pedidoService;
    
    @GetMapping
    public String listarPedidos(Model model, HttpSession session) {
        Long usuarioId = (Long) session.getAttribute("usuarioId");
        if (usuarioId == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("pedidos", pedidoService.obtenerPedidosDelUsuario(usuarioId));
        model.addAttribute("usuarioId", usuarioId);
        
        return "pedidos";
    }
    
    @PostMapping("/crear")
    @ResponseBody
    public Pedido crearPedido(@RequestParam Long usuarioId,
                             @RequestParam String detalles,
                             @RequestParam BigDecimal total) {
        // Convertir detalles a lista
        java.util.List<String> detallesList = Arrays.asList(detalles.split(","));
        return pedidoService.crearPedido(usuarioId, detallesList, total);
    }
    
    @PostMapping("/procesar/{id}")
    @ResponseBody
    public String procesarPedido(@PathVariable Long id) {
        pedidoService.procesarPedido(id);
        return "{\"status\":\"procesando\"}";
    }
    
    @PostMapping("/estado/{id}")
    @ResponseBody
    public Pedido actualizarEstado(@PathVariable Long id, 
                                   @RequestParam String estado) {
        return pedidoService.actualizarEstado(id, EstadoPedido.valueOf(estado));
    }
}
