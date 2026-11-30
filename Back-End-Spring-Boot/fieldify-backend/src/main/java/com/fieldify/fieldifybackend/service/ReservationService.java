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

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service métier pour la gestion des réservations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final TerrainRepository terrainRepository;
    private final UserRepository userRepository;
    private final InvitationRepository invitationRepository;

    /**
     * Crée une nouvelle réservation avec détection de conflits.
     */
    @Transactional
    public ReservationResponse createReservation(Long playerId, CreateReservationRequest request) {
        // Vérifier que le terrain existe et est actif
        Terrain terrain = terrainRepository.findById(request.getTerrainId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Terrain non trouvé ou non disponible"));

        if (!terrain.isActive()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Terrain non disponible");
        }

        // Vérifier le conflit de créneau
        boolean exists = reservationRepository.existsByTerrainIdAndDateAndTimeSlotAndStatusIn(
                request.getTerrainId(),
                request.getDate(),
                request.getTimeSlot(),
                Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED)
        );

        if (exists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ce créneau est déjà réservé. Veuillez choisir un autre horaire."
            );
        }

        // Trouver le joueur
        User player = userRepository.findById(playerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur non trouvé"));

        // Créer la réservation avec le prix relu depuis le terrain
        Reservation reservation = Reservation.builder()
                .terrain(terrain)
                .player(player)
                .date(request.getDate())
                .timeSlot(request.getTimeSlot())
                .totalPrice(terrain.getPricePerHour())
                .status(ReservationStatus.PENDING)
                .build();

        reservation = reservationRepository.save(reservation);
        log.info("Réservation créée : id={} terrain={} date={} slot={}",
                reservation.getId(), terrain.getName(), request.getDate(), request.getTimeSlot());

        // Créer les invitations
        if (request.getInvitedEmails() != null && !request.getInvitedEmails().isEmpty()) {
            for (String input : request.getInvitedEmails()) {
                String resolvedEmail = resolveEmail(input);
                Invitation invitation = Invitation.builder()
                        .reservation(reservation)
                        .invitedEmail(resolvedEmail)
                        .status(InvitationStatus.PENDING)
                        .build();
                invitationRepository.save(invitation);
            }
            log.info("{} invitations créées pour la réservation {}", request.getInvitedEmails().size(), reservation.getId());
        }

        return toResponse(reservation);
    }

    /**
     * Retourne toutes les réservations du joueur connecté :
     * - Les réservations qu'il a organisées (player.id == playerId)
     * - Les réservations pour lesquelles il a accepté une invitation (invitation.status == ACCEPTED)
     * Chaque réponse inclut un champ isOrganizer pour distinguer les deux cas.
     */
    public List<ReservationResponse> getPlayerReservations(Long playerId, String userEmail) {
        List<ReservationResponse> responses = new java.util.ArrayList<>();
        java.util.Set<Long> addedIds = new java.util.HashSet<>();

        // 1. Réservations organisées par l'utilisateur
        List<Reservation> organized = reservationRepository.findByPlayerIdOrderByDateDesc(playerId);
        for (Reservation reservation : organized) {
            responses.add(toResponse(reservation, playerId));
            addedIds.add(reservation.getId());
        }

        // 2. Réservations où l'utilisateur a accepté une invitation
        if (userEmail != null) {
            String normalizedEmail = userEmail.trim().toLowerCase();
            List<Invitation> acceptedInvitations = invitationRepository.findByInvitedEmailAndStatus(
                    normalizedEmail, InvitationStatus.ACCEPTED);
            for (Invitation invitation : acceptedInvitations) {
                Long reservationId = invitation.getReservation().getId();
                if (!addedIds.contains(reservationId)) {
                    Reservation reservation = invitation.getReservation();
                    responses.add(toResponse(reservation, playerId));
                    addedIds.add(reservationId);
                }
            }
        }

        // Trier par date décroissante
        responses.sort((a, b) -> b.getDate().compareTo(a.getDate()));
        return responses;
    }

    /**
     * Retourne une page des réservations organisées par le joueur connecté.
     */
    public PagedResponse<ReservationResponse> getPlayerReservationsPaged(Long playerId, int page, int size) {
        PageRequest pageable = PageRequest.of(
                PagedResponse.clampPage(page),
                PagedResponse.clampSize(size));
        Page<Reservation> resPage = reservationRepository.findByPlayerIdOrderByDateDesc(playerId, pageable);
        return PagedResponse.fromPage(resPage, r -> toResponse(r, playerId));
    }

    /**
     * Annule une réservation du joueur connecté.
     */
    @Transactional
    public ReservationResponse cancelReservation(Long reservationId, Long playerId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Réservation non trouvée"));

        if (!reservation.getPlayer().getId().equals(playerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Vous ne pouvez annuler que vos propres réservations");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation = reservationRepository.save(reservation);
        log.info("Réservation annulée : id={}", reservationId);

        return toResponse(reservation);
    }

    /**
     * Ajoute un nouvel invité à une réservation existante.
     */
    @Transactional
    public InvitationResponse addInvitation(Long reservationId, Long playerId, AddInvitationRequest request) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Réservation non trouvée"));

        if (!reservation.getPlayer().getId().equals(playerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Vous ne pouvez inviter que sur vos propres réservations");
        }

        String email = resolveEmail(request.getInvitedEmail());

        // Vérifier si l'invitation existe déjà
        Optional<Invitation> existing = invitationRepository.findByReservationIdAndInvitedEmail(reservationId, email);
        if (existing.isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cet e-mail a déjà été invité");
        }

        Invitation invitation = Invitation.builder()
                .reservation(reservation)
                .invitedEmail(email)
                .status(InvitationStatus.PENDING)
                .build();

        invitation = invitationRepository.save(invitation);
        log.info("Invitation ajoutée : email={} reservation={}", email, reservationId);

        return toInvitationResponse(invitation);
    }

    /**
     * Résout une chaîne d'entrée en e-mail valide.
     * Si la chaîne contient @, elle est traitée comme un e-mail (converti en minuscules).
     * Sinon, elle est traitée comme un nom et l'utilisateur est recherché par nom (insensible à la casse).
     *
     * @param input la chaîne saisie (e-mail ou nom)
     * @return l'e-mail résolu
     * @throws ResponseStatusException 400 si le format est invalide ou l'utilisateur non trouvé
     */
    private String resolveEmail(String input) {
        if (input == null || input.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'e-mail ou le nom de l'invité est requis");
        }

        String trimmed = input.trim();

        // Si la chaîne contient @, la traiter comme un e-mail
        if (trimmed.contains("@")) {
            return trimmed.toLowerCase();
        }

        // Sinon, rechercher par nom
        Optional<User> user = userRepository.findByNameIgnoreCase(trimmed);
        if (user.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Aucun utilisateur trouvé avec le nom \"" + trimmed + "\". Veuillez vérifier le nom ou saisir un e-mail valide."
            );
        }

        log.info("Nom \"{}\" résolu en e-mail : {}", trimmed, user.get().getEmail());
        return user.get().getEmail();
    }

    /**
     * Convertit une entité Reservation en DTO ReservationResponse.
     * @param currentUserId l'ID de l'utilisateur courant pour déterminer isOrganizer
     */
    private ReservationResponse toResponse(Reservation reservation, Long currentUserId) {
        List<ReservationResponse.InvitationInfo> invitations = invitationRepository.findByReservationId(reservation.getId())
                .stream()
                .map(inv -> ReservationResponse.InvitationInfo.builder()
                        .id(inv.getId())
                        .invitedEmail(inv.getInvitedEmail())
                        .status(inv.getStatus().name())
                        .build())
                .collect(Collectors.toList());

        boolean isOrganizer = reservation.getPlayer().getId().equals(currentUserId);

        return ReservationResponse.builder()
                .id(reservation.getId())
                .terrain(ReservationResponse.TerrainInfo.builder()
                        .id(reservation.getTerrain().getId())
                        .name(reservation.getTerrain().getName())
                        .city(reservation.getTerrain().getCity())
                        .sport(reservation.getTerrain().getSport().getName())
                        .build())
                .player(ReservationResponse.PlayerInfo.builder()
                        .id(reservation.getPlayer().getId())
                        .name(reservation.getPlayer().getName())
                        .email(reservation.getPlayer().getEmail())
                        .phone(reservation.getPlayer().getPhone())
                        .build())
                .date(reservation.getDate())
                .timeSlot(reservation.getTimeSlot())
                .totalPrice(reservation.getTotalPrice())
                .status(reservation.getStatus())
                .createdAt(reservation.getCreatedAt())
                .invitations(invitations)
                .isOrganizer(isOrganizer)
                .build();
    }

    /**
     * Convertit une entité Reservation en DTO ReservationResponse (sans isOrganizer).
     * Utilisé pour les endpoints autres que /me.
     */
    private ReservationResponse toResponse(Reservation reservation) {
        return toResponse(reservation, reservation.getPlayer().getId());
    }

    /**
     * Convertit une entité Invitation en DTO InvitationResponse.
     */
    private InvitationResponse toInvitationResponse(Invitation invitation) {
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
