package CO3.patterns;

import CO1.type.Money;
import CO3.ports.TariffStrategy;

/**
 * CO3 Strategy pattern implemented using clean lambdas (single-axis binding at runtime).
 * All calculations stay in integer paise via Money methods.
 */
public final class TariffStrategies {

    private TariffStrategies() {
    }

    public static TariffStrategy standard() {
        return (rate, hours) -> rate.times(hours);
    }

    public static TariffStrategy peakHour() {
        // 1.25x peak demand multiplier (12500 basis points).
        return (rate, hours) -> rate.times(hours).multiplyBasisPoints(12500L);
    }

    public static TariffStrategy nightSaver() {
        // 0.80x off-peak night discount (8000 basis points).
        return (rate, hours) -> rate.times(hours).multiplyBasisPoints(8000L);
    }

    public static TariffStrategy ecoMember() {
        // 0.90x eco subscriber discount (9000 basis points).
        return (rate, hours) -> rate.times(hours).multiplyBasisPoints(9000L);
    }

    public static TariffStrategy byLabel(String label) {
        String key = label.trim().toUpperCase();
        if (key.equals("PEAK")) {
            return peakHour();
        }
        if (key.equals("NIGHT")) {
            return nightSaver();
        }
        if (key.equals("ECO")) {
            return ecoMember();
        }
        return standard();
    }

    public static Money applyWithFlatFee(TariffStrategy strategy, Money rate, int hours, Money flatFee) {
        return strategy.calculate(rate, hours).plus(flatFee);
    }
}
