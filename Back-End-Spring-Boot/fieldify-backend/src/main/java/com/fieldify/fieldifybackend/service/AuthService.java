package com.fieldify.fieldifybackend.service;

import com.fieldify.fieldifybackend.config.PasswordEncoder;
import com.fieldify.fieldifybackend.dto.*;
import com.fieldify.fieldifybackend.model.Role;
import com.fieldify.fieldifybackend.model.User;
import com.fieldify.fieldifybackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

/**
 * Service métier pour la gestion de l'authentification des utilisateurs.
 * Gère l'inscription, la vérification OTP (activation du compte) et la connexion.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final OtpService otpService;

    /**
     * Inscrit un nouvel utilisateur ou met à jour un compte existant non vérifié.
     *
     * @param request les données d'inscription
     * @return une réponse avec le statut de l'inscription
     */
    public OtpResponse register(RegisterRequest request) {
        String email = request.getEmail().toLowerCase();
        String name = request.getName();
        String phone = request.getPhone();
        String password = request.getPassword();

        // Vérifier si l'e-mail existe déjà
        Optional<User> existingUser = userRepository.findByEmail(email);

        if (existingUser.isPresent()) {
            User user = existingUser.get();

            if (user.isEmailVerified()) {
                // E-mail déjà utilisé par un compte vérifié → conflit
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Cet e-mail est déjà utilisé."
                );
            } else {
                // E-mail existe mais non vérifié → mettre à jour et renvoyer un nouveau code OTP
                log.info("Mise à jour du compte non vérifié pour l'email : {}", email);
                user.setName(name);
                user.setPhone(phone);
                user.setPasswordHash(PasswordEncoder.encode(password));
                userRepository.save(user);

                // Envoyer un nouveau code OTP
                OtpResponse otpResponse = otpService.sendOtp(email);
                otpResponse.setMessage("Compte mis à jour. Nouveau code de vérification envoyé par e-mail.");
                return otpResponse;
            }
        } else {
            // Créer un nouvel utilisateur
            log.info("Création d'un nouveau compte pour l'email : {}", email);
            User newUser = User.builder()
                    .name(name)
                    .email(email)
                    .passwordHash(PasswordEncoder.encode(password))
                    .phone(phone)
                    .role(Role.PLAYER)
                    .emailVerified(false)
                    .build();

            userRepository.save(newUser);

            // Envoyer le code OTP
            OtpResponse otpResponse = otpService.sendOtp(email);
            otpResponse.setMessage("Compte créé. Code de vérification envoyé par e-mail.");
            return otpResponse;
        }
    }

    /**
     * Vérifie le code OTP et active le compte utilisateur.
     *
     * @param email l'adresse e-mail
     * @param code  le code OTP à 5 chiffres
     * @return les informations de l'utilisateur activé
     */
    public UserResponse verifyOtpAndActivate(String email, String code) {
        String normalizedEmail = email.toLowerCase();

        // Vérifier le code OTP via OtpService
        OtpResponse otpResponse = otpService.verifyOtp(normalizedEmail, code);
        if (!otpResponse.isSuccess()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    otpResponse.getMessage()
            );
        }

        // Récupérer l'utilisateur et activer le compte
        Optional<User> userOptional = userRepository.findByEmail(normalizedEmail);
        if (userOptional.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Aucun compte trouvé pour cette adresse e-mail."
            );
        }

        User user = userOptional.get();
        user.setEmailVerified(true);
        userRepository.save(user);

        log.info("Compte activé avec succès pour l'email : {}", normalizedEmail);

        return toUserResponse(user);
    }

    /**
     * Connecte un utilisateur et vérifie que son compte est activé.
     *
     * @param request les données de connexion
     * @return une réponse de connexion avec les informations de l'utilisateur
     */
    public LoginResponse login(LoginRequest request) {
        String email = request.getEmail().toLowerCase();
        String password = request.getPassword();

        // Trouver l'utilisateur par e-mail
        Optional<User> userOptional = userRepository.findByEmail(email);

        if (userOptional.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "E-mail ou mot de passe incorrect"
            );
        }

        User user = userOptional.get();

        // Vérifier le mot de passe
        if (!PasswordEncoder.matches(password, user.getPasswordHash())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "E-mail ou mot de passe incorrect"
            );
        }

        // Vérifier que l'e-mail est vérifié
        if (!user.isEmailVerified()) {
            return LoginResponse.builder()
                    .success(false)
                    .requiresVerification(true)
                    .message("Veuillez vérifier votre adresse e-mail avant de vous connecter.")
                    .build();
        }

        // Connexion réussie
        log.info("Connexion réussie pour l'email : {}", email);
        UserResponse userResponse = toUserResponse(user);

        return LoginResponse.builder()
                .success(true)
                .requiresVerification(false)
                .message("Connexion réussie")
                .user(userResponse)
                .build();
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
