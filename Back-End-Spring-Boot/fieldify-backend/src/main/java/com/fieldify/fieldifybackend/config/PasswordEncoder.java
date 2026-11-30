package com.fieldify.fieldifybackend.config;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;
import java.util.Base64;

/**
 * Utilitaire de hachage de mots de passe utilisant PBKDF2WithHmacSHA256.
 * Ne nécessite pas de dépendance Spring Security.
 * Le format stocké est : $pbkdf2$iterations$salt$hash
 */
public class PasswordEncoder {

    private static final int ITERATIONS = 600_000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final String PREFIX = "$pbkdf2$";

    private static final SecureRandom secureRandom = new SecureRandom();

    /**
     * Hache un mot de passe clair avec un sel aléatoire.
     *
     * @param rawPassword le mot de passe en clair
     * @return la chaîne hachée au format $pbkdf2$iterations$salt$hash
     */
    public static String encode(String rawPassword) {
        byte[] salt = generateSalt();
        byte[] hash = pbkdf2(rawPassword, salt, ITERATIONS, KEY_LENGTH);
        String saltBase64 = Base64.getEncoder().encodeToString(salt);
        String hashBase64 = Base64.getEncoder().encodeToString(hash);
        return PREFIX + ITERATIONS + "$" + saltBase64 + "$" + hashBase64;
    }

    /**
     * Vérifie si un mot de passe clair correspond à un hash stocké.
     *
     * @param rawPassword     le mot de passe en clair
     * @param encodedPassword le hash stocké (format $pbkdf2$iterations$salt$hash)
     * @return true si le mot de passe correspond
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        if (encodedPassword == null || !encodedPassword.startsWith(PREFIX)) {
            return false;
        }

        // Format : $pbkdf2$iterations$salt$hash → après PREFIX : iterations$salt$hash
        String content = encodedPassword.substring(PREFIX.length());
        int firstDollar = content.indexOf('$');
        int secondDollar = content.indexOf('$', firstDollar + 1);

        if (firstDollar == -1 || secondDollar == -1) {
            return false;
        }

        String iterationsStr = content.substring(0, firstDollar);
        String saltBase64 = content.substring(firstDollar + 1, secondDollar);
        String storedHashBase64 = content.substring(secondDollar + 1);

        int iterations;
        try {
            iterations = Integer.parseInt(iterationsStr);
        } catch (NumberFormatException e) {
            return false;
        }

        byte[] salt = Base64.getDecoder().decode(saltBase64);
        byte[] hash = pbkdf2(rawPassword, salt, iterations, KEY_LENGTH);
        String hashBase64 = Base64.getEncoder().encodeToString(hash);

        return hashBase64.equals(storedHashBase64);
    }

    /**
     * Génère un sel aléatoire.
     */
    private static byte[] generateSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        secureRandom.nextBytes(salt);
        return salt;
    }

    /**
     * Calcule le hash PBKDF2.
     */
    private static byte[] pbkdf2(String password, byte[] salt, int iterations, int keyLength) {
        try {
            KeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, keyLength);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            return factory.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Erreur lors du hachage du mot de passe", e);
        }
    }
}
