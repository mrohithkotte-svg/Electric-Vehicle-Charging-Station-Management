package CO1.type;

import CO1.conditions.Invariants;

/**
 * Immutable value object capturing energy delivered during one charging session.
 */
public record EnergyReading(double kwhDelivered, int durationMinutes, int peakPowerKw) {
    public EnergyReading {
        kwhDelivered = Invariants.requireNonNegative(kwhDelivered, "kwhDelivered");
        durationMinutes = Invariants.requirePositive(durationMinutes, "durationMinutes");
        peakPowerKw = Invariants.requirePositive(peakPowerKw, "peakPowerKw");
    }
}
