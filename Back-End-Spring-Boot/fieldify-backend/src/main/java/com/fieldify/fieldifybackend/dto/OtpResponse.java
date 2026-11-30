package com.fieldify.fieldifybackend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO générique pour les réponses de l'API OTP.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OtpResponse {

    private boolean success;
    private String message;
    private String code;  // Optionnel : retourné en mode dev pour faciliter les tests
}
