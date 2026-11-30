package com.fieldify.fieldifybackend.repository;

import com.fieldify.fieldifybackend.model.Terrain;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface TerrainRepository extends JpaRepository<Terrain, Long> {
    List<Terrain> findByActiveTrue();
    List<Terrain> findByActiveTrueAndManagerId(Long managerId);
    
    @Query("SELECT t FROM Terrain t WHERE t.active = true AND " +
           "(:sport IS NULL OR t.sport.name = :sport) AND " +
           "(:city IS NULL OR t.city = :city) AND " +
           "(:maxPrice IS NULL OR t.pricePerHour <= :maxPrice) AND " +
           "(:search IS NULL OR LOWER(t.name) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(t.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Terrain> findByFilters(@Param("sport") String sport, @Param("city") String city,
                                @Param("maxPrice") Double maxPrice, @Param("search") String search);

    @Query("SELECT t FROM Terrain t WHERE t.active = true AND " +
           "(:sport IS NULL OR t.sport.name = :sport) AND " +
           "(:city IS NULL OR t.city = :city) AND " +
           "(:maxPrice IS NULL OR t.pricePerHour <= :maxPrice) AND " +
           "(:search IS NULL OR LOWER(t.name) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(t.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Terrain> findByFilters(@Param("sport") String sport, @Param("city") String city,
                                @Param("maxPrice") Double maxPrice, @Param("search") String search,
                                Pageable pageable);

    long countByActiveTrue();

    @Query("SELECT t.name FROM Terrain t")
    Set<String> findAllNames();
}
