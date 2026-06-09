package constellation.Service.SatelliteService.Impl;

import constellation.Model.Domain.Exception.SpaceOperationException;
import constellation.Model.Domain.Satellite.Satellite;
import constellation.Model.Domain.Satellite.SatelliteParam.SatelliteParam;
import constellation.Model.Factory.SatelliteFactory.SatelliteFactory;
import constellation.Repository.SatellitesRepository;
import constellation.Service.SatelliteService.SatelliteService;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SatelliteServiceDB implements SatelliteService {

  private final SatellitesRepository repository;
  private final List<SatelliteFactory> factories;

  /**
   * Получить спутник по ID. Кэш: satellite::{id}, TTL 10 мин.
   */
  @Cacheable(value = "satellite", key = "#id")
  public Optional<Satellite> getSatelliteById(Long id) {
    return repository.findById(id);
  }

  /**
   * Получить список всех спутников. Кэш: satellites::all::all, TTL 5 мин.
   */
  @Cacheable(value = "satellites::all", key = "'all'")
  public List<Satellite> getAllSatellites() {
    return repository.findAll();
  }

  /**
   * Создать спутник — инвалидирует кэш списка всех спутников.
   */
  @Transactional
  @Override
  @CacheEvict(value = "satellites::all", allEntries = true)
  public Satellite createSatellite(SatelliteParam param) throws SpaceOperationException {
    for (SatelliteFactory factory : factories) {
      if (factory.isSatelliteTypeSupported(param.getType())) {
        try {
          return factory.createSatelliteWithParameter(param);
        } catch (SpaceOperationException e) {
          System.out.printf("Ошибка создания спутника: %s%n", e);
        }
      }
    }
    throw new SpaceOperationException(
        String.format("Тип спутника %s не поддерживается сервисом", param.getType()));
  }

  /**
   * Обновить данные спутника — инвалидирует кэш конкретного спутника и список всех.
   */
  @Transactional
  @Caching(evict = {
      @CacheEvict(value = "satellite", key = "#id"),
      @CacheEvict(value = "satellites::all", allEntries = true)
  })
  public Satellite updateSatellite(Long id, Satellite updated) {
    Satellite existing = repository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("Спутник не найден: " + id));
    // обновление полей — делегируется репозиторию через save
    return repository.save(updated);
  }

  /**
   * Удалить спутник — инвалидирует кэш конкретного спутника и список всех.
   */
  @Transactional
  @Caching(evict = {
      @CacheEvict(value = "satellite", key = "#id"),
      @CacheEvict(value = "satellites::all", allEntries = true)
  })
  public void deleteSatelliteById(Long id) {
    repository.deleteById(id);
  }

  @Transactional
  @Override
  public void executeMission(Satellite satellite) {
    Optional<Satellite> resultOpt = repository.findByName(satellite.getName());
    resultOpt.ifPresent(Satellite::executeMission);
  }

  @Transactional
  public Optional<Satellite> findById(Long id) {
    return repository.findById(id);
  }
}
