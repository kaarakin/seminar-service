package org.example.domains.satellites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "imaging_satellite")
@DiscriminatorValue("IMAGING")
@Getter
@NoArgsConstructor
public class ImagingSatellite extends Satellite {

    @Column(name = "resolution", nullable = false)
    private double resolution;

    @Column(name = "photos_taken", nullable = false)
    private int photosTaken = 0;

    public ImagingSatellite(String name, double batteryLevel, double resolution) {
        super(name, batteryLevel);
        this.resolution = resolution;
    }

    private void takePhoto() {
        if (state.isActive()) {
            photosTaken++;
            System.out.println(name + ": Снимок #" + photosTaken + " сделан!");
        }
    }

    @Override
    public void performMission() {
        if (state.isActive()) {
            System.out.println(name + ": Съемка с разрешением " + resolution + " м/пиксель");
            takePhoto();
            energy.consume(0.08);
        } else {
            System.out.println("❌ " + name + ": Не может выполнить съемку - не активен");
        }
    }

    @Override
    public String toString() {
        return "ImagingSatellite{resolution=" + resolution + ", photosTaken=" + photosTaken +
                ", name='" + name + "', state=" + state + ", energy=" + energy + '}';
    }
}