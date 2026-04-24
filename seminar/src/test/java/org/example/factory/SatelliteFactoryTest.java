package org.example.factory;

import org.example.domains.satellites.*;
import org.example.factory.impl.CommunicationSatelliteFactory;
import org.example.factory.impl.ImagingSatelliteFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Тесты фабрик спутников")
public class SatelliteFactoryTest {
    private static SatelliteFactory communicationFactory;
    private static SatelliteFactory imagingFactory;

    @BeforeEach
    void setUp() {
        communicationFactory = new CommunicationSatelliteFactory();
        imagingFactory = new ImagingSatelliteFactory();
    }

    @Test
    @DisplayName("Фабрика спутников связи создает спутник с кастомными параметрами")
    void setCommunicationFactoryCreatesSatelliteWithCustomParameters() {
        // Arrange
        String name = "КомСат-1";
        double batteryLevel = 0.9;
        double bandwidth = 500.0;

        // Act
        Satellite satellite = communicationFactory.createSatelliteWithParameter(
                new CommunicationSatelliteParam(name, batteryLevel, bandwidth)
        );

        // Assert
        assertNotNull(satellite);
        assertInstanceOf(CommunicationSatellite.class, satellite);
        assertEquals(name, satellite.getName());

        CommunicationSatellite commSatellite = (CommunicationSatellite) satellite;
        assertEquals(bandwidth, commSatellite.getBandwidth(), 0.001);
    }

    @Test
    @DisplayName("Фабрика спутников дистанционного зондирования Земли создает спутник с кастомными параметрами")
    void setImagingFactoryCreatesSatelliteWithDefaultParameters() {
        // Arrange
        String name = "ЗондСат-1";
        double batteryLevel = 0.85;
        double resolution = 2.5;

        // Act
        Satellite satellite = imagingFactory.createSatelliteWithParameter(
                new ImagingSatelliteParam(name, batteryLevel, resolution)
        );

        // Assert
        assertNotNull(satellite);
        assertInstanceOf(ImagingSatellite.class, satellite);
        assertEquals(name, satellite.getName());

        ImagingSatellite imgSatellite = (ImagingSatellite) satellite;
        assertEquals(resolution, imgSatellite.getResolution(), 0.001);
    }

    @Test
    @DisplayName("Фабрики реализуют общий интерфейс SatelliteFactory")
    void factoriesImplementCommonInterface() {
        // Arrange
        String name = "ЗондСат-1";
        double batteryLevel = 0.9;
        double param = 2.5;

        // Act
        Satellite commSatellite = imagingFactory.createSatelliteWithParameter(
                new ImagingSatelliteParam(name, batteryLevel, param)
        );
        Satellite imagingSatellite = imagingFactory.createSatelliteWithParameter(
                new ImagingSatelliteParam(name, batteryLevel, param)
        );

        // Assert
        assertNotNull(commSatellite);
        assertNotNull(imagingSatellite);

        assertInstanceOf(Satellite.class, commSatellite);
        assertInstanceOf(Satellite.class, imagingSatellite);
    }
}
