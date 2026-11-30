package com.fieldify.fieldifybackend.controller;

import com.fieldify.fieldifybackend.dto.*;
import com.fieldify.fieldifybackend.model.Role;
import com.fieldify.fieldifybackend.model.User;
import com.fieldify.fieldifybackend.repository.UserRepository;
import com.fieldify.fieldifybackend.service.ManagerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Contrôleur REST pour l'espace gestionnaire.
 * Toutes les routes vérifient que l'utilisateur a le rôle MANAGER.
 */
@RestController
@RequestMapping("/api/manager")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ManagerController {

    private final ManagerService managerService;
    private final UserRepository userRepository;

    /**
     * Extrait et vérifie l'ID du gestionnaire depuis l'en-tête X-User-Id.
     */
    private Long getCurrentManagerId(@RequestHeader("X-User-Id") String userIdHeader) {
        if (userIdHeader == null || userIdHeader.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur non authentifié.");
        }
        Long userId;
        try {
            userId = Long.parseLong(userIdHeader);
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "X-User-Id invalide");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur non trouvé"));

        if (user.getRole() != Role.MANAGER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès réservé aux gestionnaires");
        }

        return userId;
    }

    // ==================== TERRAINS ====================

    /**
     * Crée un nouveau terrain.
     */
    @PostMapping("/terrains")
    public ResponseEntity<TerrainResponse> createTerrain(
            @RequestHeader("X-User-Id") String userIdHeader,
            @Valid @RequestBody CreateTerrainRequest request) {
        Long managerId = getCurrentManagerId(userIdHeader);
        TerrainResponse response = managerService.createTerrain(managerId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Liste les terrains du gestionnaire connecté.
     */
    @GetMapping("/terrains")
    public ResponseEntity<List<TerrainResponse>> getMyTerrains(
            @RequestHeader("X-User-Id") String userIdHeader) {
        Long managerId = getCurrentManagerId(userIdHeader);
        return ResponseEntity.ok(managerService.getMyTerrains(managerId));
    }

    /**
     * Met à jour un terrain existant.
     */
    @PutMapping("/terrains/{id}")
    public ResponseEntity<TerrainResponse> updateTerrain(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") String userIdHeader,
            @Valid @RequestBody CreateTerrainRequest request) {
        Long managerId = getCurrentManagerId(userIdHeader);
        return ResponseEntity.ok(managerService.updateTerrain(id, managerId, request));
    }

    /**
     * Désactive un terrain (soft delete).
     */
    @DeleteMapping("/terrains/{id}")
    public ResponseEntity<Void> deleteTerrain(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") String userIdHeader) {
        Long managerId = getCurrentManagerId(userIdHeader);
        managerService.deleteTerrain(id, managerId);
        return ResponseEntity.noContent().build();
    }

    // ==================== RESERVATIONS ====================

    /**
     * Liste toutes les demandes de réservation sur les terrains du gestionnaire.
     */
    @GetMapping("/reservations")
    public ResponseEntity<List<ReservationResponse>> getMyReservations(
            @RequestHeader("X-User-Id") String userIdHeader) {
        Long managerId = getCurrentManagerId(userIdHeader);
        return ResponseEntity.ok(managerService.getMyReservations(managerId));
    }

    /**
     * Liste paginée des réservations sur les terrains du gestionnaire.
     */
    @GetMapping("/reservations/paged")
    public ResponseEntity<PagedResponse<ReservationResponse>> getMyReservationsPaged(
            @RequestHeader("X-User-Id") String userIdHeader,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long managerId = getCurrentManagerId(userIdHeader);
        return ResponseEntity.ok(managerService.getMyReservationsPaged(managerId, page, size));
    }

    /**
     * Met à jour le statut d'une réservation (CONFIRMED ou REJECTED).
     */
    @PatchMapping("/reservations/{id}/status")
    public ResponseEntity<ReservationResponse> updateReservationStatus(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") String userIdHeader,
            @Valid @RequestBody UpdateReservationStatusRequest request) {
        Long managerId = getCurrentManagerId(userIdHeader);
        ReservationResponse response = managerService.updateReservationStatus(id, managerId, request.getStatus());
        return ResponseEntity.ok(response);
    }
}
