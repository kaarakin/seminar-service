package TelemetryService.Kafka;

import TelemetryService.Inbox.InboxEvent;
import TelemetryService.Inbox.InboxRepository;
import com.google.protobuf.InvalidProtocolBufferException;
import constellation.events.proto.SatelliteEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class SatelliteEventConsumer {

  private final SatelliteRegistry satelliteRegistry;
  private final InboxRepository inboxRepository;

  @KafkaListener(
      topics = "${KAFKA_TOPIC_SATELLITE_EVENTS:satellite-events}",
      groupId = "${KAFKA_GROUP_ID:telemetry-service-group}",
      concurrency = "1"
  )
  @Transactional
  public void handleSatelliteEvent(byte[] payload) {
    try {
      SatelliteEvent event = SatelliteEvent.parseFrom(payload);
      String eventId = event.getEventId();

      log.info("Получено событие: тип={} id спутника={} eventId={}",
          event.getType(), event.getSatelliteId(), eventId);

      // Идемпотентность: проверяем, обработано ли событие ранее
      if (inboxRepository.existsById(eventId)) {
        log.warn("Дубликат события eventId={} — пропускаем", eventId);
        return;
      }

      // Атомарно: записываем в inbox + выполняем бизнес-логику
      switch (event.getType()) {
        case SATELLITE_ADDED -> {
          satelliteRegistry.addSatellite(event.getSatelliteId());
          log.info("Добавлен спутник (id={}) в поток телеметрии", event.getSatelliteId());
        }
        case SATELLITE_REMOVED -> {
          satelliteRegistry.removeSatellite(event.getSatelliteId());
          log.info("Удален спутник (id={}) из потока телеметрии", event.getSatelliteId());
        }
        case UNRECOGNIZED -> {
          log.warn("Получен неизвестный тип события eventId={}", eventId);
          return; // не сохраняем в inbox неизвестные события
        }
      }

      // Сохраняем факт обработки — только после успешной бизнес-логики
      inboxRepository.save(new InboxEvent(eventId, event.getSatelliteId(), event.getType().name()));

    } catch (InvalidProtocolBufferException e) {
      log.error("Ошибка парсинга protobuf", e);
    } catch (Exception e) {
      log.error("Ошибка обработки события", e);
      // Бросаем исключение, чтобы транзакция откатилась и Kafka не сдвинул offset
      throw new RuntimeException("Ошибка обработки события", e);
    }
  }
}
