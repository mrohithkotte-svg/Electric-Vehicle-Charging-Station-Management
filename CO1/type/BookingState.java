package CO1.type;

/**
 * Explicit lifecycle states for a charging Booking.
 * Used with BookingStateMachine in CO3 instead of fragile boolean flags.
 */
public enum BookingState {
    CONFIRMED,
    CHARGING,
    COMPLETED,
    CANCELLED
}
