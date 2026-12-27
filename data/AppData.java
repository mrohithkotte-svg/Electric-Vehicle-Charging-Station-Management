package data;

import CO1.models.Booking;
import CO1.models.ChargingStation;
import CO1.models.Payment;
import CO1.models.User;
import CO1.models.Vehicle;
import CO1.type.BookingId;
import CO1.type.BookingState;
import CO1.type.ConnectorType;
import CO1.type.Money;
import CO1.type.PaymentId;
import CO1.type.PaymentMethod;
import CO1.type.PaymentStatus;
import CO1.type.Role;
import CO1.type.StationId;
import CO1.type.TicketId;
import CO1.type.UserId;
import CO1.type.VehicleId;
import CO3.patterns.StationBuilder;
import CO3.ports.BookingRepository;
import CO3.ports.PaymentRepository;
import CO3.ports.SessionRepository;
import CO3.ports.StationRepository;
import CO3.ports.UserRepository;
import CO3.ports.VehicleRepository;
import CO3.services.AuthService;

import java.time.LocalDateTime;

/**
 * Central CSV-backed data holder wired into Main.java (the composition root).
 * Seeds realistic sample accounts, vehicles, stations, slots, bookings, and payments
 * on first launch so every dashboard screen works immediately.
 */
public final class AppData {

    private final UserRepository users;
    private final VehicleRepository vehicles;
    private final StationRepository stations;
    private final BookingRepository bookings;
    private final PaymentRepository payments;
    private final SessionRepository sessions;

    public AppData() {
        CSVStorage.ensureDir();
        this.users = new CSVStorage.CsvUserRepository();
        this.vehicles = new CSVStorage.CsvVehicleRepository();
        this.stations = new CSVStorage.CsvStationRepository();
        this.bookings = new CSVStorage.CsvBookingRepository();
        this.payments = new CSVStorage.CsvPaymentRepository();
        this.sessions = new CSVStorage.CsvSessionRepository();
        seedIfEmpty();
    }

    private void seedIfEmpty() {
        if (users.findAll().isEmpty()) {
            users.save(new User(
                new UserId("U-ADMIN"),
                "admin",
                "System Admin",
                "admin@evcharge.local",
                "9876500001",
                AuthService.hashPassword("admin123"),
                Role.ADMIN,
                LocalDateTime.now().minusDays(30)
            ));
            users.save(new User(
                new UserId("U-0001"),
                "mini",
                "Mini Sharma",
                "mini@evcharge.local",
                "9876501234",
                AuthService.hashPassword("mini123"),
                Role.CUSTOMER,
                LocalDateTime.now().minusDays(10)
            ));
            users.save(new User(
                new UserId("U-0002"),
                "arjun",
                "Arjun Rao",
                "arjun@evcharge.local",
                "9876505678",
                AuthService.hashPassword("arjun123"),
                Role.CUSTOMER,
                LocalDateTime.now().minusDays(5)
            ));
        }

        if (vehicles.findAll().isEmpty()) {
            vehicles.save(new Vehicle(
                new VehicleId("EV-001"),
                new UserId("U-0001"),
                "AP16EV1024",
                "Tata",
                "Nexon EV Max",
                40.5,
                7.6,
                ConnectorType.CCS2_DC,
                38
            ));
            vehicles.save(new Vehicle(
                new VehicleId("EV-002"),
                new UserId("U-0002"),
                "TS09EV4501",
                "MG",
                "ZS EV",
                50.3,
                7.4,
                ConnectorType.TYPE2_AC,
                52
            ));
        }

        if (stations.findAll().isEmpty()) {
            ChargingStation st1 = new StationBuilder()
                .id(new StationId("ST-01"))
                .name("Central Charge Hub")
                .location("City Centre")
                .ratePerHour(Money.fromRupees(80))
                .addAcSlot()
                .addAcSlot()
                .addDcFastSlot()
                .addDcHyperSlot()
                .build();

            ChargingStation st2 = new StationBuilder()
                .id(new StationId("ST-02"))
                .name("Green Point Campus")
                .location("University Road")
                .ratePerHour(Money.fromRupees(65))
                .addAcSlot()
                .addDcFastSlot()
                .addDcFastSlot()
                .build();

            ChargingStation st3 = new StationBuilder()
                .id(new StationId("ST-03"))
                .name("Highway Express Hub")
                .location("NH-16 Service Road")
                .ratePerHour(Money.fromRupees(110))
                .addDcFastSlot()
                .addDcHyperSlot()
                .build();

            stations.save(st1);
            stations.save(st2);
            stations.save(st3);
        }

        if (bookings.findAll().isEmpty()) {
            ChargingStation st1 = stations.findById(new StationId("ST-01")).orElse(null);
            if (st1 != null) {
                BookingId demoBookingId = new BookingId("BK-0001");
                st1.reserveSlot(st1.slots().get(2).spotId(), demoBookingId);
                stations.save(st1);
                Booking demoBooking = new Booking(
                    demoBookingId,
                    new TicketId("TK-0001"),
                    new UserId("U-0001"),
                    new VehicleId("EV-001"),
                    st1.id(),
                    st1.slots().get(2).spotId(),
                    2,
                    "STANDARD",
                    Money.fromRupees(160),
                    BookingState.CONFIRMED,
                    LocalDateTime.now().minusHours(1)
                );
                bookings.save(demoBooking);
                payments.save(new Payment(
                    new PaymentId("PAY-0001"),
                    demoBookingId,
                    new UserId("U-0001"),
                    Money.fromRupees(160),
                    PaymentMethod.UPI,
                    PaymentStatus.PAID,
                    "TXN-UPI-SEED-BK01",
                    LocalDateTime.now().minusMinutes(50)
                ));
            }
        }
    }

    public UserRepository users() {
        return users;
    }

    public VehicleRepository vehicles() {
        return vehicles;
    }

    public StationRepository stations() {
        return stations;
    }

    public BookingRepository bookings() {
        return bookings;
    }

    public PaymentRepository payments() {
        return payments;
    }

    public SessionRepository sessions() {
        return sessions;
    }
}
