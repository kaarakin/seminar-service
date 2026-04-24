package org.example.domains.satellites;

// Класс CommunicationSatellite соответствует спутнику связи
public class CommunicationSatellite extends Satellite {
    private final double bandwidth;

    // Конструктор класса CommunicationSatellite принимает название спутника, уровень заряда, пропускную способность
    public CommunicationSatellite(String name, double batteryLevel, double bandwidth) {
        super(name, batteryLevel);
        this.bandwidth = bandwidth;
    }

    // Геттер getBandwidth возвращает пропускную способность в Мбит/c
    public double getBandwidth() {
        return bandwidth;
    }

    // Метод sendData принимает dataAmount и выполняет передачу dataAmount Мбит данных
    private void sendData(double dataAmount) {
        System.out.println(name + ": Отправил " + dataAmount + " Мбит данных!");
    }

    // Метод performMission выполняет миссию спутника, а именно передает данные
    @Override
    public void performMission() {
        if (state.isActive()) {
            System.out.println(name + ": Передача данных со скоростью " + bandwidth + " Мбит/с");
            sendData(bandwidth);
            energy.consume(0.05);
        } else {
            System.out.println("❌ " + name + ": Не может выполнить миссию - не активен");
        }
    }

    // Метод toString выводит информацию о спутнике в виде строки
    @Override
    public String toString() {
        return "ImagingSatellite{" +
                "bandwidth=" + bandwidth +
                ", name=" + name + '\'' +
                ", isActive=" + state +
                ", batteryLevel=" + energy +
                '}';
    }
}
