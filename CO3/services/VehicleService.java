package CO3.services;

import CO1.conditions.DomainException;
import CO1.conditions.Invariants;
import CO1.models.Vehicle;
import CO1.type.ConnectorType;
import CO1.type.UserId;
import CO1.type.VehicleId;
import CO3.ports.VehicleRepository;

import java.util.List;
import java.util.Optional;

/**
 * Application service for registering and listing customer Electric Vehicles.
 */
public final class VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = Invariants.requireNonNull(vehicleRepository, "vehicleRepository");
    }

    public Vehicle registerVehicle(
        UserId ownerId,
        String registrationNumber,
        String brand,
        String model,
        double batteryCapacityKwh,
        double efficiencyKmPerKwh,
        ConnectorType connectorType,
        int currentBatteryPercent
    ) {
        Invariants.requireNonNull(ownerId, "ownerId");
        String cleanReg = Invariants.requireNonBlank(registrationNumber, "registrationNumber").toUpperCase();
        for (Vehicle existing : vehicleRepository.findAll()) {
            if (existing.registrationNumber().equals(cleanReg)) {
                throw new DomainException("Vehicle with registration " + cleanReg + " is already registered.");
            }
        }
        VehicleId nextId = generateVehicleId(vehicleRepository.findAll().size() + 1);
        Vehicle vehicle = new Vehicle(
            nextId,
            ownerId,
            cleanReg,
            brand,
            model,
            batteryCapacityKwh,
            efficiencyKmPerKwh,
            connectorType,
            currentBatteryPercent
        );
        vehicleRepository.save(vehicle);
        return vehicle;
    }

    public List<Vehicle> getVehiclesForOwner(UserId ownerId) {
        return vehicleRepository.findByOwner(ownerId);
    }

    public Optional<Vehicle> findById(VehicleId id) {
        return vehicleRepository.findById(id);
    }

    public List<Vehicle> listAllVehicles() {
        return vehicleRepository.findAll();
    }

    public void updateBattery(Vehicle vehicle, int newPercent) {
        Invariants.requireNonNull(vehicle, "vehicle");
        vehicle.updateBatteryLevel(newPercent);
        vehicleRepository.save(vehicle);
    }

    private VehicleId generateVehicleId(int startSeq) {
        int seq = startSeq;
        while (vehicleRepository.findById(new VehicleId(String.format("EV-%03d", seq))).isPresent()) {
            seq = seq + 1;
        }
        return new VehicleId(String.format("EV-%03d", seq));
    }
}
