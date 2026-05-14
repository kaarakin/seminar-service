package org.example.telemetry;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.example.telemetry.grpc.TelemetryRequest;
import org.example.telemetry.grpc.TelemetryServiceGrpc;
import org.example.telemetry.grpc.TelemetryUpdate;

import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@GrpcService
public class TelemetryGrpcService extends TelemetryServiceGrpc.TelemetryServiceImplBase {

    private static final List<String[]> SATELLITES = List.of(
            new String[]{"SAT-001", "Sputnik-Alpha"},
            new String[]{"SAT-002", "Orion-Beta"},
            new String[]{"SAT-003", "Cosmos-Gamma"}
    );

    private final Random random = new Random();

    @Override
    public void streamTelemetry(TelemetryRequest request,
                                StreamObserver<TelemetryUpdate> responseObserver) {

        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

        scheduler.scheduleAtFixedRate(() -> {
            try {
                for (String[] sat : SATELLITES) {
                    // Пропускаем, если клиент запросил конкретный спутник
                    if (!request.getSatelliteId().isEmpty()
                            && !request.getSatelliteId().equals(sat[0])) {
                        continue;
                    }

                    TelemetryUpdate update = TelemetryUpdate.newBuilder()
                            .setSatelliteId(sat[0])
                            .setSatelliteName(sat[1])
                            .setTempInternal(20.0 + random.nextDouble() * 10)   // 20–30 °C
                            .setTempExternal(-100.0 + random.nextDouble() * 200) // -100…+100 °C
                            .setTimestamp(System.currentTimeMillis())
                            .build();

                    responseObserver.onNext(update);
                }
            } catch (Exception e) {
                scheduler.shutdown();
                responseObserver.onError(e);
            }
        }, 0, 2, TimeUnit.SECONDS);

        // Поток не завершаем — streaming продолжается до отключения клиента
        // responseObserver.onCompleted() не вызываем намеренно
    }
}
