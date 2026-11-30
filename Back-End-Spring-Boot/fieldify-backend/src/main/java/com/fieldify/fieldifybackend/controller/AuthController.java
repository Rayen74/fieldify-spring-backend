package com.fieldify.fieldifybackend.controller;

import com.fieldify.fieldifybackend.dto.*;
import com.fieldify.fieldifybackend.service.AuthService;
import com.fieldify.fieldifybackend.service.OtpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Contrôleur REST pour l'authentification complète de Fieldify.
 * Fournit les endpoints pour l'inscription, l'envoi et la vérification OTP, et la connexion.
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final OtpService otpService;

    /**
     * Inscrit un nouvel utilisateur.
     * - Si l'e-mail n'existe pas : crée le compte avec role=PLAYER, emailVerified=false, envoie un code OTP.
     * - Si l'e-mail existe et est vérifié : renvoie 409 Conflict.
     * - Si l'e-mail existe mais n'est pas vérifié : met à jour les infos et renvoie un nouveau code OTP.
     *
     * @param request les données d'inscription (name, email, phone, password)
     * @return 201 Created avec le message de confirmation
     */
    @PostMapping("/register")
    public ResponseEntity<OtpResponse> register(@Valid @RequestBody RegisterRequest request) {
        OtpResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Envoie un code OTP à 5 chiffres à l'adresse e-mail spécifiée.
     * Utile pour renvoyer un code si l'utilisateur ne l'a pas reçu.
     *
     * @param request le DTO contenant l'adresse e-mail
     * @return une réponse avec le statut de l'envoi
     */
    @PostMapping("/send-otp")
    public ResponseEntity<OtpResponse> sendOtp(@Valid @RequestBody OtpRequest request) {
        OtpResponse response = otpService.sendOtp(request.getEmail());
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * Vérifie un code OTP et active le compte utilisateur associé.
     * Si le code est valide, passe emailVerified à true et renvoie les informations de l'utilisateur.
     *
     * @param request le DTO contenant l'e-mail et le code OTP
     * @return 200 OK avec les informations de l'utilisateur activé
     */
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody OtpVerifyRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            return ResponseEntity.badRequest().body(
                    OtpResponse.builder()
                            .success(false)
                            .message("L'adresse e-mail est requise")
                            .build()
            );
        }
        if (request.getCode() == null || request.getCode().isBlank()) {
            return ResponseEntity.badRequest().body(
                    OtpResponse.builder()
                            .success(false)
                            .message("Le code OTP est requis")
                            .build()
            );
        }

        try {
            UserResponse userResponse = authService.verifyOtpAndActivate(request.getEmail(), request.getCode());
            return ResponseEntity.ok(userResponse);
        } catch (org.springframework.web.server.ResponseStatusException e) {
            OtpResponse errorResponse = OtpResponse.builder()
                    .success(false)
                    .message(e.getReason())
                    .build();
            return ResponseEntity.status(e.getStatusCode()).body(errorResponse);
        }
    }

    /**
     * Connecte un utilisateur avec son e-mail et son mot de passe.
     * - Si l'utilisateur n'existe pas ou le mot de passe est incorrect : 401 Unauthorized.
     * - Si le compte n'est pas vérifié : 403 Forbidden avec requiresVerification=true.
     * - Si tout est valide : 200 OK avec les informations de l'utilisateur.
     *
     * @param request les données de connexion (email, password)
     * @return la réponse de connexion avec le statut et les informations de l'utilisateur
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);

        if (!response.isSuccess() && response.isRequiresVerification()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        return ResponseEntity.ok(response);
    }
}
