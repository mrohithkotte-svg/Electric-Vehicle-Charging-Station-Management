package CO2.tests;

import CO2.allocators.FastestChargerSpotAllocator;
import CO2.allocators.FirstAvailableSpotAllocator;
import CO2.allocators.LowestLoadSpotAllocator;
import CO2.allocators.SaboteurSpotAllocator;
import CO2.contracts.SpotAllocator;
import CO2.tests.SpotAllocatorContractSuite.SuiteResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Runs the CO2 shared contract test suite and shows real JDK contract violation
 * messages with clause and fault attribution (caller vs implementer).
 */
public final class ContractDemoService {

    public List<String> runAllContractChecks() {
        List<String> lines = new ArrayList<>();
        SpotAllocatorContractSuite suite = new SpotAllocatorContractSuite();

        List<SpotAllocator> implementations = List.of(
            new FirstAvailableSpotAllocator(),
            new FastestChargerSpotAllocator(),
            new LowestLoadSpotAllocator(),
            new SaboteurSpotAllocator()
        );

        lines.add("[CO2] Shared SpotAllocator Contract Suite (3 valid + 1 saboteur):");
        for (SpotAllocator allocator : implementations) {
            SuiteResult result = suite.verify(allocator);
            String verdict = "PASS";
            if (!result.passed()) {
                verdict = "FAIL (CAUGHT)";
            }
            lines.add(String.format("      %-36s -> %s", result.allocatorName(), verdict));
            for (String detail : result.details()) {
                lines.add("          * " + detail);
            }
        }

        lines.add("[CO2] Real JDK Contract Violation Attribution:");
        lines.add("      " + demoUnmodifiableListViolation());
        lines.add("      " + demoIndexOutOfBoundsViolation());
        lines.add("      " + demoNullPointerViolation());
        return lines;
    }

    private String demoUnmodifiableListViolation() {
        List<String> readOnly = Collections.unmodifiableList(List.of("S1"));
        try {
            readOnly.add("S2");
            return "Unexpected pass";
        } catch (UnsupportedOperationException ex) {
            return "CALLER broke mutability clause -> UnsupportedOperationException on List.add";
        }
    }

    private String demoIndexOutOfBoundsViolation() {
        List<String> items = List.of("S1");
        try {
            items.get(5);
            return "Unexpected pass";
        } catch (IndexOutOfBoundsException ex) {
            return "CALLER broke bounds precondition (0 <= i < size) -> " + ex.getClass().getSimpleName();
        }
    }

    private String demoNullPointerViolation() {
        try {
            List.of((String) null);
            return "Unexpected pass";
        } catch (NullPointerException ex) {
            return "CALLER broke non-null precondition -> NullPointerException in List.of";
        }
    }
}
