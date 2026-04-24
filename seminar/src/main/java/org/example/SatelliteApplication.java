package org.example;

import org.example.domains.satellites.CommunicationSatelliteParam;
import org.example.domains.satellites.ImagingSatelliteParam;
import org.example.domains.satellites.Satellite;
import org.example.factory.SatelliteFactory;
import org.example.factory.impl.CommunicationSatelliteFactory;
import org.example.factory.impl.ImagingSatelliteFactory;
import org.example.repository.ConstellationRepository;
import org.example.services.ConstellationService;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class SatelliteApplication {
    public static void main(String[] args) {
        System.out.println("ЗАПУСК СИСТЕМЫ УПРАВЛЕНИЯ СПУТНИКОВОЙ ГРУППИРОВКОЙ");
        System.out.println("=".repeat(60));

        ConfigurableApplicationContext context = SpringApplication.run(SatelliteApplication.class, args);

        ConstellationRepository constellationRepository = context.getBean(ConstellationRepository.class);
        ConstellationService operationCenter = context.getBean(ConstellationService.class);

        SatelliteFactory communicationFactory = context.getBean(CommunicationSatelliteFactory.class);
        SatelliteFactory imagingFactory = context.getBean(ImagingSatelliteFactory.class);

        System.out.println("СОЗДАНИЕ СПЕЦИАЛИЗИРОВАННЫХ СПУТНИКОВ");
        System.out.println("=".repeat(45));

        // Создание спутников связи
        Satellite comSat1 = communicationFactory.createSatelliteWithParameter(
                new CommunicationSatelliteParam("Связь-1", 0.85, 100.0)
        );
        Satellite comSat2 = communicationFactory.createSatelliteWithParameter(
                new CommunicationSatelliteParam("Связь-2", 0.75, 1000)
        );

        // Создание спутников дистанционного зондирования Земли
        Satellite imgSat1 = imagingFactory.createSatelliteWithParameter(
                new ImagingSatelliteParam("ДЗЗ-1", 0.92, 2.5)
        );
        Satellite imgSat2 = imagingFactory.createSatelliteWithParameter(
                new ImagingSatelliteParam("ДЗЗ-2", 0.45, 1.0)
        );
        Satellite imgSat3 = imagingFactory.createSatelliteWithParameter(
                new ImagingSatelliteParam("ДЗЗ-3", 0.15, 0.5)
        );

        System.out.println("=".repeat(45));

        // Создание группировки
        operationCenter.createAndSaveConstellation("Орбита-1");
        operationCenter.createAndSaveConstellation("Орбита-2");
        System.out.println("=".repeat(45));

        // Добавление спутников в группировки спутников
        System.out.println("\n ДОБАВЛЕНИЕ СПУТНИКОВ:");

        operationCenter.addSatelliteToConstellation("Орбита-1", comSat1);
        operationCenter.addSatelliteToConstellation("Орбита-1", imgSat1);
        operationCenter.addSatelliteToConstellation("Орбита-1", imgSat2);

        operationCenter.addSatelliteToConstellation("Орбита-2", comSat2);
        operationCenter.addSatelliteToConstellation("Орбита-2", imgSat3);
        System.out.println("=".repeat(35));

        // Вывод начального состояния спутников группировки
        operationCenter.showConstellationStatus("Орбита-1");
        operationCenter.showConstellationStatus("Орбита-2");

        // Активация спутников
        operationCenter.activateAllSatellites("Орбита-1");
        operationCenter.executeConstellationMission("Орбита-1");
        operationCenter.showConstellationStatus("Орбита-1");

        System.out.println(constellationRepository.getAllConstellations().toString());

    }
}