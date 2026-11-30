package com.fieldify.fieldifybackend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour ajouter un invité à une réservation existante.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddInvitationRequest {
    @NotBlank(message = "L'e-mail de l'invité est requis")
    @Email(message = "L'e-mail n'est pas valide")
    private String invitedEmail;
}
