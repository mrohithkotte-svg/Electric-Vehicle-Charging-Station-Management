package CO1.type;

import CO1.conditions.Invariants;

/**
 * Typed immutable identifier for a ChargingStation aggregate.
 */
public record StationId(String value) {
    public StationId {
        value = Invariants.requireNonBlank(value, "StationId");
    }

    @Override
    public String toString() {
        return value;
    }
}
