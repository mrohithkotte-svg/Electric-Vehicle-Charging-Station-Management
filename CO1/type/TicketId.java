package CO1.type;

import CO1.conditions.Invariants;

/**
 * Typed immutable identifier for a charging Ticket issued upon booking confirmation.
 */
public record TicketId(String value) {
    public TicketId {
        value = Invariants.requireNonBlank(value, "TicketId");
    }

    @Override
    public String toString() {
        return value;
    }
}
