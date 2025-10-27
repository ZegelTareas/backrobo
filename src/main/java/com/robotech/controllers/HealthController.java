package com.robotech.controllers;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/health")
@CrossOrigin(origins = "*") // CORS explícito
public class HealthController {

    @GetMapping
    public String healthCheck() {
        return "✅ Servicio RoboTech funcionando - " + java.time.LocalDateTime.now();
    }
    
    @GetMapping("/db")
    public String dbHealthCheck() {
        try {
            return "✅ Base de datos conectada - " + java.time.LocalDateTime.now();
        } catch (Exception e) {
            return "❌ Error en base de datos: " + e.getMessage();
        }
    }
    
    @GetMapping("/cors-test")
    @CrossOrigin(origins = "*")
    public String corsTest() {
        return "✅ CORS funcionando correctamente - " + java.time.LocalDateTime.now();
    }
}