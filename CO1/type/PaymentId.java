package CO1.type;

import CO1.conditions.Invariants;

/**
 * Typed immutable identifier for a Payment entity.
 */
public record PaymentId(String value) {
    public PaymentId {
        value = Invariants.requireNonBlank(value, "PaymentId");
    }

    @Override
    public String toString() {
        return value;
    }
}
