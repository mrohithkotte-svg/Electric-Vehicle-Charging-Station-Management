package CO1.type;

import CO1.conditions.Invariants;

/**
 * Typed immutable identifier for a ChargingSlot (spot).
 * Cannot be passed where a BookingId or TicketId is required.
 */
public record SpotId(String value) {
    public SpotId {
        value = Invariants.requireNonBlank(value, "SpotId");
    }

    @Override
    public String toString() {
        return value;
    }
}
