package CO2.contracts;

import CO1.type.BookingId;
import CO1.type.Money;
import CO1.type.PaymentMethod;

/**
 * Segregated role interface for charging payments (ISP: callers depend only on charge()).
 */
public interface PaymentGateway {

    /**
     * Preconditions: bookingId, amount, and method are non-null; amount.paise() > 0.
     * Postcondition: returns a non-blank transaction reference code on success.
     */
    String charge(BookingId bookingId, Money amount, PaymentMethod method);
}
