package CO1.models;

import CO1.conditions.Invariants;
import CO1.type.ConnectorType;
import CO1.type.UserId;
import CO1.type.VehicleId;

import java.util.Objects;

/**
 * Domain entity representing a registered Electric Vehicle.
 *
 * Invariants:
 *   - Battery capacity (kWh) must be strictly positive (1 to 300 kWh).
 *   - Current battery percentage must stay inside [0, 100].
 *   - Efficiency (km per kWh) must be positive.
 *   - Registration number must be non-blank and uppercase.
 */
public final class Vehicle {

    private final VehicleId id;
    private final UserId ownerId;
    private final String registrationNumber;
    private final String brand;
    private final String model;
    private final double batteryCapacityKwh;
    private final double efficiencyKmPerKwh;
    private final ConnectorType preferredConnector;
    private int currentBatteryPercent;

    public Vehicle(
        VehicleId id,
        UserId ownerId,
        String registrationNumber,
        String brand,
        String model,
        double batteryCapacityKwh,
        double efficiencyKmPerKwh,
        ConnectorType preferredConnector,
        int currentBatteryPercent
    ) {
        this.id = Invariants.requireNonNull(id, "Vehicle.id");
        this.ownerId = Invariants.requireNonNull(ownerId, "Vehicle.ownerId");
        this.registrationNumber = Invariants.requireNonBlank(registrationNumber, "registrationNumber").toUpperCase();
        this.brand = Invariants.requireNonBlank(brand, "Vehicle.brand");
        this.model = Invariants.requireNonBlank(model, "Vehicle.model");
        this.batteryCapacityKwh = Invariants.requireRange(batteryCapacityKwh, 1.0, 300.0, "batteryCapacityKwh");
        this.efficiencyKmPerKwh = Invariants.requireRange(efficiencyKmPerKwh, 1.0, 20.0, "efficiencyKmPerKwh");
        this.preferredConnector = Invariants.requireNonNull(preferredConnector, "preferredConnector");
        this.currentBatteryPercent = Invariants.requireRange(currentBatteryPercent, 0, 100, "currentBatteryPercent");
    }

    public VehicleId id() {
        return id;
    }

    public UserId ownerId() {
        return ownerId;
    }

    public String registrationNumber() {
        return registrationNumber;
    }

    public String brand() {
        return brand;
    }

    public String model() {
        return model;
    }

    public double batteryCapacityKwh() {
        return batteryCapacityKwh;
    }

    public double efficiencyKmPerKwh() {
        return efficiencyKmPerKwh;
    }

    public ConnectorType preferredConnector() {
        return preferredConnector;
    }

    public int currentBatteryPercent() {
        return currentBatteryPercent;
    }

    /** Tell, don't ask: updates charge level while preserving the [0, 100] invariant. */
    public void updateBatteryLevel(int newPercent) {
        this.currentBatteryPercent = Invariants.requireRange(newPercent, 0, 100, "newBatteryPercent");
    }

    public double estimatedCurrentRangeKm() {
        double remainingKwh = batteryCapacityKwh * (currentBatteryPercent / 100.0);
        return remainingKwh * efficiencyKmPerKwh;
    }

    public Vehicle snapshot() {
        return new Vehicle(
            id,
            ownerId,
            registrationNumber,
            brand,
            model,
            batteryCapacityKwh,
            efficiencyKmPerKwh,
            preferredConnector,
            currentBatteryPercent
        );
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Vehicle other)) {
            return false;
        }
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
