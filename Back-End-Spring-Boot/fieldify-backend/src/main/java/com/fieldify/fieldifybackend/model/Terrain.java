package com.fieldify.fieldifybackend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Entité JPA représentant un terrain / espace sportif.
 */
@Entity
@Table(name = "terrains", indexes = {
        @Index(name = "idx_terrains_manager_id", columnList = "manager_id"),
        @Index(name = "idx_terrains_sport_id", columnList = "sport_id"),
        @Index(name = "idx_terrains_active", columnList = "active")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Terrain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private Double pricePerHour;

    @Builder.Default
    private Double rating = 4.8;

    @Builder.Default
    private boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sport_id", nullable = false)
    private Sport sport;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id", nullable = false)
    private User manager;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "terrain_equipments", joinColumns = @JoinColumn(name = "terrain_id"))
    @Column(name = "equipment")
    @Builder.Default
    private List<String> equipments = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "terrain_images", joinColumns = @JoinColumn(name = "terrain_id"))
    @Column(name = "image_url")
    @Builder.Default
    private List<String> imageUrls = new ArrayList<>();
}
