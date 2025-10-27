package com.robotech.controllers;

import com.robotech.dto.ParticipanteDTO;
import com.robotech.dto.TorneoDTO;
import com.robotech.models.Participante;
import com.robotech.models.Torneo;
import com.robotech.services.TorneoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/torneos")
@RequiredArgsConstructor
public class TorneoController {

    private final TorneoService torneoService;
    private final com.robotech.services.RankingService rankingService;
    private final com.robotech.repositories.UserRepository userRepository;

    @GetMapping
    public List<TorneoDTO> getAllTorneos() {
        List<Torneo> torneos = torneoService.getAllTorneos();
        return torneos.stream().map(this::convertToTorneoDTO).collect(Collectors.toList());
    }

    @GetMapping("/activos")
    public List<TorneoDTO> getTorneosActivos() {
        List<Torneo> torneos = torneoService.getTorneosActivos();
        return torneos.stream().map(this::convertToTorneoDTO).collect(Collectors.toList());
    }

    @PostMapping
    public ResponseEntity<TorneoDTO> createTorneo(@RequestBody Torneo torneo) {
        Torneo createdTorneo = torneoService.createTorneo(torneo);
        return ResponseEntity.ok(convertToTorneoDTO(createdTorneo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TorneoDTO> updateTorneo(@PathVariable Long id, @RequestBody Torneo torneo) {
        Torneo updatedTorneo = torneoService.updateTorneo(id, torneo);
        return ResponseEntity.ok(convertToTorneoDTO(updatedTorneo));
    }

    @PostMapping("/{torneoId}/competencias/{competenciaId}/unirse")
    public ResponseEntity<ParticipanteDTO> unirseATorneo(
            @PathVariable Long torneoId,
            @PathVariable Long competenciaId,
            @RequestBody Map<String, String> request) {
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long usuarioId = getCurrentUserId(authentication);
        
        String nombreRobot = request.get("nombreRobot");
        String descripcionRobot = request.get("descripcionRobot");
        
        Participante participante = torneoService.unirseATorneo(
            torneoId, competenciaId, usuarioId, nombreRobot, descripcionRobot);
        
        return ResponseEntity.ok(convertToParticipanteDTO(participante));
    }

    @GetMapping("/{id}/ranking")
    public List<ParticipanteDTO> getRanking(@PathVariable Long id) {
        List<Participante> participantes = torneoService.getRankingByTorneo(id);
        return participantes.stream().map(this::convertToParticipanteDTO).collect(Collectors.toList());
    }

    private Long getCurrentUserId(Authentication authentication) {
        String email = authentication.getName();
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return user.getId();
    }

    private TorneoDTO convertToTorneoDTO(Torneo torneo) {
        TorneoDTO dto = new TorneoDTO();
        dto.setId(torneo.getId());
        dto.setNombre(torneo.getNombre());
        dto.setDescripcion(torneo.getDescripcion());
        dto.setFechaInicio(torneo.getFechaInicio());
        dto.setFechaFin(torneo.getFechaFin());
        dto.setEstado(torneo.getEstado());
        dto.setMaxParticipantes(torneo.getMaxParticipantes());
        // Quitamos categorias si no existe en tu entidad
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