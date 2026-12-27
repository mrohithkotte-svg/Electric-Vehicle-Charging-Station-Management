package CO3.patterns;

import CO1.type.BookingId;
import CO1.type.Money;
import CO1.type.PaymentMethod;
import CO2.contracts.ContractAssertions;
import CO2.contracts.PaymentGateway;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Adapter pattern defending our domain vocabulary (Money in paise, BookingId, PaymentMethod)
 * against an external legacy gateway API that speaks raw strings and integer paise codes.
 */
public final class LegacyWalletAdapter implements PaymentGateway {

    /** Simulated third-party payment SDK with an incompatible signature. */
    public static final class ExternalPaySdk {
        private final AtomicInteger counter = new AtomicInteger(1001);

        public String postTxn(String ref, long minorUnits, String currencyCode, String channelTag) {
            return "TXN-" + channelTag + "-" + counter.getAndIncrement() + "-" + ref.substring(0, Math.min(4, ref.length()));
        }
    }

    private final ExternalPaySdk sdk;

    public LegacyWalletAdapter(ExternalPaySdk sdk) {
        this.sdk = ContractAssertions.requirePreconditionNotNull(sdk, "ExternalPaySdk");
    }

    @Override
    public String charge(BookingId bookingId, Money amount, PaymentMethod method) {
        ContractAssertions.requirePreconditionNotNull(bookingId, "bookingId");
        ContractAssertions.requirePreconditionNotNull(amount, "amount");
        ContractAssertions.requirePreconditionNotNull(method, "method");
        ContractAssertions.requirePrecondition(amount.paise() > 0L, "Payment amount must be positive.");

        String reference = sdk.postTxn(
            bookingId.value(),
            amount.paise(),
            amount.currency(),
            method.name()
        );
        ContractAssertions.ensurePostcondition(reference != null && !reference.isBlank(), "Gateway returned blank ref.");
        return reference;
    }
}
