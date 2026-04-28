package org.example.domains.satellites;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "energy_system")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnergySystem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "battery_level", nullable = false)
    private double batteryLevel;

    @Column(name = "low_battery_threshold", nullable = false)
    private double lowBatteryThreshold;

    @Column(name = "max_battery", nullable = false)
    private double maxBattery;

    @Column(name = "min_battery", nullable = false)
    private double minBattery;

    public boolean consume(double amount) {
        if (amount <= 0 || batteryLevel <= minBattery) return false;
        batteryLevel = Math.max(minBattery, batteryLevel - amount);
        return true;
    }

    public boolean hasSufficientPower() {
        return batteryLevel > lowBatteryThreshold;
    }

    @Override
    public String toString() {
        return "EnergySystem{batteryLevel=" + batteryLevel + '}';
    }
}