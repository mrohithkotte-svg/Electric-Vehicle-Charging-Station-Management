package CO1.type;

/**
 * Standard EV charging connector types with their nominal maximum power output.
 */
public enum ConnectorType {
    TYPE2_AC("Type-2 AC", 22),
    CCS2_DC("CCS2 DC Fast", 120),
    CHADEMO("CHAdeMO DC", 62),
    BHARAT_DC001("Bharat DC-001", 15);

    private final String displayName;
    private final int maxPowerKw;

    ConnectorType(String displayName, int maxPowerKw) {
        this.displayName = displayName;
        this.maxPowerKw = maxPowerKw;
    }

    public String displayName() {
        return displayName;
    }

    public int maxPowerKw() {
        return maxPowerKw;
    }
}
