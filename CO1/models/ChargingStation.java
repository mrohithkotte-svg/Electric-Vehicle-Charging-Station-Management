package CO1.models;

import CO1.conditions.DomainException;
import CO1.conditions.Invariants;
import CO1.type.BookingId;
import CO1.type.Money;
import CO1.type.SpotId;
import CO1.type.StationId;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Aggregate root representing a Charging Station and its owned ChargingSlots.
 *
 * Closes ALL five CO1 doorways:
 *   1. No public setters (state changes go through named methods).
 *   2. No escaping mutable references (input list is defensively copied).
 *   3. No mutable elements leaked inside immutable collections (slots() returns snapshots).
 *   4. Constructor validates every single-field and cross-field invariant.
 *   5. Entity equality is based strictly on StationId.
 */
public final class ChargingStation {

    private final StationId id;
    private final String name;
    private final String location;
    private Money ratePerHour;
    private boolean active;
    private final List<ChargingSlot> slots;

    public ChargingStation(
        StationId id,
        String name,
        String location,
        Money ratePerHour,
        boolean active,
        List<ChargingSlot> initialSlots
    ) {
        this.id = Invariants.requireNonNull(id, "ChargingStation.id");
        this.name = Invariants.requireNonBlank(name, "ChargingStation.name");
        this.location = Invariants.requireNonBlank(location, "ChargingStation.location");
        this.ratePerHour = Invariants.requireNonNull(ratePerHour, "ChargingStation.ratePerHour");
        Invariants.check(ratePerHour.paise() > 0L, "ChargingStation ratePerHour must be positive.");
        this.active = active;
        Invariants.requireNonEmpty(initialSlots, "ChargingStation.slots");

        this.slots = new ArrayList<>();
        Set<SpotId> seen = new HashSet<>();
        for (ChargingSlot slot : initialSlots) {
            Invariants.requireNonNull(slot, "slot element");
            Invariants.check(
                slot.stationId().equals(this.id),
                "Slot " + slot.spotId() + " belongs to station " + slot.stationId() + ", not " + this.id
            );
            Invariants.check(seen.add(slot.spotId()), "Duplicate SpotId in station: " + slot.spotId());
            this.slots.add(slot.snapshot());
        }
    }

    public StationId id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String location() {
        return location;
    }

    public Money ratePerHour() {
        return ratePerHour;
    }

    public boolean isActive() {
        return active;
    }

    public int totalSlots() {
        return slots.size();
    }

    public int availableSlots() {
        int count = 0;
        for (ChargingSlot slot : slots) {
            if (active && slot.isAvailable()) {
                count = count + 1;
            }
        }
        return count;
    }

    /**
     * Returns an unmodifiable list of defensive snapshots.
     * Mutating the list throws UnsupportedOperationException, and mutating a returned
     * ChargingSlot does NOT alter this station's internal state.
     */
    public List<ChargingSlot> slots() {
        List<ChargingSlot> copy = new ArrayList<>(slots.size());
        for (ChargingSlot slot : slots) {
            copy.add(slot.snapshot());
        }
        return Collections.unmodifiableList(copy);
    }

    public void updateRatePerHour(Money newRate) {
        Invariants.requireNonNull(newRate, "newRate");
        Invariants.check(newRate.paise() > 0L, "newRate must be strictly positive.");
        Invariants.check(
            newRate.currency().equals(this.ratePerHour.currency()),
            "Cannot change station currency implicitly."
        );
        this.ratePerHour = newRate;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void addSlot(ChargingSlot slot) {
        Invariants.requireNonNull(slot, "slot");
        Invariants.check(slot.stationId().equals(this.id), "Slot stationId mismatch.");
        for (ChargingSlot existing : slots) {
            if (existing.spotId().equals(slot.spotId())) {
                throw new DomainException("Duplicate SpotId: " + slot.spotId());
            }
        }
        slots.add(slot.snapshot());
    }

    public void reserveSlot(SpotId spotId, BookingId bookingId) {
        Invariants.check(active, "Station " + name + " is currently inactive.");
        findInternalSlot(spotId).reserve(bookingId);
    }

    public void occupySlot(SpotId spotId, BookingId bookingId) {
        findInternalSlot(spotId).occupy(bookingId);
    }

    public void releaseSlot(SpotId spotId) {
        findInternalSlot(spotId).release();
    }

    public void markSlotMaintenance(SpotId spotId, String reason) {
        findInternalSlot(spotId).markMaintenance(reason);
    }

    private ChargingSlot findInternalSlot(SpotId spotId) {
        Invariants.requireNonNull(spotId, "spotId");
        for (ChargingSlot slot : slots) {
            if (slot.spotId().equals(spotId)) {
                return slot;
            }
        }
        throw new DomainException("Slot " + spotId + " not found at station " + id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ChargingStation other)) {
            return false;
        }
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
