package org.example.factory;

import org.example.domains.satellites.ImagingSatellite;
import org.example.domains.satellites.ImagingSatelliteParam;
import org.example.domains.satellites.Satellite;
import org.example.domains.satellites.SatelliteParam;
import org.example.services.SatelliteService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DisplayName("Тесты сервиса спутников")
public class SatelliteServiceTest {
    private static final String NAME = "TestSatellite";
    private static final Double BATTERY_LEVEL = 0.6;
    private static final Double PARAM = 0.1;

    @Autowired
    private SatelliteService satelliteService;

    @Test
    @DisplayName("Добавление нескольких группировок должно сохранять их все")
    void addAllConstellationTest() {
        SatelliteParam imagingParam = new ImagingSatelliteParam(NAME, BATTERY_LEVEL, PARAM);

        Satellite satellite = satelliteService.createSatellite(imagingParam);

        assertNotNull(satellite);
        assertInstanceOf(ImagingSatellite.class, satellite);
        ImagingSatellite imagingSatellite = (ImagingSatellite) satellite;

        assertEquals(NAME, imagingSatellite.getName());
        assertEquals(BATTERY_LEVEL, imagingSatellite.getEnergy().getBatteryLevel());
        assertEquals(PARAM, imagingSatellite.getResolution());
    }
}
