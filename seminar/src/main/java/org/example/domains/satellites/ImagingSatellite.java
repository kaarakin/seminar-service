package org.example.domains.satellites;

// Класс ImagingSatellite соответствует спутнику дистанционного зондирования Земли (ДЗЗ)
public class ImagingSatellite extends Satellite {
    private final double resolution;
    private int photosTaken;

    // Конструктор класса ImagingSatellite принимает название спутника, уровень заряда, разрешение изображения
    public ImagingSatellite(String name, double batteryLevel, double resolution) {
        super(name, batteryLevel);
        this.resolution  = resolution;
        this.photosTaken = 0;
    }

    // Геттер getResolution возвращает разрешение изображения
    public double getResolution() {
        return resolution;
    }

    // Геттер getPhotosTaken возвращает количество снятых изображений
    public int getPhotosTaken() {
        return photosTaken;
    }

    // Метод takePhoto делает снимок территории
    private void takePhoto() {
        if (state.isActive()) {
            photosTaken++;
            System.out.println(name + ": Снимок #" + photosTaken + " сделан!");
        }
    }

    // Метод performMission выполняет миссию спутника, а именно производит съемку территории
    @Override
    public void performMission() {
        if (state.isActive()) {
            System.out.println(name + ": Съемка территории с разрешением " + resolution + " м/пиксель");
            takePhoto();
            energy.consume(0.08);
        } else {
            System.out.println("❌ " + name + ": Не может выполнить съемку - не активен");
        }
    }

    // Метод toString выводит информацию о спутнике в виде строки
    @Override
    public String toString() {
        return "ImagingSatellite{" +
                "resolution=" + resolution +
                ", photosTaken=" + photosTaken +
                ", name=" + name + '\'' +
                ", isActive=" + state +
                ", batteryLevel=" + energy +
                '}';
    }
}
