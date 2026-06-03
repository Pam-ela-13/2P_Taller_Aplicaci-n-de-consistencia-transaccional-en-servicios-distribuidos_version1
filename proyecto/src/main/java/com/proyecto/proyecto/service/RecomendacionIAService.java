package com.proyecto.proyecto.service;

import com.proyecto.proyecto.model.RecomendacionIA;
import com.proyecto.proyecto.repository.RecomendacionIARepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class RecomendacionIAService {
    
    @Autowired
    private RecomendacionIARepository recomendacionIARepository;
    
    public List<RecomendacionIA> obtenerRecomendaciones() {
        return recomendacionIARepository.findAllByOrderByOrdenAsc();
    }
    
    public Optional<RecomendacionIA> obtenerPorId(Long id) {
        return recomendacionIARepository.findById(id);
    }
    
    public RecomendacionIA guardar(RecomendacionIA recomendacion) {
        return recomendacionIARepository.save(recomendacion);
    }
}
