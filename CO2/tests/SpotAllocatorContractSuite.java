package CO2.tests;

import CO1.models.ChargingSlot;
import CO1.models.ChargingStation;
import CO1.type.BookingId;
import CO1.type.ChargingStatus;
import CO1.type.ConnectorType;
import CO1.type.Money;
import CO1.type.SpotId;
import CO1.type.StationId;
import CO2.contracts.SpotAllocator;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ONE shared contract test suite that judges EVERY SpotAllocator implementation
 * identically from the caller's perspective.
 *
 * All three real implementations MUST pass every clause.
 * SaboteurSpotAllocator MUST be caught and flagged as violating LSP.
 */
public final class SpotAllocatorContractSuite {

    public record SuiteResult(String allocatorName, boolean passed, List<String> details) {
    }

    public SuiteResult verify(SpotAllocator allocator) {
        List<String> failures = new ArrayList<>();

        checkAvailableAllocation(allocator, failures);
        checkNeverReturnsOccupiedSlot(allocator, failures);
        checkInactiveStationReturnsEmpty(allocator, failures);
        checkFullStationReturnsEmpty(allocator, failures);
        checkAcceptsAllConnectors(allocator, failures);
        checkDoesNotMutateStation(allocator, failures);
        checkDeterministicResult(allocator, failures);

        boolean passed = failures.isEmpty();
        return new SuiteResult(allocator.strategyName(), passed, failures);
    }

    private void checkAvailableAllocation(SpotAllocator allocator, List<String> failures) {
        ChargingStation station = sampleActiveStation();
        try {
            Optional<ChargingSlot> result = allocator.allocate(station, ConnectorType.CCS2_DC);
            if (result == null) {
                failures.add("POSTCONDITION: returned null instead of Optional.");
                return;
            }
            if (result.isEmpty()) {
                failures.add("POSTCONDITION: returned empty even though active station has free slots.");
                return;
            }
            ChargingSlot chosen = result.get();
            if (!chosen.stationId().equals(station.id())) {
                failures.add("POSTCONDITION: returned slot from wrong station.");
            }
            if (!chosen.isAvailable()) {
                failures.add("POSTCONDITION: returned non-available slot " + chosen.spotId());
            }
        } catch (RuntimeException ex) {
            failures.add("THROWING OVERRIDE on active station: " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }

    private void checkNeverReturnsOccupiedSlot(SpotAllocator allocator, List<String> failures) {
        StationId id = new StationId("TST-OCC");
        List<ChargingSlot> slots = List.of(
            new ChargingSlot(new SpotId("TST-O1"), id, 1, ConnectorType.TYPE2_AC, 11, new ChargingStatus.Occupied(new BookingId("B-OLD"))),
            new ChargingSlot(new SpotId("TST-O2"), id, 2, ConnectorType.CCS2_DC, 60, new ChargingStatus.Available())
        );
        ChargingStation station = new ChargingStation(id, "Occ Test", "Test", Money.fromRupees(90), true, slots);
        try {
            Optional<ChargingSlot> result = allocator.allocate(station, ConnectorType.TYPE2_AC);
            if (result.isPresent() && !result.get().isAvailable()) {
                failures.add("POSTCONDITION: returned occupied slot " + result.get().spotId() + " when free slot existed.");
            }
        } catch (RuntimeException ex) {
            failures.add("THROWING OVERRIDE on mixed station: " + ex.getMessage());
        }
    }

    private void checkInactiveStationReturnsEmpty(SpotAllocator allocator, List<String> failures) {
        ChargingStation inactive = new ChargingStation(
            new StationId("TST-OFF"),
            "Closed Station",
            "Test",
            Money.fromRupees(70),
            false,
            List.of(new ChargingSlot(new SpotId("TST-F1"), new StationId("TST-OFF"), 1, ConnectorType.TYPE2_AC, 7, new ChargingStatus.Available()))
        );
        try {
            Optional<ChargingSlot> result = allocator.allocate(inactive, ConnectorType.TYPE2_AC);
            if (result == null || result.isPresent()) {
                failures.add("POSTCONDITION: inactive station must return Optional.empty().");
            }
        } catch (RuntimeException ex) {
            failures.add("LSP VIOLATION (throwing override on inactive station): " + ex.getClass().getSimpleName());
        }
    }

    private void checkFullStationReturnsEmpty(SpotAllocator allocator, List<String> failures) {
        StationId id = new StationId("TST-FULL");
        ChargingStation full = new ChargingStation(
            id,
            "Full Station",
            "Test",
            Money.fromRupees(70),
            true,
            List.of(new ChargingSlot(new SpotId("TST-L1"), id, 1, ConnectorType.TYPE2_AC, 11, new ChargingStatus.Occupied(new BookingId("B-99"))))
        );
        try {
            Optional<ChargingSlot> result = allocator.allocate(full, ConnectorType.TYPE2_AC);
            if (result == null || result.isPresent()) {
                failures.add("POSTCONDITION: full station must return Optional.empty().");
            }
        } catch (RuntimeException ex) {
            failures.add("LSP VIOLATION (throwing override on full station): " + ex.getClass().getSimpleName());
        }
    }

    private void checkAcceptsAllConnectors(SpotAllocator allocator, List<String> failures) {
        ChargingStation station = sampleActiveStation();
        for (ConnectorType connector : ConnectorType.values()) {
            try {
                allocator.allocate(station, connector);
            } catch (RuntimeException ex) {
                failures.add("LSP VIOLATION (added precondition rejecting " + connector + "): " + ex.getMessage());
            }
        }
    }

    private void checkDoesNotMutateStation(SpotAllocator allocator, List<String> failures) {
        ChargingStation station = sampleActiveStation();
        int before = station.availableSlots();
        try {
            allocator.allocate(station, ConnectorType.CCS2_DC);
        } catch (RuntimeException ex) {
            return;
        }
        int after = station.availableSlots();
        if (before != after) {
            failures.add("INVARIANT: allocator mutated station availability (" + before + " -> " + after + ").");
        }
    }

    private void checkDeterministicResult(SpotAllocator allocator, List<String> failures) {
        ChargingStation station = sampleActiveStation();
        try {
            Optional<ChargingSlot> first = allocator.allocate(station, ConnectorType.TYPE2_AC);
            Optional<ChargingSlot> second = allocator.allocate(station, ConnectorType.TYPE2_AC);
            if (!first.equals(second)) {
                failures.add("POSTCONDITION: non-deterministic allocation across identical calls.");
            }
        } catch (RuntimeException ex) {
            // Already caught by earlier tests.
        }
    }

    private ChargingStation sampleActiveStation() {
        StationId id = new StationId("TST-ACT");
        List<ChargingSlot> slots = List.of(
            new ChargingSlot(new SpotId("TST-S1"), id, 1, ConnectorType.TYPE2_AC, 11, new ChargingStatus.Available()),
            new ChargingSlot(new SpotId("TST-S2"), id, 2, ConnectorType.CCS2_DC, 60, new ChargingStatus.Available()),
            new ChargingSlot(new SpotId("TST-S3"), id, 3, ConnectorType.CCS2_DC, 120, new ChargingStatus.Available())
        );
        return new ChargingStation(id, "Suite Station", "Contract Lab", Money.fromRupees(80), true, slots);
    }
}
