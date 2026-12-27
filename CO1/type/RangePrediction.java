package CO1.type;

import CO1.conditions.Invariants;

/**
 * Immutable value object storing the post-session driving range prediction.
 */
public record RangePrediction(
    int batteryPercentAfter,
    double estimatedRangeKm,
    double efficiencyKmPerKwh,
    String recommendation
) {
    public RangePrediction {
        batteryPercentAfter = Invariants.requireRange(batteryPercentAfter, 0, 100, "batteryPercentAfter");
        estimatedRangeKm = Invariants.requireNonNegative(estimatedRangeKm, "estimatedRangeKm");
        efficiencyKmPerKwh = Invariants.requirePositive(efficiencyKmPerKwh, "efficiencyKmPerKwh");
        recommendation = Invariants.requireNonBlank(recommendation, "recommendation");
    }
}
