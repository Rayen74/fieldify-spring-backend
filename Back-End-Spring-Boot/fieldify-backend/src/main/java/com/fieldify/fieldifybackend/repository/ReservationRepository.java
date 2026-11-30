package com.fieldify.fieldifybackend.repository;

import com.fieldify.fieldifybackend.model.Reservation;
import com.fieldify.fieldifybackend.model.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByPlayerIdOrderByDateDesc(Long playerId);
    
    boolean existsByTerrainIdAndDateAndTimeSlotAndStatusIn(
            Long terrainId, LocalDate date, String timeSlot, List<ReservationStatus> activeStatuses);
    
    List<Reservation> findByTerrainIdAndDateAndStatusIn(
            Long terrainId, LocalDate date, List<ReservationStatus> activeStatuses);
    
    @EntityGraph(attributePaths = {"terrain", "terrain.sport", "player"})
    List<Reservation> findByTerrainManagerIdOrderByDateDesc(Long managerId);

    @EntityGraph(attributePaths = {"terrain", "terrain.sport", "player"})
    Page<Reservation> findByTerrainManagerIdOrderByDateDesc(Long managerId, Pageable pageable);

    @EntityGraph(attributePaths = {"terrain", "terrain.sport", "player"})
    Page<Reservation> findByPlayerIdOrderByDateDesc(Long playerId, Pageable pageable);

    List<Reservation> findByTerrainId(Long terrainId);

    @Query("SELECT r.status, COUNT(r) FROM Reservation r GROUP BY r.status")
    List<Object[]> countGroupByStatus();

    @Query("SELECT r.terrain.id, r.date, r.timeSlot FROM Reservation r WHERE r.status IN :statuses")
    List<Object[]> findSlotKeysByStatusIn(List<ReservationStatus> statuses);
}
