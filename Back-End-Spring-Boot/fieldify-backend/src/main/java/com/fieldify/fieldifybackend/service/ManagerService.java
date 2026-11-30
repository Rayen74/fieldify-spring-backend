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

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service métier pour l'espace gestionnaire.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ManagerService {

    private final TerrainRepository terrainRepository;
    private final SportRepository sportRepository;
    private final UserRepository userRepository;
    private final ReservationRepository reservationRepository;

    /**
     * Crée un nouveau terrain et l'associe au gestionnaire connecté.
     */
    @Transactional
    public TerrainResponse createTerrain(Long managerId, CreateTerrainRequest request) {
        // Trouver le gestionnaire
        User manager = userRepository.findById(managerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur non trouvé"));

        if (manager.getRole() != Role.MANAGER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès réservé aux gestionnaires");
        }

        // Trouver ou créer le sport
        Sport sport = sportRepository.findByName(request.getSportName())
                .orElseGet(() -> {
                    Sport newSport = Sport.builder()
                            .name(request.getSportName())
                            .icon("🏟️")
                            .build();
                    return sportRepository.save(newSport);
                });

        // Créer le terrain
        Terrain terrain = Terrain.builder()
                .name(request.getName())
                .description(request.getDescription())
                .address(request.getAddress())
                .city(request.getCity())
                .pricePerHour(request.getPricePerHour())
                .sport(sport)
                .manager(manager)
                .equipments(request.getEquipments() != null ? request.getEquipments() : new ArrayList<>())
                .imageUrls(request.getImageUrls() != null ? request.getImageUrls() : new ArrayList<>())
                .active(true)
                .rating(4.8)
                .build();

        terrain = terrainRepository.save(terrain);
        log.info("Terrain créé par le gestionnaire {} : {}", manager.getName(), terrain.getName());

        return toResponse(terrain);
    }

    /**
     * Retourne la liste des terrains du gestionnaire connecté.
     */
    public List<TerrainResponse> getMyTerrains(Long managerId) {
        List<Terrain> terrains = terrainRepository.findByActiveTrueAndManagerId(managerId);
        return terrains.stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * Met à jour un terrain existant.
     */
    @Transactional
    public TerrainResponse updateTerrain(Long terrainId, Long managerId, CreateTerrainRequest request) {
        Terrain terrain = terrainRepository.findById(terrainId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Terrain non trouvé"));

        // Vérifier que le terrain appartient au gestionnaire
        if (!terrain.getManager().getId().equals(managerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Vous ne pouvez modifier que vos propres terrains");
        }

        // Mettre à jour le sport si nécessaire
        if (request.getSportName() != null && !request.getSportName().equals(terrain.getSport().getName())) {
            Sport sport = sportRepository.findByName(request.getSportName())
                    .orElseGet(() -> {
                        Sport newSport = Sport.builder()
                                .name(request.getSportName())
                                .icon("🏟️")
                                .build();
                        return sportRepository.save(newSport);
                    });
            terrain.setSport(sport);
        }

        if (request.getName() != null) terrain.setName(request.getName());
        if (request.getDescription() != null) terrain.setDescription(request.getDescription());
        if (request.getAddress() != null) terrain.setAddress(request.getAddress());
        if (request.getCity() != null) terrain.setCity(request.getCity());
        if (request.getPricePerHour() != null) terrain.setPricePerHour(request.getPricePerHour());
        if (request.getEquipments() != null) terrain.setEquipments(request.getEquipments());
        if (request.getImageUrls() != null) terrain.setImageUrls(request.getImageUrls());

        terrain = terrainRepository.save(terrain);
        log.info("Terrain mis à jour : id={}", terrainId);

        return toResponse(terrain);
    }

    /**
     * Désactive un terrain (soft delete).
     */
    @Transactional
    public void deleteTerrain(Long terrainId, Long managerId) {
        Terrain terrain = terrainRepository.findById(terrainId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Terrain non trouvé"));

        // Vérifier que le terrain appartient au gestionnaire
        if (!terrain.getManager().getId().equals(managerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Vous ne pouvez supprimer que vos propres terrains");
        }

        terrain.setActive(false);
        terrainRepository.save(terrain);
        log.info("Terrain désactivé : id={}", terrainId);
    }

    /**
     * Retourne toutes les demandes de réservation sur les terrains du gestionnaire.
     */
    public List<ReservationResponse> getMyReservations(Long managerId) {
        List<Reservation> allReservations = reservationRepository.findByTerrainManagerIdOrderByDateDesc(managerId);
        return allReservations.stream().map(this::toReservationResponse).collect(Collectors.toList());
    }

    /**
     * Retourne une page des réservations sur les terrains du gestionnaire.
     */
    public PagedResponse<ReservationResponse> getMyReservationsPaged(Long managerId, int page, int size) {
        PageRequest pageable = PageRequest.of(
                PagedResponse.clampPage(page),
                PagedResponse.clampSize(size));
        Page<Reservation> resPage = reservationRepository.findByTerrainManagerIdOrderByDateDesc(managerId, pageable);
        return PagedResponse.fromPage(resPage, this::toReservationResponse);
    }

    /**
     * Met à jour le statut d'une réservation (CONFIRMED ou REJECTED).
     */
    @Transactional
    public ReservationResponse updateReservationStatus(Long reservationId, Long managerId, String statusStr) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Réservation non trouvée"));

        // Vérifier que le terrain appartient au gestionnaire
        if (!reservation.getTerrain().getManager().getId().equals(managerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Vous ne pouvez gérer que les réservations de vos terrains");
        }

        // Vérifier que la réservation est encore PENDING
        if (reservation.getStatus() != ReservationStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cette réservation ne peut plus être modifiée (statut actuel : " + reservation.getStatus() + ")"
            );
        }

        // Parser le statut
        ReservationStatus status;
        try {
            status = ReservationStatus.valueOf(statusStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Statut invalide. Utilisez CONFIRMED ou REJECTED");
        }

        // Ne permettre que CONFIRMED ou REJECTED
        if (status != ReservationStatus.CONFIRMED && status != ReservationStatus.REJECTED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seuls les statuts CONFIRMED et REJECTED sont autorisés");
        }

        reservation.setStatus(status);
        reservation = reservationRepository.save(reservation);
        log.info("Réservation {} : statut mis à jour à {} par le gestionnaire {}", reservationId, status, managerId);

        return toReservationResponse(reservation);
    }

    /**
     * Convertit une entité Terrain en DTO TerrainResponse.
     */
    private TerrainResponse toResponse(Terrain terrain) {
        return TerrainResponse.builder()
                .id(terrain.getId())
                .name(terrain.getName())
                .description(terrain.getDescription())
                .address(terrain.getAddress())
                .city(terrain.getCity())
                .pricePerHour(terrain.getPricePerHour())
                .rating(terrain.getRating())
                .sport(terrain.getSport().getName())
                .equipments(terrain.getEquipments())
                .imageUrls(terrain.getImageUrls())
                .manager(TerrainResponse.ManagerInfo.builder()
                        .id(terrain.getManager().getId())
                        .name(terrain.getManager().getName())
                        .build())
                .build();
    }

    /**
     * Convertit une entité Reservation en DTO ReservationResponse.
     */
    private ReservationResponse toReservationResponse(Reservation reservation) {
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
                .invitations(List.of())
                .build();
    }
}
