package com.fieldify.fieldifybackend.controller;

import com.fieldify.fieldifybackend.dto.*;
import com.fieldify.fieldifybackend.service.TerrainService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur REST pour le catalogue des sports et terrains.
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class TerrainController {

    private final TerrainService terrainService;

    /**
     * Retourne la liste de toutes les catégories sportives.
     */
    @GetMapping("/sports")
    public ResponseEntity<List<SportResponse>> getAllSports() {
        return ResponseEntity.ok(terrainService.getAllSports());
    }

    /**
     * Retourne les terrains actifs filtrés selon les critères.
     */
    @GetMapping("/terrains")
    public ResponseEntity<List<TerrainResponse>> getTerrains(
            @RequestParam(required = false) String sport,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(terrainService.getFilteredTerrains(sport, city, maxPrice, search));
    }

    /**
     * Retourne une page de terrains actifs filtrés selon les critères.
     */
    @GetMapping("/terrains/paged")
    public ResponseEntity<PagedResponse<TerrainResponse>> getTerrainsPaged(
            @RequestParam(required = false) String sport,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(terrainService.getFilteredTerrainsPaged(sport, city, maxPrice, search, page, size));
    }

    /**
     * Retourne le détail complet d'un terrain.
     */
    @GetMapping("/terrains/{id}")
    public ResponseEntity<TerrainResponse> getTerrain(@PathVariable Long id) {
        return ResponseEntity.ok(terrainService.getTerrainById(id));
    }

    /**
     * Retourne les créneaux déjà occupés pour un terrain à une date donnée.
     */
    @GetMapping("/terrains/{id}/booked-slots")
    public ResponseEntity<List<String>> getBookedSlots(
            @PathVariable Long id,
            @RequestParam String date) {
        return ResponseEntity.ok(terrainService.getBookedSlots(id, date));
    }
}
