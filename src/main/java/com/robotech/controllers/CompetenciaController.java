package com.robotech.controllers;

import com.robotech.dto.*;
import com.robotech.models.Competencia;
import com.robotech.models.Enfrentamiento;
import com.robotech.models.Participante;
import com.robotech.services.CompetenciaService;
import com.robotech.services.RankingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/competencias")
@RequiredArgsConstructor
@Tag(name = "Competencias", description = "Gestión de competencias y enfrentamientos")
public class CompetenciaController {

    private final CompetenciaService competenciaService;
    private final RankingService rankingService;
    private final com.robotech.repositories.UserRepository userRepository;

    @Operation(summary = "Obtener competencias por torneo", description = "Retorna todas las competencias de un torneo específico")
    @GetMapping("/torneo/{torneoId}")
    public ResponseEntity<List<CompetenciaDTO>> getCompetenciasByTorneo(@PathVariable Long torneoId) {
        try {
            List<Competencia> competencias = competenciaService.getCompetenciasByTorneo(torneoId);
            List<CompetenciaDTO> competenciaDTOs = competencias.stream().map(this::convertToCompetenciaDTO).collect(Collectors.toList());
            return ResponseEntity.ok(competenciaDTOs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @Operation(summary = "Generar enfrentamientos", description = "Genera enfrentamientos para una competencia usando el sistema especificado")
    @PostMapping("/{competenciaId}/enfrentamientos/generar")
    public ResponseEntity<?> generarEnfrentamientos(
            @PathVariable Long competenciaId,
            @RequestBody Map<String, String> request) {
        
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Long juezId = getCurrentUserId(authentication);
            
            String sistema = request.get("sistema");
            if (sistema == null || sistema.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("El campo 'sistema' es requerido (ELIMINATORIA, ROUND_ROBIN, SUIZO)");
            }
            
            List<Enfrentamiento> enfrentamientos = competenciaService.generarEnfrentamientos(competenciaId, sistema, juezId);
            List<EnfrentamientoDTO> enfrentamientoDTOs = enfrentamientos.stream().map(this::convertToEnfrentamientoDTO).collect(Collectors.toList());
            return ResponseEntity.ok(enfrentamientoDTOs);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @Operation(summary = "Registrar resultado", description = "Registra el resultado de un enfrentamiento")
    @PutMapping("/enfrentamientos/{enfrentamientoId}/resultado")
    public ResponseEntity<?> registrarResultado(
            @PathVariable Long enfrentamientoId,
            @RequestBody Map<String, Integer> resultado) {
        
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Long juezId = getCurrentUserId(authentication);
            
            Integer puntos1 = resultado.get("puntos1");
            Integer puntos2 = resultado.get("puntos2");
            
            if (puntos1 == null || puntos2 == null) {
                return ResponseEntity.badRequest().body("Los campos 'puntos1' y 'puntos2' son requeridos");
            }
            
            Enfrentamiento enfrentamiento = competenciaService.registrarResultado(enfrentamientoId, puntos1, puntos2, juezId);
            EnfrentamientoDTO enfrentamientoDTO = convertToEnfrentamientoDTO(enfrentamiento);
            return ResponseEntity.ok(enfrentamientoDTO);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
        }
    }

    @Operation(summary = "Obtener enfrentamientos", description = "Obtiene todos los enfrentamientos de una competencia")
    @GetMapping("/{competenciaId}/enfrentamientos")
    public ResponseEntity<List<EnfrentamientoDTO>> getEnfrentamientos(@PathVariable Long competenciaId) {
        try {
            List<Enfrentamiento> enfrentamientos = competenciaService.getEnfrentamientosByCompetencia(competenciaId);
            List<EnfrentamientoDTO> enfrentamientoDTOs = enfrentamientos.stream().map(this::convertToEnfrentamientoDTO).collect(Collectors.toList());
            return ResponseEntity.ok(enfrentamientoDTOs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @Operation(summary = "Obtener ranking", description = "Obtiene el ranking de una competencia")
    @GetMapping("/{competenciaId}/ranking")
    public ResponseEntity<List<ParticipanteDTO>> getRankingCompetencia(@PathVariable Long competenciaId) {
        try {
            List<Participante> ranking = rankingService.calcularRankingPorCompetencia(competenciaId);
            List<ParticipanteDTO> rankingDTO = ranking.stream().map(this::convertToParticipanteDTO).collect(Collectors.toList());
            return ResponseEntity.ok(rankingDTO);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @Operation(summary = "Endpoint de prueba", description = "Verifica que el servicio de competencias funciona")
    @GetMapping("/test")
    public String test() {
        return "Competencias endpoint funcionando - " + java.time.LocalDateTime.now();
    }

    private Long getCurrentUserId(Authentication authentication) {
        try {
            String email = authentication.getName();
            var user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
            return user.getId();
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener ID del usuario: " + e.getMessage());
        }
    }

    private CompetenciaDTO convertToCompetenciaDTO(Competencia competencia) {
        CompetenciaDTO dto = new CompetenciaDTO();
        dto.setId(competencia.getId());
        dto.setNombre(competencia.getNombre());
        dto.setDescripcion(competencia.getDescripcion());
        // Solo usamos campos que existen en tu entidad Competencia
        if (competencia.getTorneo() != null) {
            dto.setTorneoId(competencia.getTorneo().getId());
            dto.setTorneoNombre(competencia.getTorneo().getNombre());
        }
        return dto;
    }

    private EnfrentamientoDTO convertToEnfrentamientoDTO(Enfrentamiento enfrentamiento) {
        EnfrentamientoDTO dto = new EnfrentamientoDTO();
        dto.setId(enfrentamiento.getId());
        if (enfrentamiento.getParticipante1() != null && enfrentamiento.getParticipante1().getUsuario() != null) {
            dto.setParticipante1Nombre(enfrentamiento.getParticipante1().getUsuario().getNombre() + " " + enfrentamiento.getParticipante1().getUsuario().getApellido());
            dto.setParticipante1Robot(enfrentamiento.getParticipante1().getNombreRobot());
        }
        if (enfrentamiento.getParticipante2() != null && enfrentamiento.getParticipante2().getUsuario() != null) {
            dto.setParticipante2Nombre(enfrentamiento.getParticipante2().getUsuario().getNombre() + " " + enfrentamiento.getParticipante2().getUsuario().getApellido());
            dto.setParticipante2Robot(enfrentamiento.getParticipante2().getNombreRobot());
        }
        dto.setPuntosParticipante1(enfrentamiento.getPuntosParticipante1());
        dto.setPuntosParticipante2(enfrentamiento.getPuntosParticipante2());
        dto.setResultado(enfrentamiento.getResultado());
        dto.setRonda(enfrentamiento.getRonda());
        dto.setFechaEnfrentamiento(enfrentamiento.getFechaEnfrentamiento());
        if (enfrentamiento.getJuez() != null) {
            dto.setJuezNombre(enfrentamiento.getJuez().getNombre() + " " + enfrentamiento.getJuez().getApellido());
        }
        return dto;
    }

    private ParticipanteDTO convertToParticipanteDTO(Participante participante) {
        ParticipanteDTO dto = new ParticipanteDTO();
        dto.setId(participante.getId());
        dto.setNombreRobot(participante.getNombreRobot());
        dto.setDescripcionRobot(participante.getDescripcionRobot());
        dto.setPuntuacionTotal(participante.getPuntuacionTotal() != null ? participante.getPuntuacionTotal() : 0);
        dto.setPartidosGanados(participante.getPartidosGanados() != null ? participante.getPartidosGanados() : 0);
        dto.setPartidosPerdidos(participante.getPartidosPerdidos() != null ? participante.getPartidosPerdidos() : 0);
        dto.setPartidosEmpatados(participante.getPartidosEmpatados() != null ? participante.getPartidosEmpatados() : 0);
        dto.setEfectividad(rankingService.calcularEfectividad(participante));
        dto.setUsuarioId(participante.getUsuario().getId());
        dto.setUsuarioNombre(participante.getUsuario().getNombre() + " " + participante.getUsuario().getApellido());
        dto.setUsuarioEmail(participante.getUsuario().getEmail());
        if (participante.getUsuario().getClub() != null) {
            dto.setClubId(participante.getUsuario().getClub().getId());
            dto.setClubNombre(participante.getUsuario().getClub().getNombre());
        }
        dto.setCompetenciaId(participante.getCompetencia().getId());
        dto.setCompetenciaNombre(participante.getCompetencia().getNombre());
        return dto;
    }
}