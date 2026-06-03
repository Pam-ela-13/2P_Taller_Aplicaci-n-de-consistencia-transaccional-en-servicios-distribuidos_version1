package com.proyecto.proyecto.controller.api;

import com.proyecto.proyecto.model.RecomendacionIA;
import com.proyecto.proyecto.service.RecomendacionIAService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/recomendaciones")
@CrossOrigin(origins = "http://localhost:3000")
public class RecomendacionRestController {

    @Autowired
    private RecomendacionIAService recomendacionIAService;

    @GetMapping
    public List<RecomendacionIA> obtenerRecomendaciones() {
        return recomendacionIAService.obtenerRecomendaciones();
    }
}
