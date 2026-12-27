package CO3.services;

import CO1.conditions.DomainException;
import CO1.conditions.Invariants;
import CO1.models.Booking;
import CO1.models.ChargingSession;
import CO1.models.ChargingSlot;
import CO1.models.ChargingStation;
import CO1.models.Vehicle;
import CO1.type.BookingId;
import CO1.type.BookingState;
import CO1.type.EnergyReading;
import CO1.type.RangePrediction;
import CO1.type.SessionId;
import CO1.type.UserId;
import CO3.ports.SessionRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Completes a charging session, updates the vehicle's battery percentage,
 * computes energy delivered, and predicts realistic remaining driving range.
 */
public final class RangePredictionService {

    private final SessionRepository sessionRepository;
    private final BookingService bookingService;
    private final VehicleService vehicleService;
    private final StationService stationService;
    private final PaymentService paymentService;

    public RangePredictionService(
        SessionRepository sessionRepository,
        BookingService bookingService,
        VehicleService vehicleService,
        StationService stationService,
        PaymentService paymentService
    ) {
        this.sessionRepository = Invariants.requireNonNull(sessionRepository, "sessionRepository");
        this.bookingService = Invariants.requireNonNull(bookingService, "bookingService");
        this.vehicleService = Invariants.requireNonNull(vehicleService, "vehicleService");
        this.stationService = Invariants.requireNonNull(stationService, "stationService");
        this.paymentService = Invariants.requireNonNull(paymentService, "paymentService");
    }

    public ChargingSession completeSessionAndPredictRange(UserId userId, BookingId bookingId) {
        Booking booking = bookingService.requireBooking(bookingId);
        Invariants.check(booking.userId().equals(userId), "You can only complete your own booking.");
        Invariants.check(
            booking.state() == BookingState.CONFIRMED || booking.state() == BookingState.CHARGING,
            "Booking " + bookingId + " is already " + booking.state() + "."
        );
        Invariants.check(
            paymentService.isBookingPaid(bookingId),
            "Please complete payment for " + bookingId + " before finishing the session."
        );

        Vehicle vehicle = vehicleService.findById(booking.vehicleId())
            .orElseThrow(() -> new DomainException("Vehicle not found for booking."));
        ChargingStation station = stationService.requireStation(booking.stationId());
        int slotPowerKw = findSlotPower(station, booking);

        int startBattery = vehicle.currentBatteryPercent();
        double maxDeliverableKwh = slotPowerKw * booking.durationHours() * 0.85;
        double remainingCapacityKwh = vehicle.batteryCapacityKwh() * ((100 - startBattery) / 100.0);
        double actualKwh = Math.min(maxDeliverableKwh, remainingCapacityKwh);
        if (actualKwh < 0.0) {
            actualKwh = 0.0;
        }

        int addedPercent = (int) Math.round((actualKwh / vehicle.batteryCapacityKwh()) * 100.0);
        int endBattery = Math.min(100, startBattery + addedPercent);
        if (endBattery < startBattery) {
            endBattery = startBattery;
        }

        vehicleService.updateBattery(vehicle, endBattery);
        bookingService.markCompleted(booking);

        double estimatedRangeKm = (vehicle.batteryCapacityKwh() * (endBattery / 100.0))
            * vehicle.efficiencyKmPerKwh();
        String recommendation = buildRecommendation(endBattery, estimatedRangeKm);

        EnergyReading reading = new EnergyReading(
            roundTwoDecimals(actualKwh),
            booking.durationHours() * 60,
            slotPowerKw
        );
        RangePrediction prediction = new RangePrediction(
            endBattery,
            roundTwoDecimals(estimatedRangeKm),
            vehicle.efficiencyKmPerKwh(),
            recommendation
        );

        int seq = sessionRepository.findAll().size() + 1;
        ChargingSession session = new ChargingSession(
            new SessionId(String.format("SES-%04d", seq)),
            booking.id(),
            userId,
            vehicle.id(),
            station.id(),
            startBattery,
            endBattery,
            reading,
            prediction,
            LocalDateTime.now()
        );
        sessionRepository.save(session);
        return session;
    }

    public List<ChargingSession> getSessionsForUser(UserId userId) {
        return sessionRepository.findByUser(userId);
    }

    public List<ChargingSession> listAllSessions() {
        return sessionRepository.findAll();
    }

    private int findSlotPower(ChargingStation station, Booking booking) {
        for (ChargingSlot slot : station.slots()) {
            if (slot.spotId().equals(booking.spotId())) {
                return slot.powerKw();
            }
        }
        return 22;
    }

    private String buildRecommendation(int batteryPercent, double rangeKm) {
        if (batteryPercent >= 80) {
            return String.format("Ready for long trips (plan next stop near %.0f km).", rangeKm * 0.75);
        }
        if (batteryPercent >= 50) {
            return String.format("Comfortable for city and highway driving (%.0f km buffer).", rangeKm * 0.70);
        }
        return "Consider a top-up charge before long highway travel.";
    }

    private double roundTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
