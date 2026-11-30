package com.fieldify.fieldifybackend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour la requête d'envoi d'un code OTP.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OtpRequest {

    @NotBlank(message = "L'adresse e-mail est requise")
    @Email(message = "L'adresse e-mail n'est pas valide")
    private String email;
}
