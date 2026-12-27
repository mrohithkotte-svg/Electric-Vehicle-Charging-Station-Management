package CO2.contracts;

import CO1.type.UserId;

/**
 * Segregated role interface for outbound notifications.
 */
public interface NotificationSender {

    void send(UserId recipient, String message);
}
