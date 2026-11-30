package com.fieldify.fieldifybackend.controller;

import com.fieldify.fieldifybackend.dto.*;
import com.fieldify.fieldifybackend.model.User;
import com.fieldify.fieldifybackend.repository.UserRepository;
import com.fieldify.fieldifybackend.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Contrôleur REST pour la gestion des réservations et invitations.
 */
@RestController
@RequestMapping("/api/reservations")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;
    private final UserRepository userRepository;

    /**
     * Extrait l'ID de l'utilisateur depuis l'en-tête X-User-Id.
     */
    private Long getCurrentUserId(@RequestHeader(value = "X-User-Id", required = false) String userIdHeader) {
        if (userIdHeader == null || userIdHeader.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur non authentifié. Fournissez l'en-tête X-User-Id.");
        }
        try {
            return Long.parseLong(userIdHeader);
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "X-User-Id invalide");
        }
    }

    /**
     * Extrait l'e-mail de l'utilisateur depuis l'en-tête X-User-Email.
     */
    private String getCurrentUserEmail(@RequestHeader(value = "X-User-Email", required = false) String emailHeader) {
        if (emailHeader == null || emailHeader.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur non authentifié. Fournissez l'en-tête X-User-Email.");
        }
        return emailHeader.toLowerCase();
    }

    /**
     * Crée une nouvelle réservation.
     */
    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @RequestHeader("X-User-Id") String userIdHeader,
            @Valid @RequestBody CreateReservationRequest request) {
        Long playerId = getCurrentUserId(userIdHeader);
        ReservationResponse response = reservationService.createReservation(playerId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retourne les réservations du joueur connecté.
     * Inclut les réservations organisées et celles où l'utilisateur a accepté une invitation.
     */
    @GetMapping("/me")
    public ResponseEntity<List<ReservationResponse>> getMyReservations(
            @RequestHeader("X-User-Id") String userIdHeader,
            @RequestHeader(value = "X-User-Email", required = false) String userEmailHeader) {
        Long playerId = getCurrentUserId(userIdHeader);
        String userEmail = (userEmailHeader != null) ? userEmailHeader.toLowerCase() : null;
        return ResponseEntity.ok(reservationService.getPlayerReservations(playerId, userEmail));
    }

    /**
     * Retourne une page des réservations organisées par le joueur connecté.
     */
    @GetMapping("/me/paged")
    public ResponseEntity<PagedResponse<ReservationResponse>> getMyReservationsPaged(
            @RequestHeader("X-User-Id") String userIdHeader,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long playerId = getCurrentUserId(userIdHeader);
        return ResponseEntity.ok(reservationService.getPlayerReservationsPaged(playerId, page, size));
    }

    /**
     * Annule une réservation.
     */
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ReservationResponse> cancelReservation(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") String userIdHeader) {
        Long playerId = getCurrentUserId(userIdHeader);
        return ResponseEntity.ok(reservationService.cancelReservation(id, playerId));
    }

    /**
     * Ajoute un nouvel invité à une réservation.
     */
    @PostMapping("/{id}/invite")
    public ResponseEntity<InvitationResponse> addInvitation(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") String userIdHeader,
            @Valid @RequestBody AddInvitationRequest request) {
        Long playerId = getCurrentUserId(userIdHeader);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.addInvitation(id, playerId, request));
    }
}
