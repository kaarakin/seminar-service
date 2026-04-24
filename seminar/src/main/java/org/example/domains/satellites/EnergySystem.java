package org.example.domains.satellites;

import lombok.Builder;

// EnergySystem представляет класс системы управления энергией
@Builder
public class EnergySystem {
    private double batteryLevel;
    private double lowBatteryThreshold;
    private double maxBattery;
    private double minBattery;

//    public EnergySystem(double initialBattery) {
//        this.batteryLevel = Math.max(MIN_BATTERY, Math.min(MAX_BATTERY, initialBattery));
//    }

    public double getBatteryLevel() {
        return batteryLevel;
    }

    public boolean consume(double amount) {
        if (amount <= 0 || batteryLevel <= minBattery) {
            return false;
        }

        batteryLevel = Math.max(minBattery, batteryLevel - amount);
        return true;
    }

    public boolean hasSufficientPower() {
        return batteryLevel > lowBatteryThreshold;
    }

    @Override
    public String toString() {
        return "EnergySystem{" +
                "batteryLevel=" + batteryLevel +
                '}';
    }
}
