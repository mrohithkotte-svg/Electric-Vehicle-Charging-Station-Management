package CO1.type;

import CO1.conditions.DomainException;
import CO1.conditions.Invariants;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Immutable, currency-aware Money value object stored as integer minor units (paise).
 *
 * CO1 Principle: Money is NOT a double.
 * Binary floating-point numbers cannot represent decimal fractions like 0.10 or 0.20
 * exactly, causing accumulation drift across fares and invoices. Storing paise as a
 * long guarantees exact arithmetic and safe equals/hashCode cache keys.
 */
public final class Money implements Comparable<Money> {

    private final long paise;
    private final String currency;

    private Money(long paise, String currency) {
        this.paise = Invariants.requireNonNegative(paise, "paise");
        this.currency = Invariants.requireNonBlank(currency, "currency").toUpperCase();
    }

    public static Money ofPaise(long paise, String currency) {
        return new Money(paise, currency);
    }

    public static Money inr(long paise) {
        return new Money(paise, "INR");
    }

    public static Money fromRupees(long rupees) {
        Invariants.requireNonNegative(rupees, "rupees");
        return new Money(Math.multiplyExact(rupees, 100L), "INR");
    }

    public static Money fromRupeesAndPaise(long rupees, long extraPaise) {
        Invariants.requireNonNegative(rupees, "rupees");
        Invariants.requireRange((int) extraPaise, 0, 99, "extraPaise");
        return new Money(Math.addExact(Math.multiplyExact(rupees, 100L), extraPaise), "INR");
    }

    public static Money zero(String currency) {
        return new Money(0L, currency);
    }

    public long paise() {
        return paise;
    }

    public String currency() {
        return currency;
    }

    public Money plus(Money other) {
        requireSameCurrency(other);
        return new Money(Math.addExact(this.paise, other.paise), this.currency);
    }

    public Money minus(Money other) {
        requireSameCurrency(other);
        if (other.paise > this.paise) {
            throw new DomainException("Money subtraction cannot produce a negative amount.");
        }
        return new Money(this.paise - other.paise, this.currency);
    }

    public Money times(int factor) {
        Invariants.requireNonNegative(factor, "factor");
        return new Money(Math.multiplyExact(this.paise, factor), this.currency);
    }

    /**
     * Multiplies using integer basis points (10000 = 1.00x, 12500 = 1.25x, 9000 = 0.90x)
     * with half-up rounding to stay completely free of floating-point drift.
     */
    public Money multiplyBasisPoints(long basisPoints) {
        Invariants.requireNonNegative(basisPoints, "basisPoints");
        long scaled = Math.multiplyExact(this.paise, basisPoints);
        long rounded = (scaled + 5000L) / 10000L;
        return new Money(rounded, this.currency);
    }

    /**
     * Splits this amount across equal parts without losing a single paisa.
     * Any remainder paise are distributed one each to the earliest shares.
     */
    public List<Money> allocate(int parts) {
        Invariants.requirePositive(parts, "parts");
        long base = this.paise / parts;
        long remainder = this.paise % parts;
        List<Money> shares = new ArrayList<>(parts);
        for (int i = 0; i < parts; i++) {
            long extra = 0L;
            if (i < remainder) {
                extra = 1L;
            }
            shares.add(new Money(base + extra, this.currency));
        }
        return List.copyOf(shares);
    }

    public String format() {
        long rupees = paise / 100L;
        long remPaise = paise % 100L;
        return String.format("%s %d.%02d", currency, rupees, remPaise);
    }

    private void requireSameCurrency(Money other) {
        Invariants.requireNonNull(other, "other money");
        if (!this.currency.equals(other.currency)) {
            throw new DomainException(
                "Currency mismatch: cannot combine " + this.currency + " with " + other.currency
            );
        }
    }

    @Override
    public int compareTo(Money other) {
        requireSameCurrency(other);
        return Long.compare(this.paise, other.paise);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Money other)) {
            return false;
        }
        return this.paise == other.paise && this.currency.equals(other.currency);
    }

    @Override
    public int hashCode() {
        return Objects.hash(paise, currency);
    }

    @Override
    public String toString() {
        return format();
    }
}
