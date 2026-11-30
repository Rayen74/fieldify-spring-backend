package com.fieldify.fieldifybackend.model;

/**
 * Énumération des rôles utilisateurs dans Fieldify.
 * L'inscription publique fixe obligatoirement le rôle à PLAYER.
 */
public enum Role {
    PLAYER,
    MANAGER,
    ADMIN
}
