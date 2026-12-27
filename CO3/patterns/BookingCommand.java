package CO3.patterns;

import java.util.ArrayList;
import java.util.List;

/**
 * Command pattern encapsulating domain actions with an execution history log.
 */
public final class BookingCommand {

    @FunctionalInterface
    public interface Action {
        String execute();
    }

    private final List<String> history = new ArrayList<>();

    public String run(String name, Action action) {
        String outcome = action.execute();
        history.add(name + ": " + outcome);
        return outcome;
    }

    public List<String> history() {
        return List.copyOf(history);
    }
}
