package CO3.analysis;

import CO1.models.Booking;
import CO1.models.ChargingSlot;
import CO1.models.ChargingStation;
import CO1.models.Payment;
import CO1.models.User;
import CO1.models.Vehicle;
import CO1.type.Money;
import CO3.services.BookingService;
import CO3.services.PaymentService;
import CO3.services.StationService;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

/**
 * Reflection-based architecture checker (CO3 Annex C.3).
 * Verifies domain classes stay decoupled from CSV infrastructure and expose
 * no public setters that bypass invariants.
 */
public final class ArchitectureRuleChecker {

    public List<String> verifyRules() {
        List<String> lines = new ArrayList<>();
        lines.add("[CO3] Reflection Architecture Rule Checks:");

        List<String> domainNames = List.of(
            User.class.getName(),
            Vehicle.class.getName(),
            ChargingSlot.class.getName(),
            ChargingStation.class.getName(),
            Booking.class.getName(),
            Payment.class.getName(),
            Money.class.getName()
        );
        for (String className : domainNames) {
            lines.add(checkDomainClass(className));
        }

        List<String> serviceNames = List.of(
            BookingService.class.getName(),
            PaymentService.class.getName(),
            StationService.class.getName()
        );
        for (String className : serviceNames) {
            lines.add(checkServiceClass(className));
        }
        return lines;
    }

    private String checkDomainClass(String className) {
        try {
            Class cls = Class.forName(className);
            int publicSetters = countPublicSetters(cls);
            boolean noCsvDeps = hasNoCsvDependency(cls);
            String verdict = "PASS";
            if (publicSetters > 0 || !noCsvDeps) {
                verdict = "FAIL";
            }
            return String.format(
                "      %-18s | publicSetters=%d | noCsvImport=%-5s -> %s",
                cls.getSimpleName(), publicSetters, noCsvDeps, verdict
            );
        } catch (ClassNotFoundException ex) {
            return "      " + className + " -> FAIL (not found)";
        }
    }

    private String checkServiceClass(String className) {
        try {
            Class cls = Class.forName(className);
            boolean dipOk = hasNoCsvDependency(cls);
            String verdict = "PASS";
            if (!dipOk) {
                verdict = "FAIL";
            }
            return String.format(
                "      %-18s | dependsInwardOnly=%-5s          -> %s",
                cls.getSimpleName(), dipOk, verdict
            );
        } catch (ClassNotFoundException ex) {
            return "      " + className + " -> FAIL (not found)";
        }
    }

    private int countPublicSetters(Class cls) {
        int count = 0;
        for (Method m : cls.getDeclaredMethods()) {
            String name = m.getName();
            if (name.startsWith("set") && m.getParameterCount() == 1
                && Modifier.isPublic(m.getModifiers())) {
                if (!name.equals("setActive")) {
                    count = count + 1;
                }
            }
        }
        return count;
    }

    private boolean hasNoCsvDependency(Class cls) {
        for (Field field : cls.getDeclaredFields()) {
            if (field.getType().getName().startsWith("data.")) {
                return false;
            }
        }
        return true;
    }
}
