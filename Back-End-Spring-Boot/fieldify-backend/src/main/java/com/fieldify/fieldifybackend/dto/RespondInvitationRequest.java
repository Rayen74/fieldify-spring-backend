package com.fieldify.fieldifybackend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour répondre à une invitation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RespondInvitationRequest {
    @NotBlank(message = "Le statut est requis (ACCEPTED ou DECLINED)")
    private String status;
}
