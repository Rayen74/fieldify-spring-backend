package com.fieldify.fieldifybackend.repository;

import com.fieldify.fieldifybackend.model.Role;
import com.fieldify.fieldifybackend.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Repository Spring Data JPA pour l'entité User.
 * Fournit les méthodes pour trouver les utilisateurs par e-mail.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Trouve un utilisateur par son adresse e-mail.
     *
     * @param email l'adresse e-mail (en minuscules)
     * @return l'utilisateur s'il existe
     */
    Optional<User> findByEmail(String email);

    /**
     * Vérifie si un utilisateur avec l'e-mail donné existe déjà.
     *
     * @param email l'adresse e-mail
     * @return true si l'utilisateur existe
     */
    boolean existsByEmail(String email);

    /**
     * Trouve tous les utilisateurs ayant le rôle spécifié.
     *
     * @param role le rôle (PLAYER, MANAGER, ADMIN)
     * @return la liste des utilisateurs avec ce rôle
     */
    List<User> findByRole(Role role);

    /**
     * Trouve un utilisateur par son nom (insensible à la casse).
     * Utilisé pour résoudre un nom tapé en e-mail lors des invitations.
     *
     * @param name le nom de l'utilisateur
     * @return l'utilisateur s'il existe
     */
    Optional<User> findByNameIgnoreCase(String name);

    Page<User> findByRole(Role role, Pageable pageable);

    long countByRole(Role role);

    @Query("SELECT u.email FROM User u")
    Set<String> findAllEmails();
}
