package CO1.type;

import CO1.conditions.Invariants;

/**
 * Typed immutable identifier for a completed ChargingSession entity.
 */
public record SessionId(String value) {
    public SessionId {
        value = Invariants.requireNonBlank(value, "SessionId");
    }

    @Override
    public String toString() {
        return value;
    }
}
