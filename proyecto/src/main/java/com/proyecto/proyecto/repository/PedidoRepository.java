package com.proyecto.proyecto.repository;

import com.proyecto.proyecto.model.Pedido;
import com.proyecto.proyecto.model.EstadoPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId);
    List<Pedido> findByEstado(EstadoPedido estado);
}
