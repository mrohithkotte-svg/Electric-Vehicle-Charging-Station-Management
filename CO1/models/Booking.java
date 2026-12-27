package CO1.models;

import CO1.conditions.Invariants;
import CO1.type.BookingId;
import CO1.type.BookingState;
import CO1.type.Money;
import CO1.type.SpotId;
import CO1.type.StationId;
import CO1.type.TicketId;
import CO1.type.UserId;
import CO1.type.VehicleId;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Domain entity representing a customer's charging slot Booking.
 *
 * Carries typed IDs for every relationship so BookingId, TicketId, SpotId,
 * VehicleId, StationId, and UserId can never be accidentally swapped.
 */
public final class Booking {

    private final BookingId id;
    private final TicketId ticketId;
    private final UserId userId;
    private final VehicleId vehicleId;
    private final StationId stationId;
    private final SpotId spotId;
    private final int durationHours;
    private final String tariffLabel;
    private final Money totalAmount;
    private BookingState state;
    private final LocalDateTime createdAt;

    public Booking(
        BookingId id,
        TicketId ticketId,
        UserId userId,
        VehicleId vehicleId,
        StationId stationId,
        SpotId spotId,
        int durationHours,
        String tariffLabel,
        Money totalAmount,
        BookingState state,
        LocalDateTime createdAt
    ) {
        this.id = Invariants.requireNonNull(id, "Booking.id");
        this.ticketId = Invariants.requireNonNull(ticketId, "Booking.ticketId");
        this.userId = Invariants.requireNonNull(userId, "Booking.userId");
        this.vehicleId = Invariants.requireNonNull(vehicleId, "Booking.vehicleId");
        this.stationId = Invariants.requireNonNull(stationId, "Booking.stationId");
        this.spotId = Invariants.requireNonNull(spotId, "Booking.spotId");
        this.durationHours = Invariants.requireRange(durationHours, 1, 24, "durationHours");
        this.tariffLabel = Invariants.requireNonBlank(tariffLabel, "tariffLabel");
        this.totalAmount = Invariants.requireNonNull(totalAmount, "totalAmount");
        Invariants.check(totalAmount.paise() > 0L, "Booking totalAmount must be greater than zero.");
        this.state = Invariants.requireNonNull(state, "Booking.state");
        this.createdAt = Invariants.requireNonNull(createdAt, "Booking.createdAt");
    }

    public BookingId id() {
        return id;
    }

    public TicketId ticketId() {
        return ticketId;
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

    public SpotId spotId() {
        return spotId;
    }

    public int durationHours() {
        return durationHours;
    }

    public String tariffLabel() {
        return tariffLabel;
    }

    public Money totalAmount() {
        return totalAmount;
    }

    public BookingState state() {
        return state;
    }

    public LocalDateTime createdAt() {
        return createdAt;
    }

    /** Controlled state setter invoked by BookingStateMachine after verifying legal transition. */
    public void applyValidatedState(BookingState nextState) {
        this.state = Invariants.requireNonNull(nextState, "nextState");
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Booking other)) {
            return false;
        }
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
