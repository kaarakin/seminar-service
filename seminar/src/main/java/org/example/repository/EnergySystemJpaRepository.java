package org.example.repository;

import org.example.domains.satellites.EnergySystem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnergySystemJpaRepository extends JpaRepository<EnergySystem, Long> {
}