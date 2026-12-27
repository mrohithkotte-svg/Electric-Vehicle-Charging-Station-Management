package CO3.ports;

import CO1.models.Payment;
import CO1.type.BookingId;
import CO1.type.UserId;

import java.util.List;
import java.util.Optional;

/**
 * Domain port for Payment persistence.
 */
public interface PaymentRepository {
    void save(Payment payment);
    Optional<Payment> findByBooking(BookingId bookingId);
    List<Payment> findByUser(UserId userId);
    List<Payment> findAll();
}
