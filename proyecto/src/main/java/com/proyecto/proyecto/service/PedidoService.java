package com.proyecto.proyecto.service;

import com.proyecto.proyecto.model.Pedido;
import com.proyecto.proyecto.model.EstadoPedido;
import com.proyecto.proyecto.model.Usuario;
import com.proyecto.proyecto.repository.PedidoRepository;
import com.proyecto.proyecto.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PedidoService {
    
    @Autowired
    private PedidoRepository pedidoRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    public Pedido crearPedido(Long usuarioId, List<String> detalles, BigDecimal total) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);
        if (usuarioOpt.isPresent()) {
            Pedido pedido = new Pedido();
            pedido.setUsuario(usuarioOpt.get());
            pedido.setDetalles(detalles);
            pedido.setTotal(total);
            pedido.setEstado(EstadoPedido.PENDIENTE);
            return pedidoRepository.save(pedido);
        }
        return null;
    }
    
    // AQUI SE CREA EL HILO: La anotacion @Async ejecuta este metodo en un hilo separado del Thread Pool
    @Async
    public void procesarPedido(Long pedidoId) {
        // Este metodo NO bloquea la solicitud HTTP - retorna inmediatamente
        // El procesamiento ocurre en background en un hilo independiente
        Optional<Pedido> pedidoOpt = pedidoRepository.findById(pedidoId);
        if (pedidoOpt.isPresent()) {
            Pedido pedido = pedidoOpt.get();
            // Se obtiene el nombre del hilo que esta ejecutando este metodo
            String nombreHilo = Thread.currentThread().getName();
            pedido.setNumeroHilo(nombreHilo);

            System.out.println(">>> USO DEL HILO: procesando pedido en hilo " + nombreHilo);
            
            System.out.println("\n=== PROCESAMIENTO DE PEDIDO ===");
            System.out.println("Pedido #" + pedido.getId() + " procesándose");
            System.out.println("Hilo: " + nombreHilo);
            System.out.println("Usuario: " + pedido.getUsuario().getNombre());
            System.out.println("Total: $" + pedido.getTotal());
            System.out.println("Iniciado: " + LocalDateTime.now());
            
            // ABRIENDO EL TRY CORRECTAMENTE PARA EL MANEJO DE HILOS
            try {
                // Simular tiempo de procesamiento
                System.out.println("Preparando pedido...");
                pedido.setEstado(EstadoPedido.PREPARANDO);
                pedidoRepository.save(pedido);
                
                // El hilo "duerme" 3 segundos pero NO bloquea el servidor
                Thread.sleep(3000);
                
                System.out.println("Pedido #" + pedido.getId() + " listo para servir");
                pedido.setEstado(EstadoPedido.LISTO);
                pedidoRepository.save(pedido);
                
                System.out.println("Completado: " + LocalDateTime.now());
                System.out.println("============================");
                // 🔴 AQUÍ MUERE EL HILO: Cuando termina este método, el hilo regresa al Thread Pool
                System.out.println("\n");
                
            } catch (InterruptedException e) {
                // Si hay error, se interrumpe el hilo correctamente
                System.out.println("Error procesando pedido: " + e.getMessage());
                Thread.currentThread().interrupt();  // 🔴 AQUÍ MUERE EL HILO: si hay interrupción
            }
        }
    }
    
    public Optional<Pedido> obtenerPorId(Long id) {
        return pedidoRepository.findById(id);
    }
    
    public List<Pedido> obtenerPedidosDelUsuario(Long usuarioId) {
        return pedidoRepository.findByUsuarioIdOrderByFechaCreacionDesc(usuarioId);
    }
    
    public List<Pedido> obtenerPorEstado(EstadoPedido estado) {
        return pedidoRepository.findByEstado(estado);
    }
    
    public List<Pedido> obtenerTodos() {
        return pedidoRepository.findAll();
    }

    public List<Pedido> obtenerPedidosDelDia() {
        LocalDate hoy = LocalDate.now();
        return pedidoRepository.findAll().stream()
                .filter(pedido -> pedido.getFechaCreacion() != null)
                .filter(pedido -> pedido.getFechaCreacion().toLocalDate().equals(hoy))
                .sorted((a, b) -> b.getFechaCreacion().compareTo(a.getFechaCreacion()))
                .toList();
    }
    
    public Pedido actualizarEstado(Long pedidoId, EstadoPedido nuevoEstado) {
        Optional<Pedido> pedidoOpt = pedidoRepository.findById(pedidoId);
        if (pedidoOpt.isPresent()) {
            Pedido pedido = pedidoOpt.get();
            pedido.setEstado(nuevoEstado);
            if (nuevoEstado == EstadoPedido.ENTREGADO) {
                pedido.setFechaCompletado(LocalDateTime.now());
            }
            return pedidoRepository.save(pedido);
        }
        return null;
    }
}