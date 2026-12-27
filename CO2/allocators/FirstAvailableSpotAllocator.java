package CO2.allocators;

import CO1.models.ChargingSlot;
import CO1.models.ChargingStation;
import CO1.type.ConnectorType;
import CO2.contracts.ContractAssertions;
import CO2.contracts.SpotAllocator;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Valid SpotAllocator #1:
 * Picks the lowest-numbered available slot matching preferredConnector; if none match,
 * falls back to the lowest-numbered available slot at the station.
 */
public final class FirstAvailableSpotAllocator implements SpotAllocator {

    @Override
    public String strategyName() {
        return "First Available";
    }

    @Override
    public Optional<ChargingSlot> allocate(ChargingStation station, ConnectorType preferredConnector) {
        ContractAssertions.requirePreconditionNotNull(station, "station");
        ContractAssertions.requirePreconditionNotNull(preferredConnector, "preferredConnector");

        if (!station.isActive()) {
            return Optional.empty();
        }

        List<ChargingSlot> sorted = station.slots().stream()
            .filter(ChargingSlot::isAvailable)
            .sorted(Comparator.comparingInt(ChargingSlot::slotNumber))
            .toList();

        for (ChargingSlot slot : sorted) {
            if (slot.connectorType() == preferredConnector) {
                return Optional.of(slot);
            }
        }
        if (sorted.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(sorted.get(0));
    }
}
