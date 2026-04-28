package org.example.controllers;

import lombok.RequiredArgsConstructor;
import org.example.domains.satellites.SatelliteConstellation;
import org.example.repository.ConstellationJpaRepository;
import org.example.services.ConstellationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/constellations")
@RequiredArgsConstructor
public class ConstellationController {

    private final ConstellationJpaRepository constellationRepo;
    private final ConstellationService constellationService;

    /** GET /api/constellations — все группировки */
    @GetMapping
    public List<SatelliteConstellation> getAll() {
        return constellationRepo.findAll();
    }

    /** GET /api/constellations/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<SatelliteConstellation> getById(@PathVariable Long id) {
        return constellationRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** POST /api/constellations — создать группировку */
    @PostMapping
    public ResponseEntity<SatelliteConstellation> create(@RequestParam String name) {
        SatelliteConstellation saved = constellationService.createAndSaveConstellation(name);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /** DELETE /api/constellations/{id} */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!constellationRepo.existsById(id)) return ResponseEntity.notFound().build();
        constellationRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}


// ============================================================
// SatelliteController.java — CRUD для спутников
// ============================================================
package org.example.controllers;

import lombok.RequiredArgsConstructor;
import org.example.domains.satellites.Satellite;
import org.example.repository.SatelliteJpaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

        import java.util.List;

@RestController
@RequestMapping("/api/satellites")
@RequiredArgsConstructor
public class SatelliteController {

    private final SatelliteJpaRepository satelliteRepo;

    /** GET /api/satellites */
    @GetMapping
    public List<Satellite> getAll() {
        return satelliteRepo.findAll();
    }

    /** GET /api/satellites/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<Satellite> getById(@PathVariable Long id) {
        return satelliteRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** GET /api/satellites?constellation=StarLink */
    @GetMapping("/by-constellation")
    public List<Satellite> getByConstellation(@RequestParam String constellation) {
        return satelliteRepo.findByConstellationConstellationName(constellation);
    }

    /** GET /api/satellites/low-battery?threshold=0.2 */
    @GetMapping("/low-battery")
    public List<Satellite> getLowBattery(@RequestParam(defaultValue = "0.2") double threshold) {
        return satelliteRepo.findLowBatterySatellites(threshold);
    }

    /** DELETE /api/satellites/{id} */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!satelliteRepo.existsById(id)) return ResponseEntity.notFound().build();
        satelliteRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}


// ============================================================
// EnergySystemController.java — мониторинг энергосистем
// ============================================================
package org.example.controllers;

import lombok.RequiredArgsConstructor;
import org.example.domains.satellites.EnergySystem;
import org.example.repository.EnergySystemJpaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

        import java.util.List;

@RestController
@RequestMapping("/api/energy-systems")
@RequiredArgsConstructor
public class EnergySystemController {

    private final EnergySystemJpaRepository energyRepo;

    /** GET /api/energy-systems */
    @GetMapping
    public List<EnergySystem> getAll() {
        return energyRepo.findAll();
    }

    /** GET /api/energy-systems/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<EnergySystem> getById(@PathVariable Long id) {
        return energyRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}