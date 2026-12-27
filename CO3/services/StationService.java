package CO3.services;

import CO1.conditions.DomainException;
import CO1.conditions.Invariants;
import CO1.models.ChargingSlot;
import CO1.models.ChargingStation;
import CO1.type.ConnectorType;
import CO1.type.Money;
import CO1.type.SpotId;
import CO1.type.StationId;
import CO2.contracts.StationQuery;
import CO3.patterns.ConnectorFactory;
import CO3.patterns.StationBuilder;
import CO3.ports.StationRepository;

import java.util.List;
import java.util.Optional;

/**
 * Service managing Charging Stations and individual Charging Slots.
 * Implements the segregated CO2 StationQuery read-only contract.
 */
public final class StationService implements StationQuery {

    private final StationRepository stationRepository;

    public StationService(StationRepository stationRepository) {
        this.stationRepository = Invariants.requireNonNull(stationRepository, "stationRepository");
    }

    @Override
    public List<ChargingStation> listStations() {
        return stationRepository.findAll();
    }

    @Override
    public Optional<ChargingStation> findStationById(StationId id) {
        return stationRepository.findById(id);
    }

    public ChargingStation addStation(
        String name,
        String location,
        Money ratePerHour,
        int acSlots,
        int dcFastSlots
    ) {
        Invariants.check(acSlots + dcFastSlots > 0, "Station must have at least one slot.");
        StationId id = generateStationId(stationRepository.findAll().size() + 1);
        StationBuilder builder = new StationBuilder()
            .id(id)
            .name(name)
            .location(location)
            .ratePerHour(ratePerHour)
            .active(true);

        for (int i = 0; i < acSlots; i++) {
            builder.addAcSlot();
        }
        for (int i = 0; i < dcFastSlots; i++) {
            builder.addDcFastSlot();
        }
        ChargingStation station = builder.build();
        stationRepository.save(station);
        return station;
    }

    public void updateTariff(StationId stationId, Money newRatePerHour) {
        ChargingStation station = requireStation(stationId);
        station.updateRatePerHour(newRatePerHour);
        stationRepository.save(station);
    }

    public void setStationActive(StationId stationId, boolean active) {
        ChargingStation station = requireStation(stationId);
        station.setActive(active);
        stationRepository.save(station);
    }

    public ChargingSlot addSlotToStation(StationId stationId, ConnectorType connector, int powerKw) {
        ChargingStation station = requireStation(stationId);
        int nextNumber = station.totalSlots() + 1;
        ChargingSlot slot = ConnectorFactory.createSlot(stationId, nextNumber, connector, powerKw);
        station.addSlot(slot);
        stationRepository.save(station);
        return slot;
    }

    public void setSlotMaintenance(StationId stationId, SpotId spotId, String reason) {
        ChargingStation station = requireStation(stationId);
        station.markSlotMaintenance(spotId, reason);
        stationRepository.save(station);
    }

    public void releaseSlot(StationId stationId, SpotId spotId) {
        ChargingStation station = requireStation(stationId);
        station.releaseSlot(spotId);
        stationRepository.save(station);
    }

    public void saveStation(ChargingStation station) {
        stationRepository.save(station);
    }

    public ChargingStation requireStation(StationId stationId) {
        return stationRepository.findById(stationId)
            .orElseThrow(() -> new DomainException("Station not found: " + stationId));
    }

    private StationId generateStationId(int startSeq) {
        int seq = startSeq;
        while (stationRepository.findById(new StationId(String.format("ST-%02d", seq))).isPresent()) {
            seq = seq + 1;
        }
        return new StationId(String.format("ST-%02d", seq));
    }
}
