package com.fieldify.fieldifybackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO pour la création d'une nouvelle réservation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateReservationRequest {
    @NotNull(message = "L'ID du terrain est requis")
    private Long terrainId;

    @NotNull(message = "La date est requise")
    private LocalDate date;

    @NotBlank(message = "Le créneau horaire est requis")
    private String timeSlot;

    private List<String> invitedEmails;
}
