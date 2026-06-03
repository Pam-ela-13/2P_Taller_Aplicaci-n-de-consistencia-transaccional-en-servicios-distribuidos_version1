package com.proyecto.proyecto.repository;

import com.proyecto.proyecto.model.Comprobante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ComprobanteRepository extends JpaRepository<Comprobante, Long> {
    List<Comprobante> findByPedidoId(Long pedidoId);
}
