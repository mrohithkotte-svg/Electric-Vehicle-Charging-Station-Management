package CO2.contracts;

import CO2.contracts.ContractViolationException.Fault;

/**
 * Reusable precondition, postcondition, and invariant assertion helpers.
 */
public final class ContractAssertions {

    private ContractAssertions() {
    }

    public static <T> T requirePreconditionNotNull(T value, String name) {
        if (value == null) {
            throw new ContractViolationException(
                Fault.CALLER, "PRECONDITION", name + " must not be null."
            );
        }
        return value;
    }

    public static void requirePrecondition(boolean condition, String message) {
        if (!condition) {
            throw new ContractViolationException(Fault.CALLER, "PRECONDITION", message);
        }
    }

    public static void ensurePostcondition(boolean condition, String message) {
        if (!condition) {
            throw new ContractViolationException(Fault.IMPLEMENTER, "POSTCONDITION", message);
        }
    }

    public static void ensureInvariant(boolean condition, String message) {
        if (!condition) {
            throw new ContractViolationException(Fault.IMPLEMENTER, "INVARIANT", message);
        }
    }
}
