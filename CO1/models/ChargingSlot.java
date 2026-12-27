package CO1.models;

import CO1.conditions.DomainException;
import CO1.conditions.Invariants;
import CO1.type.BookingId;
import CO1.type.ChargingStatus;
import CO1.type.ConnectorType;
import CO1.type.SpotId;
import CO1.type.StationId;

import java.util.Objects;

/**
 * Domain entity representing an individual charging slot (spot) at a station.
 *
 * Uses the sealed ChargingStatus type so illegal status combinations cannot exist.
 * All state changes go through named domain methods (tell, don't ask).
 */
public final class ChargingSlot {

    private final SpotId spotId;
    private final StationId stationId;
    private final int slotNumber;
    private final ConnectorType connectorType;
    private final int powerKw;
    private ChargingStatus status;

    public ChargingSlot(
        SpotId spotId,
        StationId stationId,
        int slotNumber,
        ConnectorType connectorType,
        int powerKw,
        ChargingStatus status
    ) {
        this.spotId = Invariants.requireNonNull(spotId, "ChargingSlot.spotId");
        this.stationId = Invariants.requireNonNull(stationId, "ChargingSlot.stationId");
        this.slotNumber = Invariants.requirePositive(slotNumber, "ChargingSlot.slotNumber");
        this.connectorType = Invariants.requireNonNull(connectorType, "ChargingSlot.connectorType");
        this.powerKw = Invariants.requireRange(powerKw, 3, connectorType.maxPowerKw(), "ChargingSlot.powerKw");
        this.status = Invariants.requireNonNull(status, "ChargingSlot.status");
    }

    public SpotId spotId() {
        return spotId;
    }

    public StationId stationId() {
        return stationId;
    }

    public int slotNumber() {
        return slotNumber;
    }

    public ConnectorType connectorType() {
        return connectorType;
    }

    public int powerKw() {
        return powerKw;
    }

    public ChargingStatus status() {
        return status;
    }

    public boolean isAvailable() {
        return status.isBookable();
    }

    public void reserve(BookingId bookingId) {
        Invariants.requireNonNull(bookingId, "bookingId");
        if (!status.isBookable()) {
            throw new DomainException(
                "Slot " + spotId + " cannot be reserved while " + status.describe()
            );
        }
        this.status = new ChargingStatus.Reserved(bookingId);
    }

    public void occupy(BookingId bookingId) {
        Invariants.requireNonNull(bookingId, "bookingId");
        if (status instanceof ChargingStatus.UnderMaintenance) {
            throw new DomainException(
                "Slot " + spotId + " cannot be occupied while under maintenance."
            );
        }
        this.status = new ChargingStatus.Occupied(bookingId);
    }

    public void release() {
        this.status = new ChargingStatus.Available();
    }

    public void markMaintenance(String reason) {
        String cleanReason = Invariants.requireNonBlank(reason, "maintenance reason");
        if (status instanceof ChargingStatus.Occupied) {
            throw new DomainException(
                "Slot " + spotId + " is currently occupied and cannot enter maintenance."
            );
        }
        this.status = new ChargingStatus.UnderMaintenance(cleanReason);
    }

    /** Returns a defensive copy so callers cannot mutate station internals by aliasing. */
    public ChargingSlot snapshot() {
        return new ChargingSlot(spotId, stationId, slotNumber, connectorType, powerKw, status);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ChargingSlot other)) {
            return false;
        }
        return spotId.equals(other.spotId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(spotId);
    }
}
