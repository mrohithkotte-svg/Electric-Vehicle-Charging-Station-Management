package CO3.ports;

import CO1.models.Booking;
import CO1.type.BookingId;
import CO1.type.UserId;

import java.util.List;
import java.util.Optional;

/**
 * Domain port for Booking persistence.
 */
public interface BookingRepository {
    void save(Booking booking);
    Optional<Booking> findById(BookingId id);
    List<Booking> findByUser(UserId userId);
    List<Booking> findAll();
}
