package org.example.repository;

import org.example.domains.satellites.Satellite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SatelliteJpaRepository extends JpaRepository<Satellite, Long> {
    List<Satellite> findByConstellationConstellationName(String constellationName);

    Optional<Satellite> findByName(String name);

    boolean existsByName(String name);

    @Query("SELECT s FROM Satellite s WHERE s.energy.batteryLevel < :threshold")
    List<Satellite> findLowBatterySatellites(@Param("threshold") double threshold);
}