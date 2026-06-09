package constellation.Service.ConstellationService.ServiceDB;

import constellation.Model.Domain.Constellation.SatelliteConstellation;
import constellation.Model.Domain.Satellite.Satellite;
import constellation.Repository.ConstellationsRepository;
import constellation.Repository.SatellitesRepository;
import java.util.ArrayList;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ConstellationService {

  private final ConstellationsRepository repository;
  private final SatellitesRepository satellitesRepository;

  // ─── Вспомогательные методы валидации ────────────────────────────────────

  private boolean isConstellationCorrect(SatelliteConstellation constellation) {
    if (constellation == null) {
      return false;
    }
    return (constellation.getConstellationName() != null) && !constellation.getConstellationName()
        .isBlank();
  }

  private boolean isConstellationCorrect(String constellationName) {
    if (constellationName == null) {
      return false;
    }
    return !constellationName.isBlank();
  }

  private boolean isSatelliteCorrect(Satellite satellite) {
    if (satellite == null) {
      return false;
    }
    return (satellite.getName() != null) && !satellite.getName().isBlank();
  }

  // ─── Кэшируемые методы чтения ────────────────────────────────────────────

  /**
   * Получить группировку по имени. Кэш: constellation::{name}, TTL 15 мин.
   */
  @Cacheable(value = "constellation", key = "#name")
  public SatelliteConstellation getConstellationByName(String name) {
    return repository.findByConstellationName(name).orElse(null);
  }

  // ─── Методы записи с инвалидацией кэша ───────────────────────────────────

  @Transactional
  public void createAndSaveConstellation(String name) {
    if (repository.findByConstellationName(name).isPresent()) {
      System.out.println("Такая группировка уже есть");
      return;
    }
    if (isConstellationCorrect(name)) {
      SatelliteConstellation constellation = new SatelliteConstellation.ConstellationBuilder()
          .setConstellationName(name).build();
      repository.save(constellation);
    }
  }

  /**
   * Добавить спутник в группировку — инвалидирует кэш группировки и список всех спутников.
   */
  @Transactional
  @Caching(evict = {
      @CacheEvict(value = "constellation", key = "#constellationName"),
      @CacheEvict(value = "satellites::all", allEntries = true)
  })
  public void addSatelliteToConstellation(String constellationName, Satellite satellite) {
    SatelliteConstellation constellation = repository.findByConstellationName(constellationName)
        .orElseThrow(
            () -> new IllegalArgumentException("Группировка не найдена: " + constellationName));
    satellite.setConstellation(constellation);
    constellation.getSatellites().add(satellite);
    satellitesRepository.save(satellite);
  }

  @Transactional
  public void executeConstellationMission(String constellationName) {
    SatelliteConstellation constellation = repository.findByConstellationName(constellationName)
        .orElseThrow(
            () -> new IllegalArgumentException("Группировка не найдена: " + constellationName));
    if (constellation != null) {
      System.out.printf("=== ВЫПОЛНЕНИЕ МИССИЙ ДЛЯ ГРУППИРОВКИ: %s ===%n", constellationName);
      constellation.executeAllMissions();
    }
  }

  @Transactional
  public void activateAllSatellites(String constellationName) {
    SatelliteConstellation constellation = repository.findByConstellationName(constellationName)
        .orElseThrow(
            () -> new IllegalArgumentException("Группировка не найдена: " + constellationName));
    if (constellation != null) {
      System.out.printf("=== АКТИВАЦИЯ СПУТНИКОВ В ГРУППИРОВКЕ: %s ===%n", constellationName);
      constellation.activateSatellites();
    }
  }

  @Transactional
  public void showConstellationStatus(String constellationName) {
    SatelliteConstellation constellation = repository.findByConstellationName(constellationName)
        .orElseThrow(
            () -> new IllegalArgumentException("Группировка не найдена: " + constellationName));
    if (constellation != null) {
      System.out.printf("=== СТАТУС ГРУППИРОВКИ: %s ===%n", constellationName);
      System.out.printf("Количество спутников: %d%n", constellation.getSatellites().size());
      System.out.println(constellation.getSatellitesStatus());
      System.out.println(constellation.getSatellites());
    }
  }

  /**
   * Удалить спутник из группировки — инвалидирует кэш группировки и список всех спутников.
   */
  @Transactional
  @Caching(evict = {
      @CacheEvict(value = "constellation", key = "#constellationName"),
      @CacheEvict(value = "satellites::all", allEntries = true)
  })
  public boolean deleteSatellite(String constellationName, String satelliteName) {
    SatelliteConstellation constellation = repository.findByConstellationName(constellationName)
        .orElseThrow(
            () -> new IllegalArgumentException("Группировка не найдена: " + constellationName));
    Satellite satellite = constellation.satelliteByName(satelliteName);
    if (satellite == null) {
      return false;
    }
    constellation.deleteSatellite(satellite);
    if (constellation.getSatellites().isEmpty()) {
      repository.delete(constellation);
    }
    return true;
  }

  @Transactional
  public SatelliteConstellation constellationFromRepository(String constellationName) {
    return repository.findByConstellationName(constellationName).orElse(null);
  }

  @Transactional
  public Satellite satelliteByName(String constellationName, String name) {
    SatelliteConstellation constellation = repository.findByConstellationName(constellationName)
        .orElseThrow(
            () -> new IllegalArgumentException("Группировка не найдена: " + constellationName));
    Satellite satellite = satellitesRepository.findByName(name).orElseThrow(
        () -> new IllegalArgumentException("Спутник не найден: " + name));
    if (Objects.equals(satellite.getConstellation().getId(), constellation.getId())) {
      return satellite;
    } else {
      return null;
    }
  }

  @Transactional
  public ArrayList<SatelliteConstellation> constellations() {
    return (ArrayList<SatelliteConstellation>) repository.findAll();
  }
}
