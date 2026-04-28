package org.example.domains.satellites;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;

@Embeddable
@Getter
public class SatelliteState {

    @Column(name = "state_is_active", nullable = false)
    private boolean isActive = false;

    @Column(name = "state_status_msg", nullable = false)
    private String statusMessage = "Не активирован";

    public boolean activate(boolean hasSufficientPower) {
        if (hasSufficientPower && !isActive) {
            isActive = true;
            statusMessage = "Активен";
            return true;
        }
        statusMessage = hasSufficientPower ? "Уже активен" : "Недостаточно энергии";
        return false;
    }

    public void deactivate() {
        isActive = false;
        statusMessage = "Деактивирован";
    }

    public String getStatus() {
        return statusMessage;
    }

    @Override
    public String toString() {
        return "SatelliteState{isActive=" + isActive + ", statusMessage='" + statusMessage + "'}";
    }
}