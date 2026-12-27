package CO1.type;

import CO1.conditions.Invariants;

/**
 * Typed immutable identifier for a Booking entity.
 */
public record BookingId(String value) {
    public BookingId {
        value = Invariants.requireNonBlank(value, "BookingId");
    }

    @Override
    public String toString() {
        return value;
    }
}
