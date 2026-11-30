package com.fieldify.fieldifybackend.controller;

import com.fieldify.fieldifybackend.dto.PagedResponse;
import com.fieldify.fieldifybackend.dto.UserResponse;
import com.fieldify.fieldifybackend.model.Role;
import com.fieldify.fieldifybackend.model.User;
import com.fieldify.fieldifybackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur REST pour les opérations publiques sur les utilisateurs.
 * Fournit l'endpoint pour lister les joueurs inscrits (utilisé par le sélecteur d'amis côté mobile).
 */
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;

    /**
     * Retourne la liste des utilisateurs ayant le rôle PLAYER.
     * Endpoint public utilisé pour alimenter le sélecteur d'amis côté mobile.
     *
     * @return la liste des joueurs (id, name, email, sans passwordHash)
     */
    @GetMapping("/players")
    public ResponseEntity<List<UserResponse>> getPlayers() {
        List<User> players = userRepository.findByRole(Role.PLAYER);
        List<UserResponse> response = players.stream()
                .map(this::toUserResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

    /**
     * Retourne une page d'utilisateurs ayant le rôle PLAYER.
     */
    @GetMapping("/players/paged")
    public ResponseEntity<PagedResponse<UserResponse>> getPlayersPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageable = PageRequest.of(
                PagedResponse.clampPage(page),
                PagedResponse.clampSize(size),
                Sort.by("id").ascending());
        Page<User> playersPage = userRepository.findByRole(Role.PLAYER, pageable);
        return ResponseEntity.ok(PagedResponse.fromPage(playersPage, this::toUserResponse));
    }

    /**
     * Convertit une entité User en DTO UserResponse (sans le passwordHash).
     */
    private UserResponse toUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .emailVerified(user.isEmailVerified())
                .build();
    }
}
