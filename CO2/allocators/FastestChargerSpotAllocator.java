package CO2.allocators;

import CO1.models.ChargingSlot;
import CO1.models.ChargingStation;
import CO1.type.ConnectorType;
import CO2.contracts.ContractAssertions;
import CO2.contracts.SpotAllocator;

import java.util.Comparator;
import java.util.Optional;

/**
 * Valid SpotAllocator #2:
 * Picks the highest-kW available slot (prefers matching connector on equal power,
 * then lowest slot number for deterministic tie-breaking).
 */
public final class FastestChargerSpotAllocator implements SpotAllocator {

    @Override
    public String strategyName() {
        return "Fastest Charger (Max kW)";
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
            .sorted(
                Comparator.comparingInt(ChargingSlot::powerKw).reversed()
                    .thenComparingInt(slot -> connectorPriority(slot.connectorType(), preferredConnector))
                    .thenComparingInt(ChargingSlot::slotNumber)
            )
            .findFirst();
    }

    private int connectorPriority(ConnectorType actual, ConnectorType preferred) {
        if (actual == preferred) {
            return 0;
        }
        return 1;
    }
}
