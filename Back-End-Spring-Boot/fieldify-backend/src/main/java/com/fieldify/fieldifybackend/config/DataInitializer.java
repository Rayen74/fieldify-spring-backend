package com.fieldify.fieldifybackend.config;

import com.fieldify.fieldifybackend.model.*;
import com.fieldify.fieldifybackend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final SportRepository sportRepository;
    private final TerrainRepository terrainRepository;
    private final DemoDataProperties demoDataProperties;
    private final DemoDataSeeder demoDataSeeder;

    @Override
    public void run(String... args) {
        log.info("🔄 Initialisation des données de démonstration...");

        // ==================== UTILISATEURS ====================
        User player = userRepository.findByEmail("joueur@fieldify.tn").orElseGet(() -> {
            User p = new User();
            p.setName("Joueur Test");
            p.setEmail("joueur@fieldify.tn");
            p.setPhone("20111222");
            p.setPasswordHash(PasswordEncoder.encode("123456"));
            p.setRole(Role.PLAYER);
            p.setEmailVerified(true);
            return userRepository.save(p);
        });

        User manager = userRepository.findByEmail("gestionnaire@fieldify.tn").orElseGet(() -> {
            User m = new User();
            m.setName("Gestionnaire Complexe");
            m.setEmail("gestionnaire@fieldify.tn");
            m.setPhone("20333444");
            m.setPasswordHash(PasswordEncoder.encode("123456"));
            m.setRole(Role.MANAGER);
            m.setEmailVerified(true);
            return userRepository.save(m);
        });

        User admin = userRepository.findByEmail("admin@fieldify.tn").orElseGet(() -> {
            User a = new User();
            a.setName("Administrateur Fieldify");
            a.setEmail("admin@fieldify.tn");
            a.setPhone("20555666");
            a.setPasswordHash(PasswordEncoder.encode("123456"));
            a.setRole(Role.ADMIN);
            a.setEmailVerified(true);
            return userRepository.save(a);
        });

        // ==================== SPORTS ====================
        String[] sportNames = {"Football", "Padel", "Tennis", "Basket-ball", "Volley-ball", "Golf", "Piscine privée"};
        String[] sportIcons = {"⚽", "🎾", "🎾", "🏀", "🏐", "⛳", "🏊"};

        for (int i = 0; i < sportNames.length; i++) {
            String name = sportNames[i];
            String icon = sportIcons[i];
            Sport sport = sportRepository.findByName(name).orElseGet(() -> {
                Sport s = Sport.builder().name(name).icon(icon).build();
                return sportRepository.save(s);
            });
        }

        // Récupérer les sports par nom
        Sport football = sportRepository.findByName("Football").orElse(null);
        Sport padel = sportRepository.findByName("Padel").orElse(null);
        Sport tennis = sportRepository.findByName("Tennis").orElse(null);
        Sport basketball = sportRepository.findByName("Basket-ball").orElse(null);
        Sport volleyball = sportRepository.findByName("Volley-ball").orElse(null);
        Sport golf = sportRepository.findByName("Golf").orElse(null);
        Sport piscine = sportRepository.findByName("Piscine privée").orElse(null);

        // ==================== TERRAINS ====================
        if (terrainRepository.count() == 0) {
            // 1. Terrain de Football
            Terrain t1 = Terrain.builder()
                    .name("Stade Municipal de Sfax")
                    .description("Grand terrain de football en gazon naturel avec gradins et éclairage LED. Idéal pour les matchs entre amis ou les tournois.")
                    .address("Avenue Habib Bourguiba")
                    .city("Sfax Centre")
                    .pricePerHour(50.0)
                    .rating(4.9)
                    .sport(football)
                    .manager(manager)
                    .equipments(Arrays.asList("Gradins", "Éclairage LED", "Vestiaires", "Douches", "Parking"))
                    .imageUrls(Arrays.asList("/images/footbalfieldimg1.jpg"))
                    .build();
            terrainRepository.save(t1);

            // 2. Terrain de Padel
            Terrain t2 = Terrain.builder()
                    .name("Padel Club Sfax")
                    .description("Terrain de padel professionnel avec vitres et filet de qualité internationale. Ouvert toute l'année.")
                    .address("Rue de la République")
                    .city("Sfax Ville")
                    .pricePerHour(35.0)
                    .rating(4.7)
                    .sport(padel)
                    .manager(manager)
                    .equipments(Arrays.asList("Éclairage", "Vestiaires", "Machine à eau", "Parking"))
                    .imageUrls(Arrays.asList("/images/padelfield.webp"))
                    .build();
            terrainRepository.save(t2);

            // 3. Terrain de Tennis
            Terrain t3 = Terrain.builder()
                    .name("Club Tennis El Mourad")
                    .description("Terrain de tennis en terre battue avec tribunes. Parfait pour les entraînements et les compétitions.")
                    .address("Route de Tunis km 3")
                    .city("Sfax Nord")
                    .pricePerHour(30.0)
                    .rating(4.6)
                    .sport(tennis)
                    .manager(manager)
                    .equipments(Arrays.asList("Terre battue", "Tribunes", "Éclairage", "Cafétéria"))
                    .imageUrls(Arrays.asList("/images/tennisfield.jpg"))
                    .build();
            terrainRepository.save(t3);

            // 4. Terrain de Basket-ball
            Terrain t4 = Terrain.builder()
                    .name("Salle Omnisport Sfax")
                    .description("Salle couverte de basket-ball avec parquet en bois et tabourets rétractables.")
                    .address("Avenue Majida Boulila")
                    .city("Sfax Centre")
                    .pricePerHour(40.0)
                    .rating(4.5)
                    .sport(basketball)
                    .manager(manager)
                    .equipments(Arrays.asList("Parquet", "Tabourets", "Climatisation", "Vestiaires"))
                    .imageUrls(Arrays.asList("/images/basketballfield.webp"))
                    .build();
            terrainRepository.save(t4);

            // 5. Terrain de Volley-ball
            Terrain t5 = Terrain.builder()
                    .name("Plage Volley Sfax")
                    .description("Terrain de volley-ball sur sable avec filets professionnels et ombrage naturel.")
                    .address("Corniche de Sfax")
                    .city("Sfax Plage")
                    .pricePerHour(25.0)
                    .rating(4.8)
                    .sport(volleyball)
                    .manager(manager)
                    .equipments(Arrays.asList("Sable", "Filets pro", "Douches", "Parking"))
                    .imageUrls(Arrays.asList("/images/volleyballfield.jpeg"))
                    .build();
            terrainRepository.save(t5);

            // 6. Terrain de Golf
            Terrain t6 = Terrain.builder()
                    .name("Golf de Sfax")
                    .description("Parcours de golf 18 trous avec greens impeccables et vue panoramique sur la méditerranée.")
                    .address("Route de Skhira")
                    .city("Sfax Sud")
                    .pricePerHour(120.0)
                    .rating(4.9)
                    .sport(golf)
                    .manager(manager)
                    .equipments(Arrays.asList("18 trous", "Cart", "Caddie", "Restaurant", "Bar"))
                    .imageUrls(Arrays.asList("/images/golffield.jpg"))
                    .build();
            terrainRepository.save(t6);

            // 7. Piscine privée
            Terrain t7 = Terrain.builder()
                    .name("Piscine Privée Les Palmiers")
                    .description("Piscine privée chauffée avec espace détente, jacuzzi et bar. Parfaite pour les événements.")
                    .address("Rue Tahar Sfar")
                    .city("Sfax Ouest")
                    .pricePerHour(80.0)
                    .rating(4.7)
                    .sport(piscine)
                    .manager(manager)
                    .equipments(Arrays.asList("Chauffage", "Jacuzzi", "Bar", "Espace détente", "Parking"))
                    .imageUrls(Arrays.asList("/images/footbalfieldimg1.jpg"))
                    .build();
            terrainRepository.save(t7);

            log.info("✅ 7 terrains de démonstration créés.");
        }

        if (demoDataProperties.isEnabled()) {
            demoDataSeeder.seed(manager);
        } else {
            log.info("ℹ️ Génération de données synthétiques désactivée (app.demo-data.enabled=false).");
        }

        log.info("✅ Données de démonstration initialisées avec succès !");
    }
}

