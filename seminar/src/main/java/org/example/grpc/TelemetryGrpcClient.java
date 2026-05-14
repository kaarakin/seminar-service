package org.example.grpc;

import io.grpc.stub.StreamObserver;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.example.domains.satellites.Satellite;
import org.example.repository.SatelliteJpaRepository;
import org.example.telemetry.grpc.TelemetryRequest;
import org.example.telemetry.grpc.TelemetryServiceGrpc;
import org.example.telemetry.grpc.TelemetryUpdate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
public class TelemetryGrpcClient {

    @GrpcClient("telemetry-service")
    private TelemetryServiceGrpc.TelemetryServiceStub telemetryStub;

    private final SatelliteJpaRepository satelliteRepo;

    public TelemetryGrpcClient(SatelliteJpaRepository satelliteRepo) {
        this.satelliteRepo = satelliteRepo;
    }

    @PostConstruct
    public void startStreaming() {
        TelemetryRequest request = TelemetryRequest.newBuilder()
                .setSatelliteId("")
                .build();

        telemetryStub.streamTelemetry(request, new StreamObserver<>() {

            @Override
            public void onNext(TelemetryUpdate update) {
                log.info("[Telemetry] {} ({}) — internal: {:.1f}°C, external: {:.1f}°C",
                        update.getSatelliteName(),
                        update.getSatelliteId(),
                        update.getTempInternal(),
                        update.getTempExternal());

                updateSatelliteTemperature(
                        update.getSatelliteName(),
                        update.getTempInternal(),
                        update.getTempExternal()
                );
            }

            @Override
            public void onError(Throwable t) {
                log.error("[Telemetry] Ошибка потока: {}", t.getMessage());
            }

            @Override
            public void onCompleted() {
                log.info("[Telemetry] Поток завершён");
            }
        });
    }

    @Transactional
    public void updateSatelliteTemperature(String name, double tempInternal, double tempExternal) {
        satelliteRepo.findByName(name).ifPresentOrElse(
                satellite -> {
                    satellite.setTempInternal(tempInternal);
                    satellite.setTempExternal(tempExternal);
                    satelliteRepo.save(satellite);
                    log.debug("[Telemetry] Обновлена температура спутника {}", name);
                },
                () -> log.debug("[Telemetry] Спутник '{}' не найден в БД, пропускаем", name)
        );
    }
}
