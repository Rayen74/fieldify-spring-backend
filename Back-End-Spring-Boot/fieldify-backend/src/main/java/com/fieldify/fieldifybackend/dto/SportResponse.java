package com.fieldify.fieldifybackend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO simple pour les informations d'un sport.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SportResponse {
    private Long id;
    private String name;
    private String icon;
}
