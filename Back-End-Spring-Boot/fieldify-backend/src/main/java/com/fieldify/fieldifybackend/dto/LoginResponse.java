package com.fieldify.fieldifybackend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour la réponse de connexion.
 * Contient le statut, un message et les informations de l'utilisateur (si connexion réussie).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {

    private boolean success;
    private boolean requiresVerification;
    private String message;
    private UserResponse user;
}
