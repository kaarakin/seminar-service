package org.example.domains.satellites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "communication_satellite")
@DiscriminatorValue("COMMUNICATION")
@Getter
@NoArgsConstructor
public class CommunicationSatellite extends Satellite {

    @Column(name = "bandwidth", nullable = false)
    private double bandwidth;

    public CommunicationSatellite(String name, double batteryLevel, double bandwidth) {
        super(name, batteryLevel);
        this.bandwidth = bandwidth;
    }

    private void sendData(double dataAmount) {
        System.out.println(name + ": Отправил " + dataAmount + " Мбит данных!");
    }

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

    @Override
    public String toString() {
        return "CommunicationSatellite{bandwidth=" + bandwidth + ", name='" + name +
                "', state=" + state + ", energy=" + energy + '}';
    }
}