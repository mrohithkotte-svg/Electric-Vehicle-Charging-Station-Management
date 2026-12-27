package CO3.patterns;

import CO1.type.Money;
import CO3.ports.TariffStrategy;

/**
 * Decorator pattern demonstrating that layer order is OBSERVABLE.
 * Applying a flat service fee BEFORE a percentage discount produces a different
 * paise total than applying the discount BEFORE the flat fee.
 */
public final class TariffDecorators {

    private TariffDecorators() {
    }

    public static TariffStrategy withFlatServiceFee(TariffStrategy base, Money fee) {
        return (rate, hours) -> base.calculate(rate, hours).plus(fee);
    }

    public static TariffStrategy withDiscountBasisPoints(TariffStrategy base, long factorBasisPoints) {
        return (rate, hours) -> base.calculate(rate, hours).multiplyBasisPoints(factorBasisPoints);
    }

    public static TariffStrategy withGst18Percent(TariffStrategy base) {
        return (rate, hours) -> base.calculate(rate, hours).multiplyBasisPoints(11800L);
    }
}
