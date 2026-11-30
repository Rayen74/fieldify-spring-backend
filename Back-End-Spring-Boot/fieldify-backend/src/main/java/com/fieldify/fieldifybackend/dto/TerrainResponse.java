package com.fieldify.fieldifybackend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO pour les informations d'un terrain dans les réponses API.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TerrainResponse {
    private Long id;
    private String name;
    private String description;
    private String address;
    private String city;
    private Double pricePerHour;
    private Double rating;
    private String sport;
    private List<String> equipments;
    private List<String> imageUrls;
    private ManagerInfo manager;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ManagerInfo {
        private Long id;
        private String name;
    }
}
