package CO1.conditions;

/**
 * Documents CO1 compile-time safety rules and language-annex lessons.
 *
 * Expressions that MUST FAIL TO COMPILE (the real type-level test suite):
 *   1. BookingId id = new SpotId("S-01");
 *      Reason: Typed IDs prevent silently swapping identifiers of different concepts.
 *   2. UserId u = new VehicleId("V-01");
 *      Reason: Distinct record types catch mix-ups at compile time instead of runtime.
 *   3. Money sum = Money.inr(1000) + Money.inr(500);
 *      Reason: Money is a currency-aware value object, not a raw primitive number.
 *   4. station.slots().add(extraSlot);
 *      (Compiles for List, fails at runtime with UnsupportedOperationException because
 *      ChargingStation exposes an unmodifiable defensive copy.)
 *   5. switch on ChargingStatus without handling all permitted subtypes.
 *      Reason: Sealed hierarchies close the state space so illegal states cannot sneak in.
 *
 * Language Annex Notes (C.4 and C.5):
 *   - Nested classes: prefer static nested classes by default so they do not hold
 *     an implicit reference to the enclosing instance (avoiding the inner-class memory leak).
 *   - Unboxing NullPointerException: never unbox a nullable Integer/Long/Double directly
 *     into a primitive without checking for null first.
 *   - C++ comparison: value semantics and RAII enforce ownership at scope exit.
 *   - Python comparison: dynamic typing permits invalid shapes at runtime unless guarded
 *     explicitly, whereas Java records and sealed types push checks to compile time.
 */
public final class IllegalStateExamples {

    private IllegalStateExamples() {
        // Documentation and helper container only.
    }

    public static String[] compileTimeSafetyNotes() {
        return new String[] {
            "Swapping SpotId for BookingId fails to compile (incompatible record types).",
            "Swapping VehicleId for UserId fails to compile (distinct typed identifiers).",
            "Adding Money with '+' fails to compile (use Money.plus with currency check).",
            "Subclassing ChargingStatus outside its permits list fails to compile (sealed).",
            "Calling new ChargingStation(...) without passing invariants fails immediately."
        };
    }

    /**
     * Static nested class (no hidden reference to outer class — avoids inner-class leak).
     */
    public static final class SafeValueHolder {
        private final String label;

        public SafeValueHolder(String label) {
            this.label = Invariants.requireNonBlank(label, "label");
        }

        public String label() {
            return label;
        }
    }

    /**
     * Demonstrates safe handling of boxed Integer values to prevent unboxing NPE.
     */
    public static int safeUnboxOrDefault(Integer boxed, int fallback) {
        if (boxed == null) {
            return fallback;
        }
        return boxed.intValue();
    }
}
