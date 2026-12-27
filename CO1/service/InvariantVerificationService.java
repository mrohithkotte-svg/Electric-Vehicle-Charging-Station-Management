package CO1.service;

import CO1.conditions.DomainException;
import CO1.conditions.IllegalStateExamples;
import CO1.models.ChargingSlot;
import CO1.models.ChargingStation;
import CO1.models.Vehicle;
import CO1.type.BookingId;
import CO1.type.ChargingStatus;
import CO1.type.CollectionBox;
import CO1.type.ConnectorType;
import CO1.type.Money;
import CO1.type.SpotId;
import CO1.type.StationId;
import CO1.type.UserId;
import CO1.type.VehicleId;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Interactive CO1 self-check proving invariants, Money exactness, defensive copying,
 * typed IDs, sealed hierarchies, generic bounds, and equality/hash contracts.
 */
public final class InvariantVerificationService {

    public List<String> runAllChecks() {
        List<String> lines = new ArrayList<>();
        lines.add("[CO1] 1. Money paise vs double binary accumulation:");
        lines.add("      " + checkMoneyVsDouble());
        lines.add("[CO1] 2. Money.allocate(3) remainder conservation:");
        lines.add("      " + checkMoneyAllocate());
        lines.add("[CO1] 3. Five doorways closed (defensive copy + unmodifiable list):");
        lines.add("      " + checkDefensiveCopy());
        lines.add("[CO1] 4. Constructor invariant gatekeeper:");
        lines.add("      " + checkConstructorRejection());
        lines.add("[CO1] 5. Value equality and safe HashMap cache key:");
        lines.add("      " + checkValueHashContract());
        lines.add("[CO1] 6. Sealed ChargingStatus + safe unboxing helper:");
        lines.add("      " + checkSealedAndUnboxing());
        lines.add("[CO1] 7. Bounded generics CollectionBox max():");
        lines.add("      " + checkGenericBox());
        return lines;
    }

    private String checkMoneyVsDouble() {
        double doubleSum = 0.0;
        Money moneySum = Money.zero("INR");
        Money tenPaise = Money.inr(10L);
        for (int i = 0; i < 10; i++) {
            doubleSum = doubleSum + 0.10;
            moneySum = moneySum.plus(tenPaise);
        }
        boolean exact = moneySum.paise() == 100L;
        return "PASS=" + exact + " | double(0.10 x 10)=" + doubleSum + " | Money=" + moneySum.format();
    }

    private String checkMoneyAllocate() {
        Money fare = Money.inr(1000L);
        List<Money> shares = fare.allocate(3);
        Money total = Money.zero("INR");
        for (Money share : shares) {
            total = total.plus(share);
        }
        boolean conserved = total.equals(fare);
        return "PASS=" + conserved + " | shares=" + shares + " | sum=" + total.format();
    }

    private String checkDefensiveCopy() {
        StationId stId = new StationId("CHK-01");
        ChargingSlot slot = new ChargingSlot(
            new SpotId("CHK-S1"), stId, 1, ConnectorType.TYPE2_AC, 11, new ChargingStatus.Available()
        );
        List<ChargingSlot> callerList = new ArrayList<>();
        callerList.add(slot);
        ChargingStation station = new ChargingStation(
            stId, "Check Station", "Lab", Money.fromRupees(80), true, callerList
        );
        callerList.clear();
        slot.reserve(new BookingId("ALIAS-B1"));

        boolean listProtected = false;
        try {
            station.slots().add(slot);
        } catch (UnsupportedOperationException expected) {
            listProtected = true;
        }
        boolean slotProtected = station.availableSlots() == 1;
        return "PASS=" + (listProtected && slotProtected)
            + " | externalListMutatedIgnored=" + slotProtected
            + " | unmodifiableView=" + listProtected;
    }

    private String checkConstructorRejection() {
        boolean rejected = false;
        try {
            new Vehicle(
                new VehicleId("V-BAD"),
                new UserId("U-BAD"),
                "   ",
                "Tata",
                "Nexon EV",
                40.0,
                7.5,
                ConnectorType.CCS2_DC,
                150
            );
        } catch (DomainException expected) {
            rejected = true;
        }
        return "PASS=" + rejected + " | invalid battery=150% and blank reg rejected before creation";
    }

    private String checkValueHashContract() {
        Map<Money, String> cache = new HashMap<>();
        Money key1 = Money.fromRupees(50);
        Money key2 = Money.ofPaise(5000L, "INR");
        cache.put(key1, "Standard Slot");
        String hit = cache.get(key2);
        boolean ok = "Standard Slot".equals(hit) && key1.equals(key2) && key1.hashCode() == key2.hashCode();
        return "PASS=" + ok + " | equals=" + key1.equals(key2) + " | cacheLookup=" + hit;
    }

    private String checkSealedAndUnboxing() {
        ChargingStatus available = new ChargingStatus.Available();
        ChargingStatus maint = new ChargingStatus.UnderMaintenance("Cable check");
        int unboxed = IllegalStateExamples.safeUnboxOrDefault(null, 42);
        boolean ok = available.isBookable() && !maint.isBookable() && unboxed == 42;
        return "PASS=" + ok + " | availableBookable=" + available.isBookable()
            + " | maintBookable=" + maint.isBookable()
            + " | safeUnbox(null)=" + unboxed;
    }

    private String checkGenericBox() {
        CollectionBox<Money> box = new CollectionBox<>(List.of(
            Money.fromRupees(65),
            Money.fromRupees(120),
            Money.fromRupees(80)
        ));
        Money highest = box.maxOrNull();
        boolean ok = highest != null && highest.paise() == 12000L;
        return "PASS=" + ok + " | highestRate=" + highest;
    }
}
