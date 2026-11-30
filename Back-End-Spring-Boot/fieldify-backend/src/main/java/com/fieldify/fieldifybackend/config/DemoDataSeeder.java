package com.fieldify.fieldifybackend.config;

import com.fieldify.fieldifybackend.model.*;
import com.fieldify.fieldifybackend.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Générateur idempotent de données synthétiques réalistes pour l'environnement de développement.
 * Préserve les données réelles et de démonstration existantes et n'ajoute que les enregistrements manquants.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DemoDataSeeder {

    private static final int BATCH_SIZE = 500;
    private static final String DEMO_EMAIL_PREFIX = "demo.player.";
    private static final String DEMO_EMAIL_DOMAIN = "@fieldify.tn";

    private static final String[] FIRST_NAMES = {
            "Youssef", "Amine", "Mehdi", "Karim", "Sami", "Nabil", "Rami", "Omar",
            "Tarek", "Bilel", "Firas", "Walid", "Anis", "Houssem", "Skander",
            "Ines", "Sarra", "Yasmine", "Nour", "Mariem", "Salma", "Lina", "Amira", "Rania", "eya"
    };

    private static final String[] LAST_NAMES = {
            "Ben Ali", "Trabelsi", "Gharbi", "Mansouri", "Jaziri", "Bouazizi", "Khelifi",
            "Chaabane", "Mejri", "Hamdi", "Sassi", "Zidi", "Mrad", "Ayari", "Sellami",
            "Maalej", "Kammoun", "Fakhfakh", "Louati", "Ellouze"
    };

    private static final String[] CITIES = {
            "Sfax Centre", "Sfax Nord", "Sfax Sud", "Tunis", "La Marsa",
            "Ariana", "Sousse", "Monastir", "Hammamet", "Nabeul", "Bizerte", "Gabès"
    };

    private static final String[] STREETS = {
            "Avenue Habib Bourguiba", "Rue de la République", "Avenue Majida Boulila",
            "Route de Tunis", "Corniche", "Rue Ibn Khaldoun", "Avenue de la Liberté",
            "Rue Tahar Sfar", "Avenue Farhat Hached", "Boulevard de l'Environnement"
    };

    private static final String[] TIME_SLOTS = {
            "08:00 - 09:00", "09:00 - 10:00", "10:00 - 11:00", "11:00 - 12:00",
            "12:00 - 13:00", "13:00 - 14:00", "14:00 - 15:00", "15:00 - 16:00",
            "16:00 - 17:00", "17:00 - 18:00", "18:00 - 19:00", "19:00 - 20:00",
            "20:00 - 21:00", "21:00 - 22:00"
    };

    private static final Map<String, List<String>> SPORT_EQUIPMENTS = Map.of(
            "Football", List.of("Éclairage LED", "Vestiaires", "Douches", "Parking", "Gradins", "Ballons fournis"),
            "Padel", List.of("Vitres panoramiques", "Éclairage LED", "Vestiaires", "Location raquettes", "Parking"),
            "Tennis", List.of("Terre battue", "Éclairage", "Tribunes", "Cafétéria", "Vestiaires"),
            "Basket-ball", List.of("Parquet bois", "Climatisation", "Vestiaires", "Tableau d'affichage", "Parking"),
            "Volley-ball", List.of("Filet pro", "Douches", "Parking", "Éclairage", "Espace détente"),
            "Golf", List.of("18 trous", "Voiturette", "Caddie", "Restaurant", "Pro-shop"),
            "Piscine privée", List.of("Chauffage", "Jacuzzi", "Transats", "Espace détente", "Parking")
    );

    private static final Map<String, List<String>> SPORT_IMAGES = Map.of(
            "Football", List.of("/images/footbalfieldimg1.jpg", "/images/footbalfieldimg2.jpg", "/images/footbalfieldimg3.webp", "/images/footbalfieldimg4.webp"),
            "Padel", List.of("/images/padelfield.webp"),
            "Tennis", List.of("/images/tennisfield.jpg"),
            "Basket-ball", List.of("/images/basketballfield.webp"),
            "Volley-ball", List.of("/images/volleyballfield.jpeg"),
            "Golf", List.of("/images/golffield.jpg"),
            "Piscine privée", List.of("/images/footbalfieldimg1.jpg")
    );

    private final DemoDataProperties properties;
    private final UserRepository userRepository;
    private final SportRepository sportRepository;
    private final TerrainRepository terrainRepository;
    private final ReservationRepository reservationRepository;
    private final InvitationRepository invitationRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public void seed(User demoManager) {
        long startMs = System.currentTimeMillis();
        log.info("🚀 Démarrage du seeding synthétique (cibles: players={}, terrains={}, reservations={}, invitations={})...",
                properties.getPlayers(), properties.getTerrains(),
                properties.getReservations(), properties.getInvitations());

        int createdPlayers = seedSyntheticPlayers();
        int createdTerrains = seedSyntheticTerrains(demoManager);
        int createdReservations = seedSyntheticReservations();
        int createdInvitations = seedSyntheticInvitations();

        long elapsedMs = System.currentTimeMillis() - startMs;
        log.info("✅ Seeding synthétique terminé en {} ms (+{} joueurs, +{} terrains, +{} réservations, +{} invitations).",
                elapsedMs, createdPlayers, createdTerrains, createdReservations, createdInvitations);
    }

    private int seedSyntheticPlayers() {
        int target = properties.getPlayers();
        Set<String> existingEmails = userRepository.findAllEmails();
        List<User> toInsert = new ArrayList<>();
        String sharedPasswordHash = null;

        for (int i = 1; i <= target; i++) {
            String email = String.format("%s%03d%s", DEMO_EMAIL_PREFIX, i, DEMO_EMAIL_DOMAIN);
            if (existingEmails.contains(email)) {
                continue;
            }
            if (sharedPasswordHash == null) {
                sharedPasswordHash = PasswordEncoder.encode("123456");
            }
            String first = FIRST_NAMES[(i - 1) % FIRST_NAMES.length];
            String firstCap = Character.toUpperCase(first.charAt(0)) + first.substring(1);
            String last = LAST_NAMES[((i - 1) / FIRST_NAMES.length * 3 + i) % LAST_NAMES.length];
            String phone = String.format("21%06d", i);

            toInsert.add(User.builder()
                    .name(firstCap + " " + last)
                    .email(email)
                    .phone(phone)
                    .passwordHash(sharedPasswordHash)
                    .role(Role.PLAYER)
                    .emailVerified(true)
                    .build());
            existingEmails.add(email);
        }

        if (!toInsert.isEmpty()) {
            saveInBatches(toInsert, userRepository);
        }
        return toInsert.size();
    }

    private int seedSyntheticTerrains(User demoManager) {
        long existingCount = terrainRepository.count();
        int target = properties.getTerrains();
        if (existingCount >= target) {
            return 0;
        }

        List<Sport> sports = sportRepository.findAll();
        if (sports.isEmpty()) {
            log.warn("Aucun sport disponible pour générer les terrains synthétiques.");
            return 0;
        }

        Set<String> existingNames = terrainRepository.findAllNames();
        Random rng = new Random(101L);
        List<Terrain> toInsert = new ArrayList<>();
        int index = 1;

        while (existingCount + toInsert.size() < target) {
            Sport sport = sports.get((index - 1) % sports.size());
            String city = CITIES[(index - 1) % CITIES.length];
            String street = STREETS[(index * 3) % STREETS.length];
            String name = String.format("%s Arena %s #%02d", sport.getName(), city.split(" ")[0], index);
            index++;

            if (existingNames.contains(name)) {
                continue;
            }

            List<String> equipPool = SPORT_EQUIPMENTS.getOrDefault(sport.getName(), List.of("Éclairage", "Vestiaires", "Parking"));
            int equipCount = Math.min(equipPool.size(), 3 + rng.nextInt(Math.max(1, equipPool.size() - 2)));
            List<String> equipments = new ArrayList<>(equipPool.subList(0, equipCount));

            List<String> imgPool = SPORT_IMAGES.getOrDefault(sport.getName(), List.of("/images/footbalfieldimg1.jpg"));
            String img = imgPool.get(rng.nextInt(imgPool.size()));

            double basePrice = switch (sport.getName()) {
                case "Golf" -> 90.0 + rng.nextInt(7) * 10.0;
                case "Piscine privée" -> 65.0 + rng.nextInt(6) * 10.0;
                case "Football" -> 40.0 + rng.nextInt(5) * 10.0;
                default -> 25.0 + rng.nextInt(6) * 5.0;
            };
            double rating = Math.round((4.1 + rng.nextDouble() * 0.9) * 10.0) / 10.0;
            boolean active = (index % 10 != 0); // ~90% actifs, ~10% inactifs

            toInsert.add(Terrain.builder()
                    .name(name)
                    .description("Complexe sportif moderne pour " + sport.getName().toLowerCase() + " situé à " + city + ".")
                    .address((10 + rng.nextInt(190)) + " " + street)
                    .city(city)
                    .pricePerHour(basePrice)
                    .rating(rating)
                    .active(active)
                    .sport(sport)
                    .manager(demoManager)
                    .equipments(equipments)
                    .imageUrls(List.of(img))
                    .build());
            existingNames.add(name);
        }

        if (!toInsert.isEmpty()) {
            saveInBatches(toInsert, terrainRepository);
        }
        return toInsert.size();
    }

    private int seedSyntheticReservations() {
        long existingCount = reservationRepository.count();
        int target = properties.getReservations();
        if (existingCount >= target) {
            return 0;
        }

        List<User> players = userRepository.findByRole(Role.PLAYER);
        List<Terrain> terrains = terrainRepository.findByActiveTrue();
        if (terrains.isEmpty()) {
            terrains = terrainRepository.findAll();
        }
        if (players.isEmpty() || terrains.isEmpty()) {
            log.warn("Joueurs ou terrains manquants pour générer les réservations.");
            return 0;
        }

        // Charger les créneaux déjà occupés (PENDING, CONFIRMED, COMPLETED) pour éviter tout chevauchement
        List<Object[]> existingSlots = reservationRepository.findSlotKeysByStatusIn(
                List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED, ReservationStatus.COMPLETED));
        Set<String> occupiedKeys = new HashSet<>(existingSlots.size() * 2);
        for (Object[] row : existingSlots) {
            occupiedKeys.add(row[0] + "|" + row[1] + "|" + row[2]);
        }

        int needed = (int) (target - existingCount);
        Random rng = new Random(2026L + existingCount);
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        List<Reservation> batch = new ArrayList<>(BATCH_SIZE);
        int created = 0;
        int attempts = 0;
        int maxAttempts = needed * 10;

        while (created < needed && attempts < maxAttempts) {
            attempts++;
            Terrain terrain = terrains.get(rng.nextInt(terrains.size()));
            User player = players.get(rng.nextInt(players.size()));

            // 78% passé (12 derniers mois), 2% aujourd'hui, 20% semaines à venir (1..28 jours)
            int bucket = rng.nextInt(100);
            LocalDate date;
            if (bucket < 78) {
                date = today.minusDays(1 + rng.nextInt(365));
            } else if (bucket < 80) {
                date = today;
            } else {
                date = today.plusDays(1 + rng.nextInt(28));
            }

            int slotIdx = rng.nextInt(TIME_SLOTS.length);
            String slot = TIME_SLOTS[slotIdx];
            String key = terrain.getId() + "|" + date + "|" + slot;

            if (occupiedKeys.contains(key)) {
                continue;
            }

            ReservationStatus status;
            if (date.isBefore(today)) {
                int s = rng.nextInt(100);
                if (s < 78) status = ReservationStatus.COMPLETED;
                else if (s < 90) status = ReservationStatus.CANCELLED;
                else status = ReservationStatus.REJECTED;
            } else {
                int s = rng.nextInt(100);
                if (s < 48) status = ReservationStatus.CONFIRMED;
                else if (s < 86) status = ReservationStatus.PENDING;
                else if (s < 95) status = ReservationStatus.CANCELLED;
                else status = ReservationStatus.REJECTED;
            }

            // Bloquer ce créneau dans le set si non annulé/rejeté
            if (status != ReservationStatus.CANCELLED && status != ReservationStatus.REJECTED) {
                occupiedKeys.add(key);
            }

            LocalDateTime createdAt = date.atTime(8 + (slotIdx % 12), 0).minusDays(1 + rng.nextInt(14));
            if (createdAt.isAfter(now)) {
                createdAt = now.minusHours(1 + rng.nextInt(72));
            }

            batch.add(Reservation.builder()
                    .terrain(terrain)
                    .player(player)
                    .date(date)
                    .timeSlot(slot)
                    .totalPrice(terrain.getPricePerHour())
                    .status(status)
                    .createdAt(createdAt)
                    .build());
            created++;

            if (batch.size() >= BATCH_SIZE) {
                reservationRepository.saveAll(batch);
                entityManager.flush();
                entityManager.clear();
                batch.clear();
            }
        }

        if (!batch.isEmpty()) {
            reservationRepository.saveAll(batch);
            entityManager.flush();
            entityManager.clear();
        }
        return created;
    }

    private int seedSyntheticInvitations() {
        long existingCount = invitationRepository.count();
        int target = properties.getInvitations();
        if (existingCount >= target) {
            return 0;
        }

        List<User> players = userRepository.findByRole(Role.PLAYER);
        List<Reservation> reservations = reservationRepository.findAll();
        if (players.size() < 2 || reservations.isEmpty()) {
            log.warn("Pas assez de joueurs ou de réservations pour générer des invitations.");
            return 0;
        }

        List<Object[]> existingPairs = invitationRepository.findAllReservationEmailPairs();
        Set<String> seenPairs = new HashSet<>(existingPairs.size() * 2);
        for (Object[] row : existingPairs) {
            seenPairs.add(row[0] + "|" + ((String) row[1]).toLowerCase());
        }

        int needed = (int) (target - existingCount);
        Random rng = new Random(3030L + existingCount);
        LocalDateTime now = LocalDateTime.now();

        List<Invitation> batch = new ArrayList<>(BATCH_SIZE);
        int created = 0;
        int attempts = 0;
        int maxAttempts = needed * 10;

        while (created < needed && attempts < maxAttempts) {
            attempts++;
            Reservation reservation = reservations.get(rng.nextInt(reservations.size()));
            User invitee = players.get(rng.nextInt(players.size()));

            String organizerEmail = reservation.getPlayer().getEmail().toLowerCase();
            String invitedEmail = invitee.getEmail().toLowerCase();
            if (organizerEmail.equals(invitedEmail)) {
                continue; // Pas d'auto-invitation
            }

            String pairKey = reservation.getId() + "|" + invitedEmail;
            if (seenPairs.contains(pairKey)) {
                continue;
            }
            seenPairs.add(pairKey);

            int s = rng.nextInt(100);
            InvitationStatus status;
            if (s < 45) status = InvitationStatus.ACCEPTED;
            else if (s < 80) status = InvitationStatus.PENDING;
            else status = InvitationStatus.DECLINED;

            LocalDateTime createdAt = reservation.getCreatedAt().plusMinutes(5 + rng.nextInt(240));
            if (createdAt.isAfter(now)) {
                createdAt = now.minusMinutes(1 + rng.nextInt(60));
            }

            batch.add(Invitation.builder()
                    .reservation(reservation)
                    .invitedEmail(invitedEmail)
                    .status(status)
                    .createdAt(createdAt)
                    .build());
            created++;

            if (batch.size() >= BATCH_SIZE) {
                invitationRepository.saveAll(batch);
                entityManager.flush();
                entityManager.clear();
                batch.clear();
            }
        }

        if (!batch.isEmpty()) {
            invitationRepository.saveAll(batch);
            entityManager.flush();
            entityManager.clear();
        }
        return created;
    }

    private <T> void saveInBatches(List<T> items, org.springframework.data.jpa.repository.JpaRepository<T, Long> repository) {
        for (int i = 0; i < items.size(); i += BATCH_SIZE) {
            int end = Math.min(i + BATCH_SIZE, items.size());
            repository.saveAll(items.subList(i, end));
            entityManager.flush();
            entityManager.clear();
        }
    }
}
