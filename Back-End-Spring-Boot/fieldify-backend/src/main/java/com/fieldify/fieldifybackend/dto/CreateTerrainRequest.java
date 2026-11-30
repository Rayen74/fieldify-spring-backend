package com.fieldify.fieldifybackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO pour la création d'un nouveau terrain.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateTerrainRequest {
    @NotBlank(message = "Le nom du terrain est requis")
    private String name;

    private String description;

    @NotBlank(message = "L'adresse est requise")
    private String address;

    @NotBlank(message = "La ville est requise")
    private String city;

    @NotNull(message = "Le prix par heure est requis")
    private Double pricePerHour;

    @NotBlank(message = "Le sport est requis")
    private String sportName;

    private List<String> equipments;
    private List<String> imageUrls;
}
