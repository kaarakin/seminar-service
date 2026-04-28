package org.example.repository;

import org.example.domains.satellites.SatelliteConstellation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConstellationJpaRepository extends JpaRepository<SatelliteConstellation, Long> {

    Optional<SatelliteConstellation> findByConstellationName(String name);

    boolean existsByConstellationName(String name);

    void deleteByConstellationName(String name);
}