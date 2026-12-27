package CO3.ports;

import CO1.models.ChargingSession;
import CO1.type.BookingId;
import CO1.type.UserId;

import java.util.List;
import java.util.Optional;

/**
 * Domain port for ChargingSession persistence.
 */
public interface SessionRepository {
    void save(ChargingSession session);
    Optional<ChargingSession> findByBooking(BookingId bookingId);
    List<ChargingSession> findByUser(UserId userId);
    List<ChargingSession> findAll();
}
