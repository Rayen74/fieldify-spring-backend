package com.fieldify.fieldifybackend.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propriétés de configuration pour la génération automatique du jeu de données synthétique.
 */
@Data
@ConfigurationProperties(prefix = "app.demo-data")
public class DemoDataProperties {
    private boolean enabled = false;
    private int players = 150;
    private int terrains = 40;
    private int reservations = 10000;
    private int invitations = 3000;
}
