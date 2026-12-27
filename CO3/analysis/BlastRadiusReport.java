package CO3.analysis;

import CO1.type.Money;
import CO3.patterns.BookingStateMachine;
import CO3.patterns.TariffDecorators;
import CO3.patterns.TariffStrategies;
import CO3.ports.TariffStrategy;

import java.util.ArrayList;
import java.util.List;

/**
 * Generates the CO3 cost-of-change report:
 *   - Blast radius summary (predicting files touched per change axis)
 *   - Decorator observable layer-order proof
 *   - Honest state machine transition table (replacing fragile boolean flags)
 */
public final class BlastRadiusReport {

    public List<String> generate() {
        List<String> lines = new ArrayList<>();
        lines.add("[CO3] Blast Radius & Change-Axis Justification:");
        lines.add("      Change storage CSV -> SQLite  : touches ONLY data/ (0 CO1/CO2/CO3 domain edits).");
        lines.add("      Add new SpotAllocator rule    : add 1 class in CO2/allocators + pass 1 suite.");
        lines.add("      Add new Tariff strategy       : add 1 lambda in CO3/patterns/TariffStrategies.");
        lines.add("      Add new ConnectorType         : edit 1 enum + Factory (compiler checks switches).");

        lines.add("[CO3] Decorator Layer-Order Proof (INR 100/hr x 2 hrs = INR 200.00):");
        Money rate = Money.fromRupees(100);
        Money flatFee = Money.fromRupees(20);
        TariffStrategy base = TariffStrategies.standard();
        TariffStrategy feeThenDiscount = TariffDecorators.withDiscountBasisPoints(
            TariffDecorators.withFlatServiceFee(base, flatFee), 9000L
        );
        TariffStrategy discountThenFee = TariffDecorators.withFlatServiceFee(
            TariffDecorators.withDiscountBasisPoints(base, 9000L), flatFee
        );
        lines.add("      (Base + Fee 20) x 0.90 = " + feeThenDiscount.calculate(rate, 2).format());
        lines.add("      (Base x 0.90) + Fee 20 = " + discountThenFee.calculate(rate, 2).format());

        lines.add("[CO3] Honest Booking State Machine Transition Table:");
        lines.add("      " + BookingStateMachine.describeTable());
        return lines;
    }
}
