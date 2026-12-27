package CO1.models;

import CO1.conditions.Invariants;
import CO1.type.BookingId;
import CO1.type.EnergyReading;
import CO1.type.RangePrediction;
import CO1.type.SessionId;
import CO1.type.StationId;
import CO1.type.UserId;
import CO1.type.VehicleId;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Domain entity recording a completed charging session and its range prediction.
 *
 * Temporal and multi-field invariant: endBatteryPercent >= startBatteryPercent.
 */
public final class ChargingSession {

    private final SessionId id;
    private final BookingId bookingId;
    private final UserId userId;
    private final VehicleId vehicleId;
    private final StationId stationId;
    private final int startBatteryPercent;
    private final int endBatteryPercent;
    private final EnergyReading energyReading;
    private final RangePrediction rangePrediction;
    private final LocalDateTime completedAt;

    public ChargingSession(
        SessionId id,
        BookingId bookingId,
        UserId userId,
        VehicleId vehicleId,
        StationId stationId,
        int startBatteryPercent,
        int endBatteryPercent,
        EnergyReading energyReading,
        RangePrediction rangePrediction,
        LocalDateTime completedAt
    ) {
        this.id = Invariants.requireNonNull(id, "ChargingSession.id");
        this.bookingId = Invariants.requireNonNull(bookingId, "ChargingSession.bookingId");
        this.userId = Invariants.requireNonNull(userId, "ChargingSession.userId");
        this.vehicleId = Invariants.requireNonNull(vehicleId, "ChargingSession.vehicleId");
        this.stationId = Invariants.requireNonNull(stationId, "ChargingSession.stationId");
        this.startBatteryPercent = Invariants.requireRange(startBatteryPercent, 0, 100, "startBatteryPercent");
        this.endBatteryPercent = Invariants.requireRange(endBatteryPercent, 0, 100, "endBatteryPercent");
        Invariants.check(
            endBatteryPercent >= startBatteryPercent,
            "Ending battery percent must be greater than or equal to starting battery percent."
        );
        this.energyReading = Invariants.requireNonNull(energyReading, "energyReading");
        this.rangePrediction = Invariants.requireNonNull(rangePrediction, "rangePrediction");
        this.completedAt = Invariants.requireNonNull(completedAt, "completedAt");
    }

    public SessionId id() {
        return id;
    }

    public BookingId bookingId() {
        return bookingId;
    }

    public UserId userId() {
        return userId;
    }

    public VehicleId vehicleId() {
        return vehicleId;
    }

    public StationId stationId() {
        return stationId;
    }

    public int startBatteryPercent() {
        return startBatteryPercent;
    }

    public int endBatteryPercent() {
        return endBatteryPercent;
    }

    public EnergyReading energyReading() {
        return energyReading;
    }

    public RangePrediction rangePrediction() {
        return rangePrediction;
    }

    public LocalDateTime completedAt() {
        return completedAt;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ChargingSession other)) {
            return false;
        }
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
