package com.fieldify.fieldifybackend.service;

import com.fieldify.fieldifybackend.dto.*;
import com.fieldify.fieldifybackend.model.*;
import com.fieldify.fieldifybackend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service métier pour la gestion des invitations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class InvitationService {

    private final InvitationRepository invitationRepository;
    private final UserRepository userRepository;

    /**
     * Retourne toutes les invitations reçues par l'e-mail de l'utilisateur connecté.
     * La comparaison des e-mails ignore la casse et les espaces superflus.
     */
    public List<InvitationResponse> getMyInvitations(String email) {
        String normalizedEmail = email.trim().toLowerCase();
        List<Invitation> allInvitations = invitationRepository.findByInvitedEmail(normalizedEmail);

        // Filtrer en ignorant la casse et les espaces pour une correspondance robuste
        List<Invitation> invitations = allInvitations.stream()
                .filter(inv -> inv.getInvitedEmail().trim().equalsIgnoreCase(normalizedEmail))
                .collect(Collectors.toList());

        return invitations.stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * Retourne une page des invitations reçues par l'utilisateur connecté.
     */
    public PagedResponse<InvitationResponse> getMyInvitationsPaged(String email, int page, int size) {
        String normalizedEmail = email.trim().toLowerCase();
        PageRequest pageable = PageRequest.of(
                PagedResponse.clampPage(page),
                PagedResponse.clampSize(size));
        Page<Invitation> invPage = invitationRepository.findByInvitedEmailIgnoreCaseOrderByCreatedAtDesc(normalizedEmail, pageable);
        return PagedResponse.fromPage(invPage, this::toResponse);
    }

    /**
     * Répond à une invitation (ACCEPTED ou DECLINED).
     */
    @Transactional
    public InvitationResponse respondToInvitation(Long invitationId, String userEmail, String statusStr) {
        Invitation invitation = invitationRepository.findById(invitationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invitation non trouvée"));

        // Vérifier que l'invitation est bien destinée à l'utilisateur connecté (ignore la casse et les espaces)
        String normalizedInvited = invitation.getInvitedEmail().trim().toLowerCase();
        String normalizedUser = userEmail.trim().toLowerCase();
        if (!normalizedInvited.equalsIgnoreCase(normalizedUser)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cette invitation ne vous est pas destinée");
        }

        // Parser le statut
        InvitationStatus status;
        try {
            status = InvitationStatus.valueOf(statusStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Statut invalide. Utilisez ACCEPTED ou DECLINED");
        }

        invitation.setStatus(status);
        invitation = invitationRepository.save(invitation);
        log.info("Invitation {} : statut mis à jour à {} par {}", invitationId, status, userEmail);

        return toResponse(invitation);
    }

    /**
     * Convertit une entité Invitation en DTO InvitationResponse.
     */
    private InvitationResponse toResponse(Invitation invitation) {
        Reservation reservation = invitation.getReservation();

        return InvitationResponse.builder()
                .id(invitation.getId())
                .reservation(InvitationResponse.ReservationInfo.builder()
                        .id(reservation.getId())
                        .terrain(InvitationResponse.TerrainInfo.builder()
                                .id(reservation.getTerrain().getId())
                                .name(reservation.getTerrain().getName())
                                .city(reservation.getTerrain().getCity())
                                .sport(reservation.getTerrain().getSport().getName())
                                .build())
                        .player(InvitationResponse.PlayerInfo.builder()
                                .id(reservation.getPlayer().getId())
                                .name(reservation.getPlayer().getName())
                                .email(reservation.getPlayer().getEmail())
                                .build())
                        .date(reservation.getDate())
                        .timeSlot(reservation.getTimeSlot())
                        .build())
                .invitedEmail(invitation.getInvitedEmail())
                .status(invitation.getStatus())
                .createdAt(invitation.getCreatedAt())
                .build();
    }
}
