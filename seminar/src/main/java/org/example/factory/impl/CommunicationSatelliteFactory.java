package org.example.factory.impl;

import org.example.domains.satellites.*;
import org.example.factory.SatelliteFactory;
import org.springframework.stereotype.Component;

@Component
public class CommunicationSatelliteFactory implements SatelliteFactory {
    @Override
    public Satellite createSatelliteWithParameter(SatelliteParam param) {
        if (SatelliteType.COMMUNICATION.equals(param.getType())
                && param instanceof CommunicationSatelliteParam communicationParam) {
            return new CommunicationSatellite(
                    communicationParam.getName(),
                    communicationParam.getBatteryLevel(),
                    communicationParam.getBandwidth()
            );
        }
        throw new RuntimeException("Данный тип параметров не поддерживается");
    }

    @Override
    public boolean isSatelliteTypeSupported(SatelliteType type) {
        return SatelliteType.COMMUNICATION.equals(type);
    }
}
