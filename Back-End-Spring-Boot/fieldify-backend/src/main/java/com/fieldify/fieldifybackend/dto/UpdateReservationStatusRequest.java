package com.fieldify.fieldifybackend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour mettre à jour le statut d'une réservation (côté gestionnaire).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateReservationStatusRequest {
    @NotBlank(message = "Le statut est requis (CONFIRMED ou REJECTED)")
    private String status;
}
