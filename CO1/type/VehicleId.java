package CO1.type;

import CO1.conditions.Invariants;

/**
 * Typed immutable identifier for an Electric Vehicle entity.
 */
public record VehicleId(String value) {
    public VehicleId {
        value = Invariants.requireNonBlank(value, "VehicleId");
    }

    @Override
    public String toString() {
        return value;
    }
}
