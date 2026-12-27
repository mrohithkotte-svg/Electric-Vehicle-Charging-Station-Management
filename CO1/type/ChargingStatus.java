package CO1.type;

import CO1.conditions.Invariants;

/**
 * Sealed hierarchy representing the exact legal states of a ChargingSlot.
 *
 * CO1 Principle: Making illegal states unrepresentable.
 * Because the interface is sealed, no outside class can invent an unknown status.
 * State-specific data (for example, maintenance reason) exists ONLY in the state
 * where it makes sense.
 */
public sealed interface ChargingStatus
    permits ChargingStatus.Available,
            ChargingStatus.Reserved,
            ChargingStatus.Occupied,
            ChargingStatus.UnderMaintenance {

    String code();

    String describe();

    default boolean isBookable() {
        return this instanceof Available;
    }

    record Available() implements ChargingStatus {
        @Override
        public String code() {
            return "AVAILABLE";
        }

        @Override
        public String describe() {
            return "Available";
        }
    }

    record Reserved(BookingId bookingId) implements ChargingStatus {
        public Reserved {
            bookingId = Invariants.requireNonNull(bookingId, "bookingId");
        }

        @Override
        public String code() {
            return "RESERVED";
        }

        @Override
        public String describe() {
            return "Reserved (" + bookingId.value() + ")";
        }
    }

    record Occupied(BookingId bookingId) implements ChargingStatus {
        public Occupied {
            bookingId = Invariants.requireNonNull(bookingId, "bookingId");
        }

        @Override
        public String code() {
            return "OCCUPIED";
        }

        @Override
        public String describe() {
            return "Occupied (" + bookingId.value() + ")";
        }
    }

    record UnderMaintenance(String reason) implements ChargingStatus {
        public UnderMaintenance {
            reason = Invariants.requireNonBlank(reason, "maintenance reason");
        }

        @Override
        public String code() {
            return "MAINTENANCE";
        }

        @Override
        public String describe() {
            return "Maintenance: " + reason;
        }
    }

    static ChargingStatus fromCode(String code, String detail) {
        String normalized = Invariants.requireNonBlank(code, "status code").toUpperCase();
        if (normalized.equals("AVAILABLE")) {
            return new Available();
        }
        if (normalized.equals("RESERVED")) {
            String safeDetail = detail;
            if (safeDetail == null || safeDetail.isBlank()) {
                safeDetail = "UNKNOWN";
            }
            return new Reserved(new BookingId(safeDetail));
        }
        if (normalized.equals("OCCUPIED")) {
            String safeDetail = detail;
            if (safeDetail == null || safeDetail.isBlank()) {
                safeDetail = "UNKNOWN";
            }
            return new Occupied(new BookingId(safeDetail));
        }
        if (normalized.equals("MAINTENANCE")) {
            String safeDetail = detail;
            if (safeDetail == null || safeDetail.isBlank()) {
                safeDetail = "Scheduled check";
            }
            return new UnderMaintenance(safeDetail);
        }
        return new UnderMaintenance("Recovered state: " + normalized);
    }
}
