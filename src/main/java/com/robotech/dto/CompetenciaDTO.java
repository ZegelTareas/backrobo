package com.robotech.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CompetenciaDTO {
    private Long id;
    private String nombre;
    private String descripcion;
    // Quitamos tipo, estado y fechaCreacion si no existen en tu entidad
    private Long torneoId;
    private String torneoNombre;
}