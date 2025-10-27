package com.robotech.controllers;

import com.robotech.dto.ClubDTO;
import com.robotech.models.Club;
import com.robotech.services.ClubService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/clubs")
@RequiredArgsConstructor
@Tag(name = "Clubs", description = "Gestión de clubs de robótica")
@SecurityRequirement(name = "bearerAuth")
public class ClubController {

    private final ClubService clubService;
    private final com.robotech.repositories.UserRepository userRepository;

    @Operation(summary = "Obtener todos los clubs", description = "Retorna la lista de todos los clubs disponibles")
    @GetMapping
    public List<ClubDTO> getAllClubs() {
        List<Club> clubs = clubService.getAllClubs();
        return clubs.stream().map(this::convertToClubDTO).collect(Collectors.toList());
    }

    @Operation(summary = "Crear club", description = "Crea un nuevo club (requiere rol CLUB_OWNER)")
    @PostMapping
    public ResponseEntity<ClubDTO> createClub(@RequestBody Club club) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        Club createdClub = clubService.createClub(club, user.getId());
        return ResponseEntity.ok(convertToClubDTO(createdClub));
    }

    @Operation(summary = "Obtener mi club", description = "Obtiene el club del usuario autenticado (CLUB_OWNER)")
    @GetMapping("/my-club")
    public ResponseEntity<ClubDTO> getMyClub() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        Club club = clubService.getClubByOwner(user.getId());
        return ResponseEntity.ok(convertToClubDTO(club));
    }

    @Operation(summary = "Endpoint de prueba", description = "Endpoint simple para probar la conexión")
    @GetMapping("/test")
    public String test() {
        return "Club endpoint funcionando - " + java.time.LocalDateTime.now();
    }

    private ClubDTO convertToClubDTO(Club club) {
        ClubDTO dto = new ClubDTO();
        dto.setId(club.getId());
        dto.setNombre(club.getNombre());
        dto.setDescripcion(club.getDescripcion());
        dto.setCiudad(club.getCiudad());
        dto.setPais(club.getPais());
        if (club.getOwner() != null) {
            dto.setOwnerId(club.getOwner().getId());
            dto.setOwnerNombre(club.getOwner().getNombre() + " " + club.getOwner().getApellido());
        }
        dto.setCantidadMiembros(club.getMiembros() != null ? club.getMiembros().size() : 0);
        return dto;
    }
}