package CO3.ports;

import CO1.models.Vehicle;
import CO1.type.UserId;
import CO1.type.VehicleId;

import java.util.List;
import java.util.Optional;

/**
 * Domain port for Electric Vehicle persistence.
 */
public interface VehicleRepository {
    void save(Vehicle vehicle);
    Optional<Vehicle> findById(VehicleId id);
    List<Vehicle> findByOwner(UserId ownerId);
    List<Vehicle> findAll();
}
