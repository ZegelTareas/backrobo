package com.robotech.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class TorneoDTO {
    private Long id;
    private String nombre;
    private String descripcion;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private String estado;
    private Integer maxParticipantes;
    // Quitamos categorias si no existe en tu entidad
}