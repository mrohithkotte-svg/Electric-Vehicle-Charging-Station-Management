package CO3.services;

import CO1.conditions.DomainException;
import CO1.conditions.Invariants;
import CO1.models.Booking;
import CO1.models.Payment;
import CO1.type.BookingId;
import CO1.type.BookingState;
import CO1.type.Money;
import CO1.type.PaymentId;
import CO1.type.PaymentMethod;
import CO1.type.PaymentStatus;
import CO1.type.UserId;
import CO2.contracts.PaymentGateway;
import CO3.patterns.ChargingEventBus;
import CO3.ports.PaymentRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Payment service integrating the CO2 PaymentGateway role interface (implemented by
 * CO3 LegacyWalletAdapter) and computing exact integer-paise revenue summaries.
 */
public final class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingService bookingService;
    private final PaymentGateway paymentGateway;
    private final ChargingEventBus eventBus;

    public PaymentService(
        PaymentRepository paymentRepository,
        BookingService bookingService,
        PaymentGateway paymentGateway,
        ChargingEventBus eventBus
    ) {
        this.paymentRepository = Invariants.requireNonNull(paymentRepository, "paymentRepository");
        this.bookingService = Invariants.requireNonNull(bookingService, "bookingService");
        this.paymentGateway = Invariants.requireNonNull(paymentGateway, "paymentGateway");
        this.eventBus = Invariants.requireNonNull(eventBus, "eventBus");
    }

    public Payment makePayment(UserId userId, BookingId bookingId, PaymentMethod method) {
        Booking booking = bookingService.requireBooking(bookingId);
        Invariants.check(booking.userId().equals(userId), "You can only pay for your own bookings.");
        Invariants.check(
            booking.state() != BookingState.CANCELLED,
            "Cannot pay for a cancelled booking."
        );
        Optional<Payment> existing = paymentRepository.findByBooking(bookingId);
        if (existing.isPresent() && existing.get().status() == PaymentStatus.PAID) {
            throw new DomainException("Booking " + bookingId + " is already paid.");
        }

        String reference = paymentGateway.charge(booking.id(), booking.totalAmount(), method);
        int seq = paymentRepository.findAll().size() + 1;
        while (paymentRepository.findByBooking(bookingId).isPresent()
            && paymentRepository.findAll().stream().anyMatch(p -> p.id().value().equals(String.format("PAY-%04d", seq)))) {
            // Avoids reusing payment IDs.
            return createUniquePayment(userId, booking, method, reference, seq + 1);
        }
        return createUniquePayment(userId, booking, method, reference, seq);
    }

    private Payment createUniquePayment(
        UserId userId,
        Booking booking,
        PaymentMethod method,
        String reference,
        int startSeq
    ) {
        int seq = startSeq;
        List<Payment> all = paymentRepository.findAll();
        boolean exists = true;
        while (exists) {
            String candidate = String.format("PAY-%04d", seq);
            exists = all.stream().anyMatch(p -> p.id().value().equals(candidate));
            if (exists) {
                seq = seq + 1;
            }
        }
        Payment payment = new Payment(
            new PaymentId(String.format("PAY-%04d", seq)),
            booking.id(),
            userId,
            booking.totalAmount(),
            method,
            PaymentStatus.PAID,
            reference,
            LocalDateTime.now()
        );
        paymentRepository.save(payment);
        eventBus.publish(
            "PAYMENT_RECEIVED",
            payment.id() + " for " + booking.id() + " via " + method + " (" + payment.amount().format() + ")"
        );
        return payment;
    }

    public boolean isBookingPaid(BookingId bookingId) {
        return paymentRepository.findByBooking(bookingId)
            .map(p -> p.status() == PaymentStatus.PAID)
            .orElse(false);
    }

    public List<Payment> getPaymentHistoryForUser(UserId userId) {
        return paymentRepository.findByUser(userId);
    }

    public List<Payment> listAllPayments() {
        return paymentRepository.findAll();
    }

    /** Exact revenue aggregation using Money.plus (sequential stream — zero race risk). */
    public Money totalRevenue() {
        return paymentRepository.findAll().stream()
            .filter(p -> p.status() == PaymentStatus.PAID)
            .map(Payment::amount)
            .reduce(Money.zero("INR"), Money::plus);
    }
}
