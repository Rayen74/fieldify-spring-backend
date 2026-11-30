package com.fieldify.fieldifybackend.repository;

import com.fieldify.fieldifybackend.model.Invitation;
import com.fieldify.fieldifybackend.model.InvitationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InvitationRepository extends JpaRepository<Invitation, Long> {
    List<Invitation> findByInvitedEmail(String invitedEmail);
    List<Invitation> findByReservationId(Long reservationId);
    Optional<Invitation> findByReservationIdAndInvitedEmail(Long reservationId, String invitedEmail);
    
    /**
     * Trouve les invitations acceptées pour un e-mail donné.
     * Utilisé pour récupérer les réservations où l'utilisateur est invité (non organisateur).
     */
    List<Invitation> findByInvitedEmailAndStatus(String invitedEmail, InvitationStatus status);

    @EntityGraph(attributePaths = {"reservation", "reservation.terrain", "reservation.terrain.sport", "reservation.player"})
    Page<Invitation> findByInvitedEmailIgnoreCaseOrderByCreatedAtDesc(String invitedEmail, Pageable pageable);

    @Query("SELECT i.status, COUNT(i) FROM Invitation i GROUP BY i.status")
    List<Object[]> countGroupByStatus();

    @Query("SELECT i.reservation.id, i.invitedEmail FROM Invitation i")
    List<Object[]> findAllReservationEmailPairs();
}
