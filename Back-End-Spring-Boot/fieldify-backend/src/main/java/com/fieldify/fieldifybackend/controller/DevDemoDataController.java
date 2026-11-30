package com.fieldify.fieldifybackend.controller;

import com.fieldify.fieldifybackend.model.InvitationStatus;
import com.fieldify.fieldifybackend.model.ReservationStatus;
import com.fieldify.fieldifybackend.model.Role;
import com.fieldify.fieldifybackend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Contrôleur réservé au profil dev pour inspecter les statistiques du jeu de données en base.
 */
@RestController
@RequestMapping("/api/dev/demo-data")
@CrossOrigin(origins = "*")
@Profile({"dev", "default"})
@RequiredArgsConstructor
public class DevDemoDataController {

    private final UserRepository userRepository;
    private final SportRepository sportRepository;
    private final TerrainRepository terrainRepository;
    private final ReservationRepository reservationRepository;
    private final InvitationRepository invitationRepository;
    private final OtpRepository otpRepository;

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Long> reservationStatuses = new LinkedHashMap<>();
        for (ReservationStatus s : ReservationStatus.values()) {
            reservationStatuses.put(s.name(), 0L);
        }
        for (Object[] row : reservationRepository.countGroupByStatus()) {
            reservationStatuses.put(((ReservationStatus) row[0]).name(), (Long) row[1]);
        }

        Map<String, Long> invitationStatuses = new LinkedHashMap<>();
        for (InvitationStatus s : InvitationStatus.values()) {
            invitationStatuses.put(s.name(), 0L);
        }
        for (Object[] row : invitationRepository.countGroupByStatus()) {
            invitationStatuses.put(((InvitationStatus) row[0]).name(), (Long) row[1]);
        }

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("users", userRepository.count());
        stats.put("players", userRepository.countByRole(Role.PLAYER));
        stats.put("managers", userRepository.countByRole(Role.MANAGER));
        stats.put("admins", userRepository.countByRole(Role.ADMIN));
        stats.put("sports", sportRepository.count());
        stats.put("terrains", terrainRepository.count());
        stats.put("activeTerrains", terrainRepository.countByActiveTrue());
        stats.put("reservations", reservationRepository.count());
        stats.put("invitations", invitationRepository.count());
        stats.put("otpVerifications", otpRepository.count());
        stats.put("reservationStatuses", reservationStatuses);
        stats.put("invitationStatuses", invitationStatuses);
        return ResponseEntity.ok(stats);
    }
}
