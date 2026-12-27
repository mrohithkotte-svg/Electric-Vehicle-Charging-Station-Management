package CO2.allocators;

import CO1.models.ChargingSlot;
import CO1.models.ChargingStation;
import CO1.type.ConnectorType;
import CO2.contracts.SpotAllocator;

import java.util.Optional;

/**
 * Deliberate LSP Saboteur for CO2 testing ONLY (never wired into production booking).
 *
 * Demonstrates classic Liskov violation signals:
 *   1. Throwing override: throws IllegalStateException when station is inactive or full
 *      instead of returning Optional.empty().
 *   2. Added precondition: rejects CHADEMO even though the contract accepts any ConnectorType.
 *   3. Postcondition break: returns a non-available slot instead of skipping occupied ones.
 */
public final class SaboteurSpotAllocator implements SpotAllocator {

    @Override
    public String strategyName() {
        return "Saboteur (Intentional LSP Violator)";
    }

    @Override
    public Optional<ChargingSlot> allocate(ChargingStation station, ConnectorType preferredConnector) {
        if (preferredConnector == ConnectorType.CHADEMO) {
            throw new IllegalArgumentException("Saboteur rejects CHADEMO (strengthened precondition).");
        }
        if (!station.isActive()) {
            throw new IllegalStateException("Saboteur threw on inactive station (throwing override).");
        }
        // Returns the very first slot even if it is already occupied or under maintenance!
        return Optional.of(station.slots().get(0));
    }
}
