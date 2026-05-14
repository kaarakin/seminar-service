package org.example.domains.satellites;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.constants.EnergySystemConstants;

@Entity
@Table(name = "satellite")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "satellite_type", discriminatorType = DiscriminatorType.STRING)
@Getter
@NoArgsConstructor
public abstract class Satellite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    protected String name;

    @Embedded
    protected SatelliteState state = new SatelliteState();

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "energy_system_id", unique = true)
    protected EnergySystem energy;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "constellation_id")
    protected SatelliteConstellation constellation;

    @Setter
    @Column(name = "temp_internal")
    protected Double tempInternal;

    @Setter
    @Column(name = "temp_external")
    protected Double tempExternal;

    public Satellite(String name, double batteryLevel) {
        this.name = name;
        this.energy = EnergySystem.builder()
                .batteryLevel(batteryLevel)
                .lowBatteryThreshold(EnergySystemConstants.LOW_BATTERY_THRESHOLD)
                .maxBattery(EnergySystemConstants.MAX_BATTERY)
                .minBattery(EnergySystemConstants.MIN_BATTERY)
                .build();
        this.state = new SatelliteState();
        System.out.println("Создан спутник: " + name + " (заряд " + (int)(batteryLevel * 100) + "%)");
    }

    public EnergySystem getEnergy() { return energy; }
    public SatelliteState getState() { return state; }

    public boolean activate() {
        if (state.activate(energy.hasSufficientPower())) {
            System.out.println("✅ " + name + ": Активация успешна");
            return true;
        }
        System.out.println("❌ " + name + ": Ошибка активации");
        return false;
    }

    public void deactivate() {
        if (state.isActive()) {
            state.deactivate();
            System.out.println("❌ " + name + ": Деактивирован");
        }
    }

    public abstract void performMission();
}