package com.proyecto.proyecto.repository;

import com.proyecto.proyecto.model.Mensaje;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MensajeRepository extends JpaRepository<Mensaje, Long> {
    List<Mensaje> findAllByOrderByFechaEnvioAsc();
    List<Mensaje> findByLeidoFalseOrderByFechaEnvioAsc(Boolean leido);
}
