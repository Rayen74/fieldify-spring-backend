package com.fieldify.fieldifybackend.repository;

import com.fieldify.fieldifybackend.model.OtpVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository Spring Data JPA pour l'entité OtpVerification.
 * Fournit les méthodes pour trouver les codes OTP par e-mail.
 */
@Repository
public interface OtpRepository extends JpaRepository<OtpVerification, Long> {

    /**
     * Trouve le dernier code OTP non utilisé pour un e-mail donné, ordonné par date de création décroissante.
     *
     * @param email l'adresse e-mail
     * @return le dernier code OTP non utilisé, s'il existe
     */
    Optional<OtpVerification> findTopByEmailAndUsedFalseOrderByCreatedAtDesc(String email);

    /**
     * Trouve tous les codes OTP associés à un e-mail donné.
     *
     * @param email l'adresse e-mail
     * @return la liste des codes OTP pour cet e-mail
     */
    java.util.List<OtpVerification> findByEmail(String email);
}
