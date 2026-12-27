package data;

import CO1.models.Booking;
import CO1.models.ChargingSession;
import CO1.models.ChargingSlot;
import CO1.models.ChargingStation;
import CO1.models.Payment;
import CO1.models.User;
import CO1.models.Vehicle;
import CO1.type.BookingId;
import CO1.type.BookingState;
import CO1.type.ChargingStatus;
import CO1.type.ConnectorType;
import CO1.type.EnergyReading;
import CO1.type.Money;
import CO1.type.PaymentId;
import CO1.type.PaymentMethod;
import CO1.type.PaymentStatus;
import CO1.type.RangePrediction;
import CO1.type.Role;
import CO1.type.SessionId;
import CO1.type.SpotId;
import CO1.type.StationId;
import CO1.type.TicketId;
import CO1.type.UserId;
import CO1.type.VehicleId;
import CO3.ports.BookingRepository;
import CO3.ports.PaymentRepository;
import CO3.ports.SessionRepository;
import CO3.ports.StationRepository;
import CO3.ports.UserRepository;
import CO3.ports.VehicleRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Infrastructure adapter layer persisting all EV Charging Management entities in CSV files
 * inside data/storage/.
 *
 * Implements the CO3 domain repository ports so zero CSV imports leak into CO1, CO2, or CO3.
 */
public final class CSVStorage {

    public static final Path STORAGE_DIR = Path.of("data", "storage");

    private CSVStorage() {
    }

    public static void ensureDir() {
        try {
            Files.createDirectories(STORAGE_DIR);
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot create data/storage directory.", ex);
        }
    }

    public static List<List<String>> readRows(Path file) {
        ensureDir();
        if (!Files.exists(file)) {
            return List.of();
        }
        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            List<List<String>> rows = new ArrayList<>();
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (!line.isEmpty()) {
                    rows.add(parseCsvLine(line));
                }
            }
            return rows;
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read CSV file: " + file, ex);
        }
    }

    public static void writeRows(Path file, List<String> header, List<List<String>> rows) {
        ensureDir();
        List<String> output = new ArrayList<>();
        output.add(String.join(",", header));
        for (List<String> row : rows) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < row.size(); i++) {
                if (i > 0) {
                    sb.append(",");
                }
                sb.append(escape(row.get(i)));
            }
            output.add(sb.toString());
        }
        try {
            Files.write(file, output, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to write CSV file: " + file, ex);
        }
    }

    private static String escape(String raw) {
        String safe = "";
        if (raw != null) {
            safe = raw;
        }
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }

    private static List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        int i = 0;
        while (i < line.length()) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i = i + 1;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(ch);
                }
            } else {
                if (ch == '"') {
                    inQuotes = true;
                } else if (ch == ',') {
                    fields.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(ch);
                }
            }
            i = i + 1;
        }
        fields.add(current.toString());
        return fields;
    }

    public static final class CsvUserRepository implements UserRepository {
        private static final Path FILE = STORAGE_DIR.resolve("users.csv");
        private static final List<String> HEADER = List.of(
            "id", "username", "fullName", "email", "phone", "passwordHash", "role", "createdAt"
        );
        private final Map<UserId, User> cache = new LinkedHashMap<>();

        public CsvUserRepository() {
            load();
        }

        private void load() {
            for (List<String> r : readRows(FILE)) {
                if (r.size() >= 8) {
                    User u = new User(
                        new UserId(r.get(0)),
                        r.get(1),
                        r.get(2),
                        r.get(3),
                        r.get(4),
                        r.get(5),
                        Role.valueOf(r.get(6)),
                        LocalDateTime.parse(r.get(7))
                    );
                    cache.put(u.id(), u);
                }
            }
        }

        private void persist() {
            List<List<String>> rows = new ArrayList<>();
            for (User u : cache.values()) {
                rows.add(List.of(
                    u.id().value(),
                    u.username(),
                    u.fullName(),
                    u.email(),
                    u.phone(),
                    u.passwordHash(),
                    u.role().name(),
                    u.createdAt().toString()
                ));
            }
            writeRows(FILE, HEADER, rows);
        }

        @Override
        public void save(User user) {
            cache.put(user.id(), user);
            persist();
        }

        @Override
        public Optional<User> findById(UserId id) {
            return Optional.ofNullable(cache.get(id));
        }

        @Override
        public Optional<User> findByUsername(String username) {
            String key = username.trim().toLowerCase();
            for (User u : cache.values()) {
                if (u.username().equals(key)) {
                    return Optional.of(u);
                }
            }
            return Optional.empty();
        }

        @Override
        public List<User> findAll() {
            return List.copyOf(cache.values());
        }
    }

    public static final class CsvVehicleRepository implements VehicleRepository {
        private static final Path FILE = STORAGE_DIR.resolve("vehicles.csv");
        private static final List<String> HEADER = List.of(
            "id", "ownerId", "registrationNumber", "brand", "model",
            "batteryCapacityKwh", "efficiencyKmPerKwh", "preferredConnector", "currentBatteryPercent"
        );
        private final Map<VehicleId, Vehicle> cache = new LinkedHashMap<>();

        public CsvVehicleRepository() {
            load();
        }

        private void load() {
            for (List<String> r : readRows(FILE)) {
                if (r.size() >= 9) {
                    Vehicle v = new Vehicle(
                        new VehicleId(r.get(0)),
                        new UserId(r.get(1)),
                        r.get(2),
                        r.get(3),
                        r.get(4),
                        Double.parseDouble(r.get(5)),
                        Double.parseDouble(r.get(6)),
                        ConnectorType.valueOf(r.get(7)),
                        Integer.parseInt(r.get(8))
                    );
                    cache.put(v.id(), v);
                }
            }
        }

        private void persist() {
            List<List<String>> rows = new ArrayList<>();
            for (Vehicle v : cache.values()) {
                rows.add(List.of(
                    v.id().value(),
                    v.ownerId().value(),
                    v.registrationNumber(),
                    v.brand(),
                    v.model(),
                    String.valueOf(v.batteryCapacityKwh()),
                    String.valueOf(v.efficiencyKmPerKwh()),
                    v.preferredConnector().name(),
                    String.valueOf(v.currentBatteryPercent())
                ));
            }
            writeRows(FILE, HEADER, rows);
        }

        @Override
        public void save(Vehicle vehicle) {
            cache.put(vehicle.id(), vehicle.snapshot());
            persist();
        }

        @Override
        public Optional<Vehicle> findById(VehicleId id) {
            Vehicle v = cache.get(id);
            if (v == null) {
                return Optional.empty();
            }
            return Optional.of(v.snapshot());
        }

        @Override
        public List<Vehicle> findByOwner(UserId ownerId) {
            List<Vehicle> result = new ArrayList<>();
            for (Vehicle v : cache.values()) {
                if (v.ownerId().equals(ownerId)) {
                    result.add(v.snapshot());
                }
            }
            return result;
        }

        @Override
        public List<Vehicle> findAll() {
            List<Vehicle> result = new ArrayList<>();
            for (Vehicle v : cache.values()) {
                result.add(v.snapshot());
            }
            return result;
        }
    }

    public static final class CsvStationRepository implements StationRepository {
        private static final Path STATIONS_FILE = STORAGE_DIR.resolve("stations.csv");
        private static final Path SLOTS_FILE = STORAGE_DIR.resolve("slots.csv");
        private static final List<String> STATION_HEADER = List.of(
            "id", "name", "location", "ratePaise", "currency", "active"
        );
        private static final List<String> SLOT_HEADER = List.of(
            "spotId", "stationId", "slotNumber", "connectorType", "powerKw", "statusCode", "statusDetail"
        );
        private final Map<StationId, ChargingStation> cache = new LinkedHashMap<>();

        public CsvStationRepository() {
            load();
        }

        private void load() {
            Map<StationId, List<ChargingSlot>> slotsByStation = new LinkedHashMap<>();
            for (List<String> r : readRows(SLOTS_FILE)) {
                if (r.size() >= 7) {
                    StationId stId = new StationId(r.get(1));
                    ChargingStatus status = ChargingStatus.fromCode(r.get(5), r.get(6));
                    ChargingSlot slot = new ChargingSlot(
                        new SpotId(r.get(0)),
                        stId,
                        Integer.parseInt(r.get(2)),
                        ConnectorType.valueOf(r.get(3)),
                        Integer.parseInt(r.get(4)),
                        status
                    );
                    slotsByStation.computeIfAbsent(stId, ignored -> new ArrayList<>()).add(slot);
                }
            }

            for (List<String> r : readRows(STATIONS_FILE)) {
                if (r.size() >= 6) {
                    StationId stId = new StationId(r.get(0));
                    List<ChargingSlot> stSlots = slotsByStation.get(stId);
                    if (stSlots != null && !stSlots.isEmpty()) {
                        ChargingStation station = new ChargingStation(
                            stId,
                            r.get(1),
                            r.get(2),
                            Money.ofPaise(Long.parseLong(r.get(3)), r.get(4)),
                            Boolean.parseBoolean(r.get(5)),
                            stSlots
                        );
                        cache.put(stId, station);
                    }
                }
            }
        }

        private void persist() {
            List<List<String>> stationRows = new ArrayList<>();
            List<List<String>> slotRows = new ArrayList<>();
            for (ChargingStation st : cache.values()) {
                stationRows.add(List.of(
                    st.id().value(),
                    st.name(),
                    st.location(),
                    String.valueOf(st.ratePerHour().paise()),
                    st.ratePerHour().currency(),
                    String.valueOf(st.isActive())
                ));
                for (ChargingSlot slot : st.slots()) {
                    slotRows.add(List.of(
                        slot.spotId().value(),
                        slot.stationId().value(),
                        String.valueOf(slot.slotNumber()),
                        slot.connectorType().name(),
                        String.valueOf(slot.powerKw()),
                        slot.status().code(),
                        extractStatusDetail(slot.status())
                    ));
                }
            }
            writeRows(STATIONS_FILE, STATION_HEADER, stationRows);
            writeRows(SLOTS_FILE, SLOT_HEADER, slotRows);
        }

        private String extractStatusDetail(ChargingStatus status) {
            if (status instanceof ChargingStatus.Reserved res) {
                return res.bookingId().value();
            }
            if (status instanceof ChargingStatus.Occupied occ) {
                return occ.bookingId().value();
            }
            if (status instanceof ChargingStatus.UnderMaintenance maint) {
                return maint.reason();
            }
            return "";
        }

        @Override
        public void save(ChargingStation station) {
            cache.put(station.id(), station);
            persist();
        }

        @Override
        public Optional<ChargingStation> findById(StationId id) {
            return Optional.ofNullable(cache.get(id));
        }

        @Override
        public List<ChargingStation> findAll() {
            return List.copyOf(cache.values());
        }
    }

    public static final class CsvBookingRepository implements BookingRepository {
        private static final Path FILE = STORAGE_DIR.resolve("bookings.csv");
        private static final List<String> HEADER = List.of(
            "id", "ticketId", "userId", "vehicleId", "stationId", "spotId",
            "durationHours", "tariffLabel", "totalPaise", "currency", "state", "createdAt"
        );
        private final Map<BookingId, Booking> cache = new LinkedHashMap<>();

        public CsvBookingRepository() {
            load();
        }

        private void load() {
            for (List<String> r : readRows(FILE)) {
                if (r.size() >= 12) {
                    Booking b = new Booking(
                        new BookingId(r.get(0)),
                        new TicketId(r.get(1)),
                        new UserId(r.get(2)),
                        new VehicleId(r.get(3)),
                        new StationId(r.get(4)),
                        new SpotId(r.get(5)),
                        Integer.parseInt(r.get(6)),
                        r.get(7),
                        Money.ofPaise(Long.parseLong(r.get(8)), r.get(9)),
                        BookingState.valueOf(r.get(10)),
                        LocalDateTime.parse(r.get(11))
                    );
                    cache.put(b.id(), b);
                }
            }
        }

        private void persist() {
            List<List<String>> rows = new ArrayList<>();
            for (Booking b : cache.values()) {
                rows.add(List.of(
                    b.id().value(),
                    b.ticketId().value(),
                    b.userId().value(),
                    b.vehicleId().value(),
                    b.stationId().value(),
                    b.spotId().value(),
                    String.valueOf(b.durationHours()),
                    b.tariffLabel(),
                    String.valueOf(b.totalAmount().paise()),
                    b.totalAmount().currency(),
                    b.state().name(),
                    b.createdAt().toString()
                ));
            }
            writeRows(FILE, HEADER, rows);
        }

        @Override
        public void save(Booking booking) {
            cache.put(booking.id(), booking);
            persist();
        }

        @Override
        public Optional<Booking> findById(BookingId id) {
            return Optional.ofNullable(cache.get(id));
        }

        @Override
        public List<Booking> findByUser(UserId userId) {
            List<Booking> result = new ArrayList<>();
            for (Booking b : cache.values()) {
                if (b.userId().equals(userId)) {
                    result.add(b);
                }
            }
            return result;
        }

        @Override
        public List<Booking> findAll() {
            return List.copyOf(cache.values());
        }
    }

    public static final class CsvPaymentRepository implements PaymentRepository {
        private static final Path FILE = STORAGE_DIR.resolve("payments.csv");
        private static final List<String> HEADER = List.of(
            "id", "bookingId", "userId", "amountPaise", "currency", "method", "status", "referenceCode", "paidAt"
        );
        private final Map<PaymentId, Payment> cache = new LinkedHashMap<>();

        public CsvPaymentRepository() {
            load();
        }

        private void load() {
            for (List<String> r : readRows(FILE)) {
                if (r.size() >= 9) {
                    Payment p = new Payment(
                        new PaymentId(r.get(0)),
                        new BookingId(r.get(1)),
                        new UserId(r.get(2)),
                        Money.ofPaise(Long.parseLong(r.get(3)), r.get(4)),
                        PaymentMethod.valueOf(r.get(5)),
                        PaymentStatus.valueOf(r.get(6)),
                        r.get(7),
                        LocalDateTime.parse(r.get(8))
                    );
                    cache.put(p.id(), p);
                }
            }
        }

        private void persist() {
            List<List<String>> rows = new ArrayList<>();
            for (Payment p : cache.values()) {
                rows.add(List.of(
                    p.id().value(),
                    p.bookingId().value(),
                    p.userId().value(),
                    String.valueOf(p.amount().paise()),
                    p.amount().currency(),
                    p.method().name(),
                    p.status().name(),
                    p.referenceCode(),
                    p.paidAt().toString()
                ));
            }
            writeRows(FILE, HEADER, rows);
        }

        @Override
        public void save(Payment payment) {
            cache.put(payment.id(), payment);
            persist();
        }

        @Override
        public Optional<Payment> findByBooking(BookingId bookingId) {
            for (Payment p : cache.values()) {
                if (p.bookingId().equals(bookingId)) {
                    return Optional.of(p);
                }
            }
            return Optional.empty();
        }

        @Override
        public List<Payment> findByUser(UserId userId) {
            List<Payment> result = new ArrayList<>();
            for (Payment p : cache.values()) {
                if (p.userId().equals(userId)) {
                    result.add(p);
                }
            }
            return result;
        }

        @Override
        public List<Payment> findAll() {
            return List.copyOf(cache.values());
        }
    }

    public static final class CsvSessionRepository implements SessionRepository {
        private static final Path FILE = STORAGE_DIR.resolve("sessions.csv");
        private static final List<String> HEADER = List.of(
            "id", "bookingId", "userId", "vehicleId", "stationId",
            "startBattery", "endBattery", "kwhDelivered", "durationMinutes",
            "peakPowerKw", "estimatedRangeKm", "efficiencyKmPerKwh", "recommendation", "completedAt"
        );
        private final Map<SessionId, ChargingSession> cache = new LinkedHashMap<>();

        public CsvSessionRepository() {
            load();
        }

        private void load() {
            for (List<String> r : readRows(FILE)) {
                if (r.size() >= 14) {
                    EnergyReading reading = new EnergyReading(
                        Double.parseDouble(r.get(7)),
                        Integer.parseInt(r.get(8)),
                        Integer.parseInt(r.get(9))
                    );
                    RangePrediction prediction = new RangePrediction(
                        Integer.parseInt(r.get(6)),
                        Double.parseDouble(r.get(10)),
                        Double.parseDouble(r.get(11)),
                        r.get(12)
                    );
                    ChargingSession session = new ChargingSession(
                        new SessionId(r.get(0)),
                        new BookingId(r.get(1)),
                        new UserId(r.get(2)),
                        new VehicleId(r.get(3)),
                        new StationId(r.get(4)),
                        Integer.parseInt(r.get(5)),
                        Integer.parseInt(r.get(6)),
                        reading,
                        prediction,
                        LocalDateTime.parse(r.get(13))
                    );
                    cache.put(session.id(), session);
                }
            }
        }

        private void persist() {
            List<List<String>> rows = new ArrayList<>();
            for (ChargingSession s : cache.values()) {
                rows.add(List.of(
                    s.id().value(),
                    s.bookingId().value(),
                    s.userId().value(),
                    s.vehicleId().value(),
                    s.stationId().value(),
                    String.valueOf(s.startBatteryPercent()),
                    String.valueOf(s.endBatteryPercent()),
                    String.valueOf(s.energyReading().kwhDelivered()),
                    String.valueOf(s.energyReading().durationMinutes()),
                    String.valueOf(s.energyReading().peakPowerKw()),
                    String.valueOf(s.rangePrediction().estimatedRangeKm()),
                    String.valueOf(s.rangePrediction().efficiencyKmPerKwh()),
                    s.rangePrediction().recommendation(),
                    s.completedAt().toString()
                ));
            }
            writeRows(FILE, HEADER, rows);
        }

        @Override
        public void save(ChargingSession session) {
            cache.put(session.id(), session);
            persist();
        }

        @Override
        public Optional<ChargingSession> findByBooking(BookingId bookingId) {
            for (ChargingSession s : cache.values()) {
                if (s.bookingId().equals(bookingId)) {
                    return Optional.of(s);
                }
            }
            return Optional.empty();
        }

        @Override
        public List<ChargingSession> findByUser(UserId userId) {
            List<ChargingSession> result = new ArrayList<>();
            for (ChargingSession s : cache.values()) {
                if (s.userId().equals(userId)) {
                    result.add(s);
                }
            }
            return result;
        }

        @Override
        public List<ChargingSession> findAll() {
            return List.copyOf(cache.values());
        }
    }
}
