package CO2.contracts;

/**
 * Exception explicitly naming which contract clause broke and who broke it
 * (CALLER or IMPLEMENTER).
 */
public class ContractViolationException extends RuntimeException {

    public enum Fault {
        CALLER,
        IMPLEMENTER
    }

    private final Fault fault;
    private final String clause;

    public ContractViolationException(Fault fault, String clause, String message) {
        super("[" + fault + " broke " + clause + "] " + message);
        this.fault = fault;
        this.clause = clause;
    }

    public Fault fault() {
        return fault;
    }

    public String clause() {
        return clause;
    }
}
