package CO2.allocators;

import CO1.models.ChargingSlot;
import CO1.models.ChargingStation;
import CO1.type.ConnectorType;
import CO2.contracts.ContractAssertions;
import CO2.contracts.SpotAllocator;

import java.util.Comparator;
import java.util.Optional;

/**
 * Valid SpotAllocator #3:
 * Picks the gentlest / lowest-power available slot (minimizes demand load / cost),
 * preferring matching connector and lowest slot number on ties.
 */
public final class LowestLoadSpotAllocator implements SpotAllocator {

    @Override
    public String strategyName() {
        return "Lowest Load (Eco)";
    }

    @Override
    public Optional<ChargingSlot> allocate(ChargingStation station, ConnectorType preferredConnector) {
        ContractAssertions.requirePreconditionNotNull(station, "station");
        ContractAssertions.requirePreconditionNotNull(preferredConnector, "preferredConnector");

        if (!station.isActive()) {
            return Optional.empty();
        }

        return station.slots().stream()
            .filter(ChargingSlot::isAvailable)
            .min(
                Comparator.comparingInt((ChargingSlot slot) -> connectorPriority(slot.connectorType(), preferredConnector))
                    .thenComparingInt(ChargingSlot::powerKw)
                    .thenComparingInt(ChargingSlot::slotNumber)
            );
    }

    private int connectorPriority(ConnectorType actual, ConnectorType preferred) {
        if (actual == preferred) {
            return 0;
        }
        return 1;
    }
}
