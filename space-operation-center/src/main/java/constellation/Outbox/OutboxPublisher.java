package constellation.Outbox;

import constellation.events.proto.SatelliteEvent;
import constellation.events.proto.SatelliteEventType;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxPublisher {

  private final OutboxRepository outboxRepository;
  private final KafkaTemplate<String, byte[]> kafkaTemplate;

  @Value("${KAFKA_TOPIC_SATELLITE_EVENTS:satellite-events}")
  private String topic;

  /**
   * Каждые 5 секунд выбирает PENDING-записи из outbox и публикует их в Kafka.
   * При успехе обновляет статус на SENT.
   */
  @Scheduled(fixedDelayString = "${outbox.scheduler.interval-ms:5000}")
  @Transactional
  public void publishPendingEvents() {
    List<OutboxEvent> pending = outboxRepository.findByStatus(OutboxStatus.PENDING);
    if (pending.isEmpty()) {
      return;
    }
    log.debug("Outbox scheduler: найдено {} записей PENDING", pending.size());

    for (OutboxEvent outboxEvent : pending) {
      try {
        SatelliteEvent kafkaEvent = buildKafkaEvent(outboxEvent);
        byte[] payload = kafkaEvent.toByteArray();

        // Ключ = satellite_id — обеспечивает идемпотентность на уровне партиции Kafka
        kafkaTemplate.send(topic, String.valueOf(outboxEvent.getAggregateId()), payload)
            .get(); // блокируем до подтверждения брокером

        outboxEvent.setStatus(OutboxStatus.SENT);
        outboxRepository.save(outboxEvent);

        log.info("Outbox: событие {} для спутника {} отправлено в Kafka",
            outboxEvent.getEventType(), outboxEvent.getAggregateId());

      } catch (Exception e) {
        log.error("Outbox: не удалось отправить событие id={}: {}",
            outboxEvent.getId(), e.getMessage());
        // Оставляем статус PENDING — повторная попытка на следующей итерации
      }
    }
  }

  private SatelliteEvent buildKafkaEvent(OutboxEvent outboxEvent) {
    SatelliteEventType type = switch (outboxEvent.getEventType()) {
      case CREATED -> SatelliteEventType.SATELLITE_ADDED;
      case DELETED -> SatelliteEventType.SATELLITE_REMOVED;
    };

    return SatelliteEvent.newBuilder()
        .setEventId(outboxEvent.getId().toString())
        .setType(type)
        .setSatelliteId(outboxEvent.getAggregateId())
        .build();
  }
}
