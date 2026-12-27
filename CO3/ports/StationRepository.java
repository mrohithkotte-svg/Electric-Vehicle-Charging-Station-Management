package CO3.ports;

import CO1.models.ChargingStation;
import CO1.type.StationId;

import java.util.List;
import java.util.Optional;

/**
 * Domain port for ChargingStation aggregate persistence.
 */
public interface StationRepository {
    void save(ChargingStation station);
    Optional<ChargingStation> findById(StationId id);
    List<ChargingStation> findAll();
}
