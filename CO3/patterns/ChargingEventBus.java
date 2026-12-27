package CO3.patterns;

import CO3.ports.ChargingEventListener;

import java.util.ArrayList;
import java.util.List;

/**
 * Observer pattern with the FOUR hidden decisions made explicit:
 *   1. Delivery order: FIFO registration order.
 *   2. Snapshot safety: iterates over a copied list so subscribers cannot break iteration.
 *   3. Failure isolation: one failing listener does not prevent remaining listeners from running.
 *   4. Execution model: synchronous in-thread dispatch for deterministic console output.
 */
public final class ChargingEventBus {

    private final List<ChargingEventListener> listeners = new ArrayList<>();
    private final List<String> auditLog = new ArrayList<>();

    public void subscribe(ChargingEventListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void publish(String eventType, String summary) {
        auditLog.add("[" + eventType + "] " + summary);
        List<ChargingEventListener> snapshot = List.copyOf(listeners);
        for (ChargingEventListener listener : snapshot) {
            try {
                listener.onEvent(eventType, summary);
            } catch (RuntimeException ex) {
                auditLog.add("[LISTENER_ERROR] " + ex.getMessage());
            }
        }
    }

    public List<String> recentEvents() {
        return List.copyOf(auditLog);
    }
}
