package CO3.patterns;

import CO1.models.Booking;
import CO1.type.StationId;
import CO1.type.UserId;
import CO1.type.VehicleId;
import CO3.services.BookingService;

/**
 * Facade pattern offering one simple entry point for the multi-step booking flow
 * (slot allocation + tariff calculation + state transition + event publication + persistence).
 */
public final class ChargingFacade {

    private final BookingService bookingService;

    public ChargingFacade(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    public Booking quickBook(
        UserId userId,
        VehicleId vehicleId,
        StationId stationId,
        int durationHours,
        String tariffLabel
    ) {
        return bookingService.createBooking(userId, vehicleId, stationId, durationHours, tariffLabel);
    }
}
