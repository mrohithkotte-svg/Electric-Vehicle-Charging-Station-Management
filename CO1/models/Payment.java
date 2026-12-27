package CO1.models;

import CO1.conditions.Invariants;
import CO1.type.BookingId;
import CO1.type.Money;
import CO1.type.PaymentId;
import CO1.type.PaymentMethod;
import CO1.type.PaymentStatus;
import CO1.type.UserId;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Domain entity representing a payment record stored with exact Money (paise).
 */
public final class Payment {

    private final PaymentId id;
    private final BookingId bookingId;
    private final UserId userId;
    private final Money amount;
    private final PaymentMethod method;
    private final PaymentStatus status;
    private final String referenceCode;
    private final LocalDateTime paidAt;

    public Payment(
        PaymentId id,
        BookingId bookingId,
        UserId userId,
        Money amount,
        PaymentMethod method,
        PaymentStatus status,
        String referenceCode,
        LocalDateTime paidAt
    ) {
        this.id = Invariants.requireNonNull(id, "Payment.id");
        this.bookingId = Invariants.requireNonNull(bookingId, "Payment.bookingId");
        this.userId = Invariants.requireNonNull(userId, "Payment.userId");
        this.amount = Invariants.requireNonNull(amount, "Payment.amount");
        Invariants.check(amount.paise() > 0L, "Payment amount must be strictly positive.");
        this.method = Invariants.requireNonNull(method, "Payment.method");
        this.status = Invariants.requireNonNull(status, "Payment.status");
        this.referenceCode = Invariants.requireNonBlank(referenceCode, "Payment.referenceCode");
        this.paidAt = Invariants.requireNonNull(paidAt, "Payment.paidAt");
    }

    public PaymentId id() {
        return id;
    }

    public BookingId bookingId() {
        return bookingId;
    }

    public UserId userId() {
        return userId;
    }

    public Money amount() {
        return amount;
    }

    public PaymentMethod method() {
        return method;
    }

    public PaymentStatus status() {
        return status;
    }

    public String referenceCode() {
        return referenceCode;
    }

    public LocalDateTime paidAt() {
        return paidAt;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Payment other)) {
            return false;
        }
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
