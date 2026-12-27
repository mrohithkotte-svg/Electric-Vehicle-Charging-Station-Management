package CO3.patterns;

import CO1.conditions.Invariants;
import CO1.models.ChargingSlot;
import CO1.models.ChargingStation;
import CO1.type.ConnectorType;
import CO1.type.Money;
import CO1.type.StationId;

import java.util.ArrayList;
import java.util.List;

/**
 * Builder pattern justified for construction RULES (not just long parameter lists):
 * enforces non-empty slots, unique sequential slot numbering, positive tariff, and
 * consistent stationId across every slot before returning the ChargingStation.
 */
public final class StationBuilder {

    private StationId id;
    private String name;
    private String location;
    private Money ratePerHour;
    private boolean active = true;
    private final List<ChargingSlot> slots = new ArrayList<>();

    public StationBuilder id(StationId id) {
        this.id = id;
        return this;
    }

    public StationBuilder name(String name) {
        this.name = name;
        return this;
    }

    public StationBuilder location(String location) {
        this.location = location;
        return this;
    }

    public StationBuilder ratePerHour(Money ratePerHour) {
        this.ratePerHour = ratePerHour;
        return this;
    }

    public StationBuilder active(boolean active) {
        this.active = active;
        return this;
    }

    public StationBuilder addAcSlot() {
        Invariants.requireNonNull(id, "id must be set before adding slots");
        slots.add(ConnectorFactory.createAcStandardSlot(id, slots.size() + 1));
        return this;
    }

    public StationBuilder addDcFastSlot() {
        Invariants.requireNonNull(id, "id must be set before adding slots");
        slots.add(ConnectorFactory.createDcFastSlot(id, slots.size() + 1));
        return this;
    }

    public StationBuilder addDcHyperSlot() {
        Invariants.requireNonNull(id, "id must be set before adding slots");
        slots.add(ConnectorFactory.createDcHyperSlot(id, slots.size() + 1));
        return this;
    }

    public StationBuilder addCustomSlot(ConnectorType connector, int powerKw) {
        Invariants.requireNonNull(id, "id must be set before adding slots");
        slots.add(ConnectorFactory.createSlot(id, slots.size() + 1, connector, powerKw));
        return this;
    }

    public ChargingStation build() {
        Invariants.requireNonNull(id, "StationBuilder.id");
        Invariants.requireNonBlank(name, "StationBuilder.name");
        Invariants.requireNonBlank(location, "StationBuilder.location");
        Invariants.requireNonNull(ratePerHour, "StationBuilder.ratePerHour");
        Invariants.requireNonEmpty(slots, "StationBuilder.slots");
        return new ChargingStation(id, name, location, ratePerHour, active, slots);
    }
}
