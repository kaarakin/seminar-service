# ConstellationSim

## Запуск

Проект состоит из трех микросервисов:

- __space-operation-center__ - основной сервис, хранит все спутники;
- __mission-scheduler__ - сервис запуска миссий по расписанию;
- __telemetry-service__ - сервис по отправке телеметрии на space-operation-center при помощи kafka и
  gRPC.

Для запуска всех сервисов:

```bash 
docker compose up -d
```

