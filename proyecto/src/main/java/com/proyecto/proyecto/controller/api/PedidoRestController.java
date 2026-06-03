package com.proyecto.proyecto.controller.api;

import com.proyecto.proyecto.model.Pedido;
import com.proyecto.proyecto.model.EstadoPedido;
import com.proyecto.proyecto.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/pedidos")
@CrossOrigin(origins = "http://localhost:3000")
public class PedidoRestController {

    @Autowired
    private PedidoService pedidoService;

    @PostMapping("/crear")
    public ResponseEntity<Pedido> crearPedido(@RequestBody Map<String, Object> data) {
        Long usuarioId = Long.valueOf(data.get("usuarioId").toString());
        List<String> detalles = (List<String>) data.get("detalles");
        BigDecimal total = new BigDecimal(data.get("total").toString());

        Pedido pedido = pedidoService.crearPedido(usuarioId, detalles, total);
        return ResponseEntity.ok(pedido);
    }

    @PostMapping("/procesar/{id}")
    public ResponseEntity<String> procesarPedido(@PathVariable Long id) {
        pedidoService.procesarPedido(id);
        return ResponseEntity.ok("{\"status\":\"procesando\"}");
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<Pedido> obtenerPedidosDelUsuario(@PathVariable Long usuarioId) {
        return pedidoService.obtenerPedidosDelUsuario(usuarioId);
    }

    @GetMapping("/dia")
    public List<Pedido> obtenerPedidosDelDia() {
        return pedidoService.obtenerPedidosDelDia();
    }

    @PutMapping("/{id}/estado/{estado}")
    public ResponseEntity<Pedido> actualizarEstado(@PathVariable Long id, @PathVariable EstadoPedido estado) {
        Pedido pedido = pedidoService.actualizarEstado(id, estado);
        if (pedido == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(pedido);
    }

    @GetMapping("/{id}")
    public Pedido obtenerPorId(@PathVariable Long id) {
        return pedidoService.obtenerPorId(id).orElse(null);
    }
}
