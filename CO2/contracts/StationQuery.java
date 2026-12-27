package CO2.contracts;

import CO1.models.ChargingStation;
import CO1.type.StationId;

import java.util.List;
import java.util.Optional;

/**
 * Segregated read-only role interface for station lookup.
 * Argued as a testing principle: consumers needing only reads do not have to mock writes.
 */
public interface StationQuery {

    List<ChargingStation> listStations();

    Optional<ChargingStation> findStationById(StationId id);
}
