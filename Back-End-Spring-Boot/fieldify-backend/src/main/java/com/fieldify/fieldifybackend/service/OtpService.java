package com.fieldify.fieldifybackend.service;

import com.fieldify.fieldifybackend.dto.OtpResponse;
import com.fieldify.fieldifybackend.model.OtpVerification;
import com.fieldify.fieldifybackend.repository.OtpRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Service métier pour la gestion des codes OTP.
 * Génère des codes sécurisés à 5 chiffres, envoie des e-mails HTML aux couleurs Fieldify
 * et vérifie les codes avec expiration et anti-réutilisation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OtpService {

    private static final int OTP_EXPIRATION_MINUTES = 10;
    private static final int MIN_CODE = 10000;
    private static final int MAX_CODE = 99999;

    private final OtpRepository otpRepository;
    private final JavaMailSender mailSender;

    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * Génère un code OTP à 5 chiffres sécurisé et l'envoie par e-mail.
     *
     * @param email l'adresse e-mail du destinataire
     * @return une réponse contenant le statut et le message
     */
    public OtpResponse sendOtp(String email) {
        // Générer un code aléatoire entre 10000 et 99999
        int codeNumber = secureRandom.nextInt(MAX_CODE - MIN_CODE + 1) + MIN_CODE;
        String otpCode = String.valueOf(codeNumber);

        // Créer et sauvegarder l'entité OTP
        OtpVerification otpVerification = OtpVerification.builder()
                .email(email)
                .code(otpCode)
                .expiryDate(LocalDateTime.now().plusMinutes(OTP_EXPIRATION_MINUTES))
                .used(false)
                .build();

        otpRepository.save(otpVerification);

        // Afficher le code dans les logs pour le développement
        log.info("========== FIELDIFY OTP CODE ==========");
        log.info("📧 Email : {}", email);
        log.info("🔑 Code OTP : {}", otpCode);
        log.info("⏰ Expiration : {}", otpVerification.getExpiryDate());
        log.info("========================================");

        // Envoyer l'e-mail HTML
        try {
            sendOtpEmail(email, otpCode);
            return OtpResponse.builder()
                    .success(true)
                    .message("Code OTP envoyé avec succès à " + email)
                    .code(otpCode)  // Retourné en mode dev pour faciliter les tests
                    .build();
        } catch (MessagingException e) {
            log.error("Erreur lors de l'envoi de l'e-mail OTP à {} : {}", email, e.getMessage());
            return OtpResponse.builder()
                    .success(false)
                    .message("Erreur lors de l'envoi de l'e-mail. Le code OTP est affiché dans les logs du serveur.")
                    .code(otpCode)  // Toujours retourner le code en cas d'erreur SMTP pour le dev
                    .build();
        }
    }

    /**
     * Vérifie un code OTP pour un e-mail donné.
     *
     * @param email l'adresse e-mail
     * @param code  le code OTP saisi par l'utilisateur
     * @return une réponse indiquant si la vérification a réussi
     */
    public OtpResponse verifyOtp(String email, String code) {
        Optional<OtpVerification> otpOptional = otpRepository
                .findTopByEmailAndUsedFalseOrderByCreatedAtDesc(email);

        if (otpOptional.isEmpty()) {
            return OtpResponse.builder()
                    .success(false)
                    .message("Aucun code OTP trouvé pour cette adresse e-mail. Veuillez d'abord demander un code.")
                    .build();
        }

        OtpVerification otp = otpOptional.get();

        // Vérifier si le code a expiré
        if (otp.getExpiryDate().isBefore(LocalDateTime.now())) {
            return OtpResponse.builder()
                    .success(false)
                    .message("Le code OTP a expiré. Veuillez demander un nouveau code.")
                    .build();
        }

        // Vérifier si le code correspond
        if (!otp.getCode().equals(code)) {
            return OtpResponse.builder()
                    .success(false)
                    .message("Le code OTP est incorrect. Veuillez réessayer.")
                    .build();
        }

        // Marquer le code comme utilisé
        otp.setUsed(true);
        otpRepository.save(otp);

        log.info("✅ Code OTP vérifié avec succès pour l'email : {}", email);

        return OtpResponse.builder()
                .success(true)
                .message("Code OTP vérifié avec succès !")
                .build();
    }

    /**
     * Envoie un e-mail HTML aux couleurs de Fieldify contenant le code OTP.
     *
     * @param to   l'adresse e-mail du destinataire
     * @param code le code OTP à afficher
     * @throws MessagingException si l'envoi échoue
     */
    private void sendOtpEmail(String to, String code) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom("noreply@fieldify.com");
        helper.setTo(to);
        helper.setSubject("🔐 Votre code de vérification Fieldify");

        String htmlContent = buildEmailHtml(code);
        helper.setText(htmlContent, true);

        mailSender.send(message);
        log.info("E-mail OTP envoyé à {}", to);
    }

    /**
     * Construit le contenu HTML de l'e-mail aux couleurs de Fieldify.
     *
     * @param code le code OTP
     * @return le contenu HTML complet
     */
    private String buildEmailHtml(String code) {
        // Séparer le code en caractères individuels pour l'affichage
        StringBuilder codeDisplay = new StringBuilder();
        for (char c : code.toCharArray()) {
            codeDisplay.append("<span class='otp-digit'>")
                    .append(c)
                    .append("</span> ");
        }

        return """
                <!DOCTYPE html>
                <html lang="fr">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Votre code Fieldify</title>
                </head>
                <body style="margin: 0; padding: 0; background-color: #f4f4f4; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;">
                    <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" style="background-color: #f4f4f4; padding: 40px 0;">
                        <tr>
                            <td align="center">
                                <table role="presentation" width="600" cellpadding="0" cellspacing="0" style="background-color: #ffffff; border-radius: 16px; overflow: hidden; box-shadow: 0 4px 20px rgba(0,0,0,0.08);">
                                    
                                    <!-- En-tête bleu nuit -->
                                    <tr>
                                        <td style="background: linear-gradient(135deg, #0B162C 0%%, #1a2d4a 100%%); padding: 40px 30px; text-align: center;">
                                            <h1 style="margin: 0; color: #ffffff; font-size: 28px; font-weight: 700; letter-spacing: 2px;">
                                                ⚽ FIELDIFY
                                            </h1>
                                            <p style="margin: 10px 0 0 0; color: #a0b0c8; font-size: 14px;">
                                                Réservation de terrains de sport
                                            </p>
                                        </td>
                                    </tr>
                                    
                                    <!-- Contenu principal -->
                                    <tr>
                                        <td style="padding: 40px 30px;">
                                            <h2 style="margin: 0 0 15px 0; color: #0B162C; font-size: 22px; font-weight: 600;">
                                                Votre code de vérification
                                            </h2>
                                            <p style="margin: 0 0 30px 0; color: #666666; font-size: 15px; line-height: 1.6;">
                                                Bonjour,<br><br>
                                                Utilisez le code ci-dessous pour vérifier votre adresse e-mail sur <strong>Fieldify</strong>.
                                                Ce code est valable pendant <strong>10 minutes</strong>.
                                            </p>
                                            
                                            <!-- Code OTP -->
                                            <div style="text-align: center; margin: 35px 0;">
                                                <div style="display: inline-block; background-color: #fff5eb; border: 2px dashed #FF6B00; border-radius: 12px; padding: 20px 35px;">
                                                    <div style="font-size: 36px; letter-spacing: 12px; font-weight: 700; color: #FF6B00; font-family: 'Courier New', monospace;">
                                                        ${codeDisplay}
                                                    </div>
                                                </div>
                                            </div>
                                            
                                            <p style="margin: 30px 0 0 0; color: #999999; font-size: 13px; line-height: 1.5; text-align: center;">
                                                Si vous n'avez pas demandé ce code, vous pouvez ignorer cet e-mail en toute sécurité.
                                            </p>
                                        </td>
                                    </tr>
                                    
                                    <!-- Pied de page -->
                                    <tr>
                                        <td style="background-color: #0B162C; padding: 25px 30px; text-align: center;">
                                            <p style="margin: 0; color: #a0b0c8; font-size: 12px;">
                                                © 2024 Fieldify — Tous droits réservés
                                            </p>
                                            <p style="margin: 8px 0 0 0; color: #708090; font-size: 11px;">
                                                Cet e-mail a été envoyé automatiquement, veuillez ne pas y répondre.
                                            </p>
                                        </td>
                                    </tr>
                                    
                                </table>
                            </td>
                        </tr>
                    </table>
                </body>
                </html>
                """.replace("${codeDisplay}", codeDisplay.toString());
    }
}
