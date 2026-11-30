package com.fieldify.fieldifybackend.controller;

import com.fieldify.fieldifybackend.dto.*;
import com.fieldify.fieldifybackend.service.InvitationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Contrôleur REST pour la gestion des invitations reçues.
 */
@RestController
@RequestMapping("/api/invitations")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class InvitationController {

    private final InvitationService invitationService;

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
     * Retourne toutes les invitations reçues par l'utilisateur connecté.
     */
    @GetMapping("/me")
    public ResponseEntity<List<InvitationResponse>> getMyInvitations(
            @RequestHeader("X-User-Email") String emailHeader) {
        String email = getCurrentUserEmail(emailHeader);
        return ResponseEntity.ok(invitationService.getMyInvitations(email));
    }

    /**
     * Retourne une page des invitations reçues par l'utilisateur connecté.
     */
    @GetMapping("/me/paged")
    public ResponseEntity<PagedResponse<InvitationResponse>> getMyInvitationsPaged(
            @RequestHeader("X-User-Email") String emailHeader,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        String email = getCurrentUserEmail(emailHeader);
        return ResponseEntity.ok(invitationService.getMyInvitationsPaged(email, page, size));
    }

    /**
     * Répond à une invitation (ACCEPTED ou DECLINED).
     */
    @PatchMapping("/{id}/respond")
    public ResponseEntity<InvitationResponse> respondToInvitation(
            @PathVariable Long id,
            @RequestHeader("X-User-Email") String emailHeader,
            @Valid @RequestBody RespondInvitationRequest request) {
        String email = getCurrentUserEmail(emailHeader);
        InvitationResponse response = invitationService.respondToInvitation(id, email, request.getStatus());
        return ResponseEntity.ok(response);
    }
}
