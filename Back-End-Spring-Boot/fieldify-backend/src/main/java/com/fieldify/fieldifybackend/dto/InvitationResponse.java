package com.fieldify.fieldifybackend.dto;

import com.fieldify.fieldifybackend.model.InvitationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO pour les informations d'une invitation dans les réponses API.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvitationResponse {
    private Long id;
    private ReservationInfo reservation;
    private String invitedEmail;
    private InvitationStatus status;
    private LocalDateTime createdAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ReservationInfo {
        private Long id;
        private TerrainInfo terrain;
        private PlayerInfo player;
        private LocalDate date;
        private String timeSlot;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TerrainInfo {
        private Long id;
        private String name;
        private String city;
        private String sport;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PlayerInfo {
        private Long id;
        private String name;
        private String email;
    }
}
