package CO3.ports;

/**
 * Functional interface for Observer pattern subscribers.
 */
@FunctionalInterface
public interface ChargingEventListener {
    void onEvent(String eventType, String summary);
}
