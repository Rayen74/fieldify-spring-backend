package com.fieldify.fieldifybackend.service;

import com.fieldify.fieldifybackend.dto.*;
import com.fieldify.fieldifybackend.model.*;
import com.fieldify.fieldifybackend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service métier pour la gestion des terrains et du catalogue sportif.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TerrainService {

    private final TerrainRepository terrainRepository;
    private final SportRepository sportRepository;
    private final UserRepository userRepository;
    private final ReservationRepository reservationRepository;

    /**
     * Retourne la liste de tous les sports.
     */
    public List<SportResponse> getAllSports() {
        return sportRepository.findAll().stream()
                .map(s -> SportResponse.builder()
                        .id(s.getId())
                        .name(s.getName())
                        .icon(s.getIcon())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * Retourne les terrains actifs filtrés selon les critères.
     */
    public List<TerrainResponse> getFilteredTerrains(String sport, String city, Double maxPrice, String search) {
        List<Terrain> terrains = terrainRepository.findByFilters(sport, city, maxPrice, search);
        return terrains.stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * Retourne une page de terrains actifs filtrés selon les critères.
     */
    public PagedResponse<TerrainResponse> getFilteredTerrainsPaged(
            String sport, String city, Double maxPrice, String search, int page, int size) {
        PageRequest pageable = PageRequest.of(
                PagedResponse.clampPage(page),
                PagedResponse.clampSize(size),
                Sort.by("id").ascending());
        Page<Terrain> terrainsPage = terrainRepository.findByFilters(sport, city, maxPrice, search, pageable);
        return PagedResponse.fromPage(terrainsPage, this::toResponse);
    }

    /**
     * Retourne le détail d'un terrain par ID.
     */
    public TerrainResponse getTerrainById(Long id) {
        Terrain terrain = terrainRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Terrain non trouvé"));

        if (!terrain.isActive()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Terrain non disponible");
        }

        return toResponse(terrain);
    }

    /**
     * Retourne les créneaux occupés pour un terrain à une date donnée.
     */
    public List<String> getBookedSlots(Long terrainId, String dateStr) {
        Terrain terrain = terrainRepository.findById(terrainId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Terrain non trouvé"));

        if (!terrain.isActive()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Terrain non disponible");
        }

        java.time.LocalDate date = java.time.LocalDate.parse(dateStr);
        List<Reservation> reservations = reservationRepository.findByTerrainIdAndDateAndStatusIn(
                terrainId, date, Arrays.asList(ReservationStatus.PENDING, ReservationStatus.CONFIRMED));

        return reservations.stream()
                .map(Reservation::getTimeSlot)
                .collect(Collectors.toList());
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
}
