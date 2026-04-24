package org.example.services;

import lombok.RequiredArgsConstructor;
import org.example.domains.satellites.Satellite;
import org.example.domains.satellites.SatelliteParam;
import org.example.factory.SatelliteFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class SatelliteService {
    private final List<SatelliteFactory> factories;

    public Satellite createSatellite(SatelliteParam param) {
        SatelliteFactory factory = factories.stream()
                .filter(satelliteFactory -> satelliteFactory
                        .isSatelliteTypeSupported(param.getType()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Данный тип параметров не поддерживается"));

        return factory.createSatelliteWithParameter(param);
    }
}
