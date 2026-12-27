package CO3.services;

import CO1.conditions.DomainException;
import CO1.conditions.Invariants;
import CO1.models.Booking;
import CO1.models.ChargingSlot;
import CO1.models.ChargingStation;
import CO1.models.Vehicle;
import CO1.type.BookingId;
import CO1.type.BookingState;
import CO1.type.Money;
import CO1.type.StationId;
import CO1.type.TicketId;
import CO1.type.UserId;
import CO1.type.VehicleId;
import CO2.contracts.SpotAllocator;
import CO3.patterns.BookingCommand;
import CO3.patterns.BookingStateMachine;
import CO3.patterns.ChargingEventBus;
import CO3.patterns.TariffStrategies;
import CO3.ports.BookingRepository;
import CO3.ports.TariffStrategy;
import CO3.ports.VehicleRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Core booking service combining CO1 invariants, CO2 SpotAllocator contract,
 * CO3 TariffStrategy, BookingStateMachine, ChargingEventBus, and BookingCommand.
 */
public final class BookingService {

    private final BookingRepository bookingRepository;
    private final VehicleRepository vehicleRepository;
    private final StationService stationService;
    private final SpotAllocator spotAllocator;
    private final ChargingEventBus eventBus;
    private final BookingCommand commandLog;

    public BookingService(
        BookingRepository bookingRepository,
        VehicleRepository vehicleRepository,
        StationService stationService,
        SpotAllocator spotAllocator,
        ChargingEventBus eventBus,
        BookingCommand commandLog
    ) {
        this.bookingRepository = Invariants.requireNonNull(bookingRepository, "bookingRepository");
        this.vehicleRepository = Invariants.requireNonNull(vehicleRepository, "vehicleRepository");
        this.stationService = Invariants.requireNonNull(stationService, "stationService");
        this.spotAllocator = Invariants.requireNonNull(spotAllocator, "spotAllocator");
        this.eventBus = Invariants.requireNonNull(eventBus, "eventBus");
        this.commandLog = Invariants.requireNonNull(commandLog, "commandLog");
    }

    public Booking createBooking(
        UserId userId,
        VehicleId vehicleId,
        StationId stationId,
        int durationHours,
        String tariffLabel
    ) {
        Invariants.requireNonNull(userId, "userId");
        Invariants.requireNonNull(vehicleId, "vehicleId");
        Invariants.requireNonNull(stationId, "stationId");
        Invariants.requireRange(durationHours, 1, 24, "durationHours");

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
            .orElseThrow(() -> new DomainException("Vehicle not found: " + vehicleId));
        Invariants.check(
            vehicle.ownerId().equals(userId),
            "You can only book charging slots for your own vehicles."
        );

        ChargingStation station = stationService.requireStation(stationId);
        Invariants.check(station.isActive(), "Selected station is currently inactive.");

        Optional<ChargingSlot> chosenOpt = spotAllocator.allocate(station, vehicle.preferredConnector());
        if (chosenOpt.isEmpty()) {
            throw new DomainException("No available charging slots at " + station.name() + ".");
        }
        ChargingSlot chosen = chosenOpt.get();

        String cleanTariff = Invariants.requireNonBlank(tariffLabel, "tariffLabel").toUpperCase();
        TariffStrategy strategy = TariffStrategies.byLabel(cleanTariff);
        Money totalAmount = strategy.calculate(station.ratePerHour(), durationHours);

        int seq = nextSequence();
        BookingId bookingId = new BookingId(String.format("BK-%04d", seq));
        TicketId ticketId = new TicketId(String.format("TK-%04d", seq));

        station.reserveSlot(chosen.spotId(), bookingId);
        stationService.saveStation(station);

        Booking booking = new Booking(
            bookingId,
            ticketId,
            userId,
            vehicleId,
            stationId,
            chosen.spotId(),
            durationHours,
            cleanTariff,
            totalAmount,
            BookingState.CONFIRMED,
            LocalDateTime.now()
        );
        bookingRepository.save(booking);

        String summary = "Booked " + bookingId + " (" + chosen.spotId() + ") at " + station.name()
            + " for " + totalAmount.format();
        commandLog.run("BOOK", () -> summary);
        eventBus.publish("BOOKING_CONFIRMED", summary);
        return booking;
    }

    public void markCompleted(Booking booking) {
        BookingStateMachine.transition(booking, BookingState.COMPLETED);
        bookingRepository.save(booking);
        ChargingStation station = stationService.requireStation(booking.stationId());
        station.releaseSlot(booking.spotId());
        stationService.saveStation(station);
        eventBus.publish("SESSION_COMPLETED", "Completed " + booking.id() + " and released " + booking.spotId());
    }

    public void cancelBooking(BookingId bookingId, UserId requesterId) {
        Booking booking = requireBooking(bookingId);
        Invariants.check(booking.userId().equals(requesterId), "You can only cancel your own booking.");
        BookingStateMachine.transition(booking, BookingState.CANCELLED);
        bookingRepository.save(booking);

        ChargingStation station = stationService.requireStation(booking.stationId());
        station.releaseSlot(booking.spotId());
        stationService.saveStation(station);

        String msg = "Cancelled " + booking.id() + ", slot " + booking.spotId() + " released.";
        commandLog.run("CANCEL", () -> msg);
        eventBus.publish("BOOKING_CANCELLED", msg);
    }

    public List<Booking> getBookingsForUser(UserId userId) {
        return bookingRepository.findByUser(userId);
    }

    public List<Booking> listAllBookings() {
        return bookingRepository.findAll();
    }

    public Optional<Booking> findById(BookingId bookingId) {
        return bookingRepository.findById(bookingId);
    }

    public Booking requireBooking(BookingId bookingId) {
        return bookingRepository.findById(bookingId)
            .orElseThrow(() -> new DomainException("Booking not found: " + bookingId));
    }

    public String allocatorName() {
        return spotAllocator.strategyName();
    }

    private int nextSequence() {
        int seq = bookingRepository.findAll().size() + 1;
        while (bookingRepository.findById(new BookingId(String.format("BK-%04d", seq))).isPresent()) {
            seq = seq + 1;
        }
        return seq;
    }
}
