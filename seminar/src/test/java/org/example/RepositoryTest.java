package org.example.repository;

import org.example.domains.satellites.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@TestPropertySource(properties = {
        // Переопределяем ddl-auto на create-drop для тестов с H2
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
class RepositoryTest {

    @Autowired
    private ConstellationJpaRepository constellationRepo;

    @Autowired
    private SatelliteJpaRepository satelliteRepo;

    @Autowired
    private EnergySystemJpaRepository energyRepo;

    private SatelliteConstellation constellation;

    @BeforeEach
    void setUp() {
        constellation = new SatelliteConstellation("Starlink");
        constellationRepo.save(constellation);
    }

    // ===== ConstellationJpaRepository =====

    @Test
    void shouldSaveAndFindConstellationByName() {
        Optional<SatelliteConstellation> found = constellationRepo.findByConstellationName("Starlink");
        assertThat(found).isPresent();
        assertThat(found.get().getConstellationName()).isEqualTo("Starlink");
    }

    @Test
    void shouldReturnEmptyWhenConstellationNotFound() {
        Optional<SatelliteConstellation> found = constellationRepo.findByConstellationName("Unknown");
        assertThat(found).isEmpty();
    }

    @Test
    void shouldFindAllConstellations() {
        constellationRepo.save(new SatelliteConstellation("OneWeb"));
        List<SatelliteConstellation> all = constellationRepo.findAll();
        assertThat(all).hasSize(2);
    }

    @Test
    void shouldDeleteConstellation() {
        constellationRepo.deleteByConstellationName("Starlink");
        assertThat(constellationRepo.existsByConstellationName("Starlink")).isFalse();
    }

    // ===== SatelliteJpaRepository =====

    @Test
    void shouldSaveAndFindImagingSatelliteByName() {
        ImagingSatellite sat = new ImagingSatellite("SAT-1", 0.9, 0.5);
        constellation.addSattelite(sat);
        constellationRepo.save(constellation);

        Optional<Satellite> found = satelliteRepo.findByName("SAT-1");
        assertThat(found).isPresent();
        assertThat(found.get()).isInstanceOf(ImagingSatellite.class);
    }

    @Test
    void shouldFindSatellitesByConstellationName() {
        ImagingSatellite sat1 = new ImagingSatellite("IMG-1", 0.9, 0.5);
        CommunicationSatellite sat2 = new CommunicationSatellite("COM-1", 0.8, 100.0);
        constellation.addSattelite(sat1);
        constellation.addSattelite(sat2);
        constellationRepo.save(constellation);

        List<Satellite> satellites = satelliteRepo.findByConstellationConstellationName("Starlink");
        assertThat(satellites).hasSize(2);
    }

    @Test
    void shouldFindLowBatterySatellites() {
        ImagingSatellite lowSat = new ImagingSatellite("LOW-SAT", 0.1, 0.5);   // заряд 10%
        ImagingSatellite okSat  = new ImagingSatellite("OK-SAT",  0.9, 0.5);   // заряд 90%
        constellation.addSattelite(lowSat);
        constellation.addSattelite(okSat);
        constellationRepo.save(constellation);

        List<Satellite> lowBattery = satelliteRepo.findLowBatterySatellites(0.2);
        assertThat(lowBattery).hasSize(1);
        assertThat(lowBattery.get(0).getName()).isEqualTo("LOW-SAT");
    }

    // ===== EnergySystem =====

    @Test
    void shouldPersistEnergySystemWithSatellite() {
        ImagingSatellite sat = new ImagingSatellite("SAT-E", 0.75, 1.0);
        constellation.addSattelite(sat);
        constellationRepo.save(constellation);

        Satellite saved = satelliteRepo.findByName("SAT-E").orElseThrow();
        assertThat(saved.getEnergy()).isNotNull();
        assertThat(saved.getEnergy().getBatteryLevel()).isEqualTo(0.75);
    }

    // ===== Embedded SatelliteState =====

    @Test
    void shouldPersistSatelliteStateAsEmbedded() {
        ImagingSatellite sat = new ImagingSatellite("SAT-S", 0.9, 1.0);
        sat.activate();
        constellation.addSattelite(sat);
        constellationRepo.save(constellation);

        Satellite saved = satelliteRepo.findByName("SAT-S").orElseThrow();
        assertThat(saved.getState().isActive()).isTrue();
        assertThat(saved.getState().getStatus()).isEqualTo("Активен");
    }
}