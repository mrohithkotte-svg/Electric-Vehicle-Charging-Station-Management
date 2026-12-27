package CO3.patterns;

import CO1.models.ChargingStation;

import java.util.ArrayList;
import java.util.List;

/**
 * Composite pattern treating single stations and logical station zones uniformly.
 */
public final class StationNetworkComposite {

    public interface CapacityNode {
        String label();
        int totalSlots();
        int availableSlots();
    }

    public static final class StationLeaf implements CapacityNode {
        private final ChargingStation station;

        public StationLeaf(ChargingStation station) {
            this.station = station;
        }

        @Override
        public String label() {
            return station.name();
        }

        @Override
        public int totalSlots() {
            return station.totalSlots();
        }

        @Override
        public int availableSlots() {
            return station.availableSlots();
        }
    }

    public static final class ZoneGroup implements CapacityNode {
        private final String zoneName;
        private final List<CapacityNode> children = new ArrayList<>();

        public ZoneGroup(String zoneName) {
            this.zoneName = zoneName;
        }

        public void add(CapacityNode node) {
            children.add(node);
        }

        @Override
        public String label() {
            return zoneName;
        }

        @Override
        public int totalSlots() {
            int total = 0;
            for (CapacityNode child : children) {
                total = total + child.totalSlots();
            }
            return total;
        }

        @Override
        public int availableSlots() {
            int free = 0;
            for (CapacityNode child : children) {
                free = free + child.availableSlots();
            }
            return free;
        }
    }
}
