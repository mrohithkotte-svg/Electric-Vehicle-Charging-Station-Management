package CO3.patterns;

import CO1.conditions.DomainException;
import CO1.models.Booking;
import CO1.type.BookingState;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Honest State Machine replacing boolean flags (e.g., isPaid, isCancelled, isDone).
 *
 * With 3 booleans there are 2^3 = 8 combinations, many illegal (e.g. cancelled AND completed).
 * This total transition table makes every legal and illegal move explicit in one place.
 */
public final class BookingStateMachine {

    private static final Map<BookingState, Set<BookingState>> TRANSITIONS =
        new EnumMap<>(BookingState.class);

    static {
        TRANSITIONS.put(BookingState.CONFIRMED, EnumSet.of(BookingState.CHARGING, BookingState.COMPLETED, BookingState.CANCELLED));
        TRANSITIONS.put(BookingState.CHARGING, EnumSet.of(BookingState.COMPLETED));
        TRANSITIONS.put(BookingState.COMPLETED, EnumSet.noneOf(BookingState.class));
        TRANSITIONS.put(BookingState.CANCELLED, EnumSet.noneOf(BookingState.class));
    }

    private BookingStateMachine() {
    }

    public static boolean canTransition(BookingState from, BookingState to) {
        Set<BookingState> allowed = TRANSITIONS.get(from);
        if (allowed == null) {
            return false;
        }
        return allowed.contains(to);
    }

    public static void transition(Booking booking, BookingState nextState) {
        BookingState current = booking.state();
        if (!canTransition(current, nextState)) {
            throw new DomainException(
                "Illegal booking transition from " + current + " to " + nextState + " for " + booking.id()
            );
        }
        booking.applyValidatedState(nextState);
    }

    public static String describeTable() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<BookingState, Set<BookingState>> entry : TRANSITIONS.entrySet()) {
            sb.append(entry.getKey()).append(" -> ").append(entry.getValue()).append(" | ");
        }
        return sb.toString().trim();
    }
}
