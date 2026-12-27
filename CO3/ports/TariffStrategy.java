package CO3.ports;

import CO1.type.Money;

/**
 * Functional interface for Strategy pattern (tariffs expressed cleanly as lambdas).
 */
@FunctionalInterface
public interface TariffStrategy {
    Money calculate(Money hourlyRate, int durationHours);
}
