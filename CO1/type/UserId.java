package CO1.type;

import CO1.conditions.Invariants;

/**
 * Typed immutable identifier for a User entity.
 * Value semantics: equality and hashCode depend strictly on the validated ID string.
 */
public record UserId(String value) {
    public UserId {
        value = Invariants.requireNonBlank(value, "UserId");
    }

    @Override
    public String toString() {
        return value;
    }
}
