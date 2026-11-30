package com.fieldify.fieldifybackend.dto;

import com.fieldify.fieldifybackend.model.ReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO pour les informations d'une réservation dans les réponses API.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationResponse {
    private Long id;
    private TerrainInfo terrain;
    private PlayerInfo player;
    private LocalDate date;
    private String timeSlot;
    private Double totalPrice;
    private ReservationStatus status;
    private LocalDateTime createdAt;
    private List<InvitationInfo> invitations;
    private boolean isOrganizer;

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
        private String phone;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class InvitationInfo {
        private Long id;
        private String invitedEmail;
        private String status;
    }
}
