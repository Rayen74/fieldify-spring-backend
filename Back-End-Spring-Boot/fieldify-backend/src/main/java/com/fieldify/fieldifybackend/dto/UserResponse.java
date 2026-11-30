package com.fieldify.fieldifybackend.dto;

import com.fieldify.fieldifybackend.model.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour les informations d'un utilisateur dans les réponses API.
 * Ne contient jamais le passwordHash.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private Role role;
    private boolean emailVerified;
}
