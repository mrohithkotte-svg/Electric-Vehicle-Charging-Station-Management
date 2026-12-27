import CO1.conditions.DomainException;
import CO1.models.Booking;
import CO1.models.ChargingSession;
import CO1.models.ChargingSlot;
import CO1.models.ChargingStation;
import CO1.models.Payment;
import CO1.models.User;
import CO1.models.Vehicle;
import CO1.service.InvariantVerificationService;
import CO1.type.BookingId;
import CO1.type.ConnectorType;
import CO1.type.Money;
import CO1.type.PaymentMethod;
import CO1.type.SpotId;
import CO1.type.StationId;
import CO1.type.VehicleId;
import CO2.allocators.FirstAvailableSpotAllocator;
import CO2.contracts.ContractViolationException;
import CO2.contracts.PaymentGateway;
import CO2.contracts.SpotAllocator;
import CO2.tests.ContractDemoService;
import CO3.analysis.ArchitectureRuleChecker;
import CO3.analysis.BlastRadiusReport;
import CO3.patterns.BookingCommand;
import CO3.patterns.ChargingEventBus;
import CO3.patterns.ChargingFacade;
import CO3.patterns.LegacyWalletAdapter;
import CO3.patterns.StationNetworkComposite;
import CO3.services.AuthService;
import CO3.services.BookingService;
import CO3.services.PaymentService;
import CO3.services.RangePredictionService;
import CO3.services.StationService;
import CO3.services.VehicleService;
import data.AppData;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

/**
 * Composition root and console application for the
 * Electric Vehicle Charging Management System (CO1, CO2, CO3).
 *
 * All data is stored persistently in CSV files under data/storage/.
 */
public final class Main {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Scanner scanner;
    private final AuthService authService;
    private final VehicleService vehicleService;
    private final StationService stationService;
    private final BookingService bookingService;
    private final ChargingFacade chargingFacade;
    private final PaymentService paymentService;
    private final RangePredictionService rangeService;
    private final ChargingEventBus eventBus;
    private final InvariantVerificationService co1Checks;
    private final ContractDemoService co2Checks;
    private final ArchitectureRuleChecker co3ArchChecks;
    private final BlastRadiusReport co3BlastReport;

    public Main() {
        this.scanner = new Scanner(System.in);

        // CO3 Composition Root: wire concrete infrastructure adapters to domain ports.
        AppData appData = new AppData();
        SpotAllocator spotAllocator = new FirstAvailableSpotAllocator();
        PaymentGateway paymentGateway = new LegacyWalletAdapter(new LegacyWalletAdapter.ExternalPaySdk());
        this.eventBus = new ChargingEventBus();
        BookingCommand commandLog = new BookingCommand();

        // Observer subscriber printing live notifications cleanly.
        this.eventBus.subscribe((type, summary) ->
            System.out.println("  [EVENT: " + type + "] " + summary)
        );

        this.authService = new AuthService(appData.users());
        this.vehicleService = new VehicleService(appData.vehicles());
        this.stationService = new StationService(appData.stations());
        this.bookingService = new BookingService(
            appData.bookings(),
            appData.vehicles(),
            stationService,
            spotAllocator,
            eventBus,
            commandLog
        );
        this.chargingFacade = new ChargingFacade(bookingService);
        this.paymentService = new PaymentService(
            appData.payments(),
            bookingService,
            paymentGateway,
            eventBus
        );
        this.rangeService = new RangePredictionService(
            appData.sessions(),
            bookingService,
            vehicleService,
            stationService,
            paymentService
        );

        this.co1Checks = new InvariantVerificationService();
        this.co2Checks = new ContractDemoService();
        this.co3ArchChecks = new ArchitectureRuleChecker();
        this.co3BlastReport = new BlastRadiusReport();
    }

    public static void main(String[] args) {
        Main app = new Main();
        if (args.length > 0 && args[0].equalsIgnoreCase("--verify")) {
            app.runVerificationSuite();
            return;
        }
        app.start();
    }

    public void start() {
        boolean running = true;
        while (running) {
            printMainBanner();
            System.out.println("  1. Login (Customer / Admin)");
            System.out.println("  2. Register New Customer Account");
            System.out.println("  3. Exit");
            System.out.print("Enter choice: ");
            String choice = scanner.nextLine().trim();

            if (choice.equals("1")) {
                handleLogin();
            } else if (choice.equals("2")) {
                handleRegister();
            } else if (choice.equals("3")) {
                System.out.println("\nThank you for using EV Charging Management System. Goodbye.");
                running = false;
            } else {
                System.out.println("\n[ERROR] Invalid choice. Please enter 1, 2, or 3.");
            }
        }
    }

    private void printMainBanner() {
        System.out.println();
        System.out.println("============================================================");
        System.out.println("        ELECTRIC VEHICLE CHARGING MANAGEMENT SYSTEM         ");
        System.out.println("============================================================");
    }

    private void handleLogin() {
        System.out.println("\n---------------- LOGIN ----------------");
        String username = readLine("Username: ");
        String password = readLine("Password: ");
        try {
            User user = authService.login(username, password);
            System.out.println("\n[OK] Signed in as " + user.fullName() + " [" + user.role() + "]");
            if (user.isAdmin()) {
                runAdminDashboard(user);
            } else {
                runCustomerDashboard(user);
            }
        } catch (DomainException | ContractViolationException ex) {
            System.out.println("\n[LOGIN FAILED] " + ex.getMessage());
        }
    }

    private void handleRegister() {
        System.out.println("\n--------- CUSTOMER REGISTRATION ---------");
        String username = readLine("Choose Username   : ");
        String fullName = readLine("Full Name         : ");
        String email = readLine("Email Address     : ");
        String phone = readLine("Phone Number      : ");
        String password = readLine("Password (min 4)  : ");
        try {
            User created = authService.registerCustomer(username, fullName, email, phone, password);
            System.out.println("\n[OK] Account created successfully!");
            System.out.println("     User ID  : " + created.id());
            System.out.println("     Username : " + created.username());
        } catch (DomainException ex) {
            System.out.println("\n[REGISTRATION FAILED] " + ex.getMessage());
        }
    }

    // =========================================================================
    //                          CUSTOMER DASHBOARD
    // =========================================================================

    private void runCustomerDashboard(User customer) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println();
            System.out.println("========== CUSTOMER DASHBOARD ==========");
            System.out.println("Welcome, " + customer.username());
            System.out.println(" 1. Register Electric Vehicle");
            System.out.println(" 2. View My Vehicles");
            System.out.println(" 3. View Charging Stations");
            System.out.println(" 4. Book Charging Slot");
            System.out.println(" 5. View My Bookings");
            System.out.println(" 6. Make Payment");
            System.out.println(" 7. View Payment History");
            System.out.println(" 8. Complete Charging Session and View Range Prediction");
            System.out.println(" 9. View My Profile");
            System.out.println("10. Logout");
            System.out.print("Enter choice: ");
            String choice = scanner.nextLine().trim();

            try {
                if (choice.equals("1")) {
                    customerRegisterVehicle(customer);
                } else if (choice.equals("2")) {
                    customerViewVehicles(customer);
                } else if (choice.equals("3")) {
                    viewChargingStations(false);
                } else if (choice.equals("4")) {
                    customerBookSlot(customer);
                } else if (choice.equals("5")) {
                    customerViewBookings(customer);
                } else if (choice.equals("6")) {
                    customerMakePayment(customer);
                } else if (choice.equals("7")) {
                    customerViewPaymentHistory(customer);
                } else if (choice.equals("8")) {
                    customerCompleteSession(customer);
                } else if (choice.equals("9")) {
                    customerViewProfile(customer);
                } else if (choice.equals("10")) {
                    System.out.println("\n[OK] Logged out from Customer Dashboard.");
                    loggedIn = false;
                } else {
                    System.out.println("\n[ERROR] Please enter a valid option (1-10).");
                }
            } catch (DomainException | ContractViolationException ex) {
                System.out.println("\n[ERROR] " + ex.getMessage());
            }
        }
    }

    private void customerRegisterVehicle(User customer) {
        System.out.println("\n--- Register Electric Vehicle ---");
        String regNo = readLine("Registration No (e.g. AP16EV9999) : ");
        String brand = readLine("Brand (e.g. Tata / MG / Hyundai)  : ");
        String model = readLine("Model (e.g. Nexon EV / ZS EV)     : ");
        double capacity = readDouble("Battery Capacity (kWh)            : ");
        double efficiency = readDouble("Efficiency (km per kWh, e.g. 7.5) : ");
        ConnectorType connector = promptConnectorType();
        int batteryPct = readInt("Current Battery Percent (0-100)   : ");

        Vehicle saved = vehicleService.registerVehicle(
            customer.id(), regNo, brand, model, capacity, efficiency, connector, batteryPct
        );
        System.out.println("\n[OK] Vehicle registered successfully!");
        System.out.printf("     ID: %s | Reg: %s | Est. Range: %.1f km%n",
            saved.id(), saved.registrationNumber(), saved.estimatedCurrentRangeKm());
    }

    private void customerViewVehicles(User customer) {
        List<Vehicle> list = vehicleService.getVehiclesForOwner(customer.id());
        System.out.println("\n------------------------------- MY ELECTRIC VEHICLES -------------------------------");
        if (list.isEmpty()) {
            System.out.println("  No vehicles registered yet. Use option 1 to add your EV.");
            return;
        }
        System.out.printf("%-8s %-13s %-18s %-14s %-8s %-9s %-10s%n",
            "VehID", "Reg No", "Brand / Model", "Connector", "kWh", "Battery", "Est.Range");
        System.out.println("------------------------------------------------------------------------------------");
        for (Vehicle v : list) {
            System.out.printf("%-8s %-13s %-18s %-14s %-8.1f %-9s %.1f km%n",
                v.id(),
                v.registrationNumber(),
                v.brand() + " " + v.model(),
                v.preferredConnector().name(),
                v.batteryCapacityKwh(),
                v.currentBatteryPercent() + "%",
                v.estimatedCurrentRangeKm()
            );
        }
    }

    private void customerBookSlot(User customer) {
        List<Vehicle> myVehicles = vehicleService.getVehiclesForOwner(customer.id());
        if (myVehicles.isEmpty()) {
            System.out.println("\n[INFO] Please register an Electric Vehicle first (option 1).");
            return;
        }
        customerViewVehicles(customer);
        String vehIdInput = readLine("\nEnter Vehicle ID (e.g. EV-001): ").toUpperCase();

        viewChargingStations(false);
        String stIdInput = readLine("\nEnter Station ID (e.g. ST-01): ").toUpperCase();
        int hours = readInt("Duration in hours (1-24)      : ");

        System.out.println("Tariff Plans:");
        System.out.println("  1. STANDARD (1.00x)   2. PEAK (1.25x)   3. NIGHT (0.80x)   4. ECO (0.90x)");
        String planChoice = readLine("Select Tariff (1-4): ");
        String tariffLabel = "STANDARD";
        if (planChoice.equals("2")) {
            tariffLabel = "PEAK";
        } else if (planChoice.equals("3")) {
            tariffLabel = "NIGHT";
        } else if (planChoice.equals("4")) {
            tariffLabel = "ECO";
        }

        System.out.println("\nAllocator Strategy Active: " + bookingService.allocatorName());
        Booking booking = chargingFacade.quickBook(
            customer.id(),
            new VehicleId(vehIdInput),
            new StationId(stIdInput),
            hours,
            tariffLabel
        );
        System.out.println("\n[OK] Charging Slot Booked!");
        System.out.printf("     Booking ID : %s | Ticket ID : %s%n", booking.id(), booking.ticketId());
        System.out.printf("     Station    : %s | Spot ID   : %s%n", booking.stationId(), booking.spotId());
        System.out.printf("     Tariff     : %s | Hours     : %d%n", booking.tariffLabel(), booking.durationHours());
        System.out.printf("     Total Fare : %s | Status    : %s%n", booking.totalAmount().format(), booking.state());
    }

    private void customerViewBookings(User customer) {
        List<Booking> list = bookingService.getBookingsForUser(customer.id());
        System.out.println("\n----------------------------------------- MY BOOKINGS -----------------------------------------");
        if (list.isEmpty()) {
            System.out.println("  No bookings found yet.");
            return;
        }
        System.out.printf("%-9s %-9s %-8s %-8s %-9s %-6s %-10s %-12s %-11s %-8s%n",
            "BookID", "TicketID", "VehID", "StID", "SpotID", "Hrs", "Tariff", "Amount", "State", "Paid");
        System.out.println("-----------------------------------------------------------------------------------------------");
        for (Booking b : list) {
            String paidFlag = "NO";
            if (paymentService.isBookingPaid(b.id())) {
                paidFlag = "YES";
            }
            System.out.printf("%-9s %-9s %-8s %-8s %-9s %-6d %-10s %-12s %-11s %-8s%n",
                b.id(),
                b.ticketId(),
                b.vehicleId(),
                b.stationId(),
                b.spotId(),
                b.durationHours(),
                b.tariffLabel(),
                b.totalAmount().format(),
                b.state(),
                paidFlag
            );
        }
    }

    private void customerMakePayment(User customer) {
        customerViewBookings(customer);
        List<Booking> bookings = bookingService.getBookingsForUser(customer.id());
        if (bookings.isEmpty()) {
            return;
        }
        String bookingIdInput = readLine("\nEnter Booking ID to pay: ").toUpperCase();
        System.out.println("Payment Methods:  1. UPI   2. CARD   3. WALLET   4. NET_BANKING");
        String methodChoice = readLine("Select Method (1-4): ");
        PaymentMethod method = PaymentMethod.UPI;
        if (methodChoice.equals("2")) {
            method = PaymentMethod.CARD;
        } else if (methodChoice.equals("3")) {
            method = PaymentMethod.WALLET;
        } else if (methodChoice.equals("4")) {
            method = PaymentMethod.NET_BANKING;
        }

        Payment payment = paymentService.makePayment(customer.id(), new BookingId(bookingIdInput), method);
        System.out.println("\n[OK] Payment Successful!");
        System.out.printf("     Payment ID : %s | Booking : %s%n", payment.id(), payment.bookingId());
        System.out.printf("     Amount     : %s | Method  : %s%n", payment.amount().format(), payment.method());
        System.out.printf("     Ref Code   : %s | Status  : %s%n", payment.referenceCode(), payment.status());
    }

    private void customerViewPaymentHistory(User customer) {
        List<Payment> list = paymentService.getPaymentHistoryForUser(customer.id());
        System.out.println("\n----------------------------------- PAYMENT HISTORY -----------------------------------");
        if (list.isEmpty()) {
            System.out.println("  No payment records found.");
            return;
        }
        System.out.printf("%-10s %-9s %-12s %-12s %-8s %-20s %-16s%n",
            "PayID", "BookID", "Amount", "Method", "Status", "Reference", "Date/Time");
        System.out.println("---------------------------------------------------------------------------------------");
        for (Payment p : list) {
            System.out.printf("%-10s %-9s %-12s %-12s %-8s %-20s %-16s%n",
                p.id(),
                p.bookingId(),
                p.amount().format(),
                p.method(),
                p.status(),
                p.referenceCode(),
                p.paidAt().format(TIME_FMT)
            );
        }
    }

    private void customerCompleteSession(User customer) {
        customerViewBookings(customer);
        List<Booking> bookings = bookingService.getBookingsForUser(customer.id());
        if (bookings.isEmpty()) {
            return;
        }
        String bookingIdInput = readLine("\nEnter PAID Booking ID to complete: ").toUpperCase();
        ChargingSession session = rangeService.completeSessionAndPredictRange(
            customer.id(), new BookingId(bookingIdInput)
        );
        System.out.println("\n===== CHARGING SESSION SUMMARY & RANGE PREDICTION =====");
        System.out.printf("  Session ID         : %s (Booking: %s)%n", session.id(), session.bookingId());
        System.out.printf("  Battery Charge     : %d%% -> %d%%%n",
            session.startBatteryPercent(), session.endBatteryPercent());
        System.out.printf("  Energy Delivered   : %.2f kWh (%d mins @ %d kW)%n",
            session.energyReading().kwhDelivered(),
            session.energyReading().durationMinutes(),
            session.energyReading().peakPowerKw());
        System.out.printf("  Predicted Range    : %.2f km (efficiency: %.1f km/kWh)%n",
            session.rangePrediction().estimatedRangeKm(),
            session.rangePrediction().efficiencyKmPerKwh());
        System.out.println("  Recommendation     : " + session.rangePrediction().recommendation());
        System.out.println("=======================================================");
    }

    private void customerViewProfile(User customer) {
        int vehicleCount = vehicleService.getVehiclesForOwner(customer.id()).size();
        int bookingCount = bookingService.getBookingsForUser(customer.id()).size();
        int paymentCount = paymentService.getPaymentHistoryForUser(customer.id()).size();
        System.out.println("\n================ MY PROFILE ================");
        System.out.println("  User ID     : " + customer.id());
        System.out.println("  Username    : " + customer.username());
        System.out.println("  Full Name   : " + customer.fullName());
        System.out.println("  Email       : " + customer.email());
        System.out.println("  Phone       : " + customer.phone());
        System.out.println("  Role        : " + customer.role());
        System.out.println("  Joined      : " + customer.createdAt().format(TIME_FMT));
        System.out.println("  Vehicles    : " + vehicleCount);
        System.out.println("  Bookings    : " + bookingCount);
        System.out.println("  Payments    : " + paymentCount);
        System.out.println("============================================");
    }

    // =========================================================================
    //                            ADMIN DASHBOARD
    // =========================================================================

    private void runAdminDashboard(User admin) {
        boolean loggedIn = true;
        while (loggedIn) {
            System.out.println();
            System.out.println("=========== ADMIN DASHBOARD ============");
            System.out.println("Welcome, " + admin.username() + " (ADMIN)");
            System.out.println(" 1. Add Charging Station");
            System.out.println(" 2. View All Charging Stations & Network Capacity");
            System.out.println(" 3. Update Station Tariff / Status");
            System.out.println(" 4. Manage Charging Slots (Add / Maintenance / Release)");
            System.out.println(" 5. View All Registered Users");
            System.out.println(" 6. View All Vehicles");
            System.out.println(" 7. View All Bookings");
            System.out.println(" 8. View All Payments & Revenue Report");
            System.out.println(" 9. View All Charging Sessions");
            System.out.println("10. Logout");
            System.out.print("Enter choice: ");
            String choice = scanner.nextLine().trim();

            try {
                if (choice.equals("1")) {
                    adminAddStation();
                } else if (choice.equals("2")) {
                    viewChargingStations(true);
                } else if (choice.equals("3")) {
                    adminUpdateStation();
                } else if (choice.equals("4")) {
                    adminManageSlots();
                } else if (choice.equals("5")) {
                    adminViewUsers();
                } else if (choice.equals("6")) {
                    adminViewVehicles();
                } else if (choice.equals("7")) {
                    adminViewBookings();
                } else if (choice.equals("8")) {
                    adminViewPaymentsAndRevenue();
                } else if (choice.equals("9")) {
                    adminViewSessions();
                } else if (choice.equals("10")) {
                    System.out.println("\n[OK] Logged out from Admin Dashboard.");
                    loggedIn = false;
                } else {
                    System.out.println("\n[ERROR] Please enter a valid option (1-10).");
                }
            } catch (DomainException | ContractViolationException ex) {
                System.out.println("\n[ERROR] " + ex.getMessage());
            }
        }
    }

    private void adminAddStation() {
        System.out.println("\n--- Add New Charging Station (StationBuilder) ---");
        String name = readLine("Station Name           : ");
        String location = readLine("Location               : ");
        long rateRupees = readLong("Hourly Rate (INR)      : ");
        int acSlots = readInt("Number of AC Slots     : ");
        int dcSlots = readInt("Number of DC Fast Slots: ");

        ChargingStation st = stationService.addStation(
            name, location, Money.fromRupees(rateRupees), acSlots, dcSlots
        );
        System.out.println("\n[OK] Station created: " + st.id() + " - " + st.name()
            + " (" + st.totalSlots() + " slots, " + st.ratePerHour().format() + "/hr)");
    }

    private void adminUpdateStation() {
        viewChargingStations(false);
        String stIdInput = readLine("\nEnter Station ID to update: ").toUpperCase();
        StationId stId = new StationId(stIdInput);
        System.out.println("  1. Update Hourly Tariff   2. Set ACTIVE   3. Set INACTIVE");
        String action = readLine("Select Action: ");
        if (action.equals("1")) {
            long rupees = readLong("New Hourly Rate (INR): ");
            stationService.updateTariff(stId, Money.fromRupees(rupees));
            System.out.println("\n[OK] Tariff updated and saved to CSV.");
        } else if (action.equals("2")) {
            stationService.setStationActive(stId, true);
            System.out.println("\n[OK] Station marked ACTIVE.");
        } else if (action.equals("3")) {
            stationService.setStationActive(stId, false);
            System.out.println("\n[OK] Station marked INACTIVE.");
        } else {
            System.out.println("\n[ERROR] Invalid option.");
        }
    }

    private void adminManageSlots() {
        viewChargingStations(true);
        String stIdInput = readLine("\nEnter Station ID: ").toUpperCase();
        StationId stId = new StationId(stIdInput);
        System.out.println("  1. Add New Slot   2. Mark Slot Maintenance   3. Release Slot to Available");
        String action = readLine("Select Action: ");
        if (action.equals("1")) {
            ConnectorType connector = promptConnectorType();
            int powerKw = readInt("Power kW (3-" + connector.maxPowerKw() + "): ");
            ChargingSlot added = stationService.addSlotToStation(stId, connector, powerKw);
            System.out.println("\n[OK] Added slot " + added.spotId() + " (" + connector.displayName() + ", " + powerKw + " kW)");
        } else if (action.equals("2")) {
            String spotInput = readLine("Spot ID (e.g. ST-01-S1): ").toUpperCase();
            String reason = readLine("Maintenance reason     : ");
            stationService.setSlotMaintenance(stId, new SpotId(spotInput), reason);
            System.out.println("\n[OK] Slot " + spotInput + " marked under maintenance.");
        } else if (action.equals("3")) {
            String spotInput = readLine("Spot ID to release: ").toUpperCase();
            stationService.releaseSlot(stId, new SpotId(spotInput));
            System.out.println("\n[OK] Slot " + spotInput + " released and now AVAILABLE.");
        } else {
            System.out.println("\n[ERROR] Invalid option.");
        }
    }

    private void viewChargingStations(boolean showSlots) {
        List<ChargingStation> list = stationService.listStations();
        StationNetworkComposite.ZoneGroup cityNetwork = new StationNetworkComposite.ZoneGroup("City EV Network");

        System.out.println("\n-------------------------------- CHARGING STATIONS --------------------------------");
        if (list.isEmpty()) {
            System.out.println("  No stations available.");
            return;
        }
        System.out.printf("%-8s %-22s %-20s %-12s %-10s %-10s%n",
            "StID", "Name", "Location", "Rate/Hr", "Free/Tot", "Status");
        System.out.println("-----------------------------------------------------------------------------------");
        for (ChargingStation st : list) {
            cityNetwork.add(new StationNetworkComposite.StationLeaf(st));
            String statusLabel = "ACTIVE";
            if (!st.isActive()) {
                statusLabel = "INACTIVE";
            }
            System.out.printf("%-8s %-22s %-20s %-12s %-10s %-10s%n",
                st.id(),
                st.name(),
                st.location(),
                st.ratePerHour().format(),
                st.availableSlots() + "/" + st.totalSlots(),
                statusLabel
            );
            if (showSlots) {
                for (ChargingSlot slot : st.slots()) {
                    System.out.printf("         -> %-10s | %-14s | %3d kW | %s%n",
                        slot.spotId(),
                        slot.connectorType().name(),
                        slot.powerKw(),
                        slot.status().describe()
                    );
                }
            }
        }
        System.out.println("-----------------------------------------------------------------------------------");
        System.out.printf("  Composite Network Total: %d available / %d total slots across %d stations%n",
            cityNetwork.availableSlots(), cityNetwork.totalSlots(), list.size());
    }

    private void adminViewUsers() {
        List<User> list = authService.listAllUsers();
        System.out.println("\n------------------------------------ REGISTERED USERS ------------------------------------");
        System.out.printf("%-9s %-12s %-18s %-22s %-12s %-9s%n",
            "UserID", "Username", "Full Name", "Email", "Phone", "Role");
        System.out.println("------------------------------------------------------------------------------------------");
        for (User u : list) {
            System.out.printf("%-9s %-12s %-18s %-22s %-12s %-9s%n",
                u.id(), u.username(), u.fullName(), u.email(), u.phone(), u.role());
        }
    }

    private void adminViewVehicles() {
        List<Vehicle> list = vehicleService.listAllVehicles();
        System.out.println("\n----------------------------------- ALL VEHICLES -----------------------------------");
        if (list.isEmpty()) {
            System.out.println("  No vehicles registered.");
            return;
        }
        System.out.printf("%-8s %-9s %-13s %-18s %-13s %-8s %-9s%n",
            "VehID", "OwnerID", "Reg No", "Brand / Model", "Connector", "kWh", "Battery");
        System.out.println("------------------------------------------------------------------------------------");
        for (Vehicle v : list) {
            System.out.printf("%-8s %-9s %-13s %-18s %-13s %-8.1f %d%%%n",
                v.id(), v.ownerId(), v.registrationNumber(),
                v.brand() + " " + v.model(), v.preferredConnector().name(),
                v.batteryCapacityKwh(), v.currentBatteryPercent());
        }
    }

    private void adminViewBookings() {
        List<Booking> list = bookingService.listAllBookings();
        System.out.println("\n---------------------------------------- ALL BOOKINGS ----------------------------------------");
        if (list.isEmpty()) {
            System.out.println("  No bookings yet.");
            return;
        }
        System.out.printf("%-9s %-9s %-8s %-8s %-9s %-5s %-10s %-12s %-11s %-6s%n",
            "BookID", "UserID", "VehID", "StID", "SpotID", "Hrs", "Tariff", "Amount", "State", "Paid");
        System.out.println("----------------------------------------------------------------------------------------------");
        for (Booking b : list) {
            String paidFlag = "NO";
            if (paymentService.isBookingPaid(b.id())) {
                paidFlag = "YES";
            }
            System.out.printf("%-9s %-9s %-8s %-8s %-9s %-5d %-10s %-12s %-11s %-6s%n",
                b.id(), b.userId(), b.vehicleId(), b.stationId(), b.spotId(),
                b.durationHours(), b.tariffLabel(), b.totalAmount().format(), b.state(), paidFlag);
        }
    }

    private void adminViewPaymentsAndRevenue() {
        List<Payment> list = paymentService.listAllPayments();
        System.out.println("\n----------------------------------- ALL PAYMENTS & REVENUE -----------------------------------");
        if (list.isEmpty()) {
            System.out.println("  No payments recorded yet.");
            return;
        }
        System.out.printf("%-10s %-9s %-9s %-12s %-12s %-8s %-20s%n",
            "PayID", "BookID", "UserID", "Amount", "Method", "Status", "Reference");
        System.out.println("----------------------------------------------------------------------------------------------");
        for (Payment p : list) {
            System.out.printf("%-10s %-9s %-9s %-12s %-12s %-8s %-20s%n",
                p.id(), p.bookingId(), p.userId(), p.amount().format(),
                p.method(), p.status(), p.referenceCode());
        }
        System.out.println("----------------------------------------------------------------------------------------------");
        System.out.println("  TOTAL COLLECTED REVENUE (exact paise arithmetic): " + paymentService.totalRevenue().format());
    }

    private void adminViewSessions() {
        List<ChargingSession> list = rangeService.listAllSessions();
        System.out.println("\n---------------------------------- CHARGING SESSIONS ----------------------------------");
        if (list.isEmpty()) {
            System.out.println("  No completed charging sessions yet.");
            return;
        }
        System.out.printf("%-10s %-9s %-8s %-12s %-10s %-12s %-16s%n",
            "SessionID", "BookID", "VehID", "Battery", "Energy", "Pred.Range", "Completed");
        System.out.println("---------------------------------------------------------------------------------------");
        for (ChargingSession s : list) {
            System.out.printf("%-10s %-9s %-8s %-12s %-10s %-12s %-16s%n",
                s.id(),
                s.bookingId(),
                s.vehicleId(),
                s.startBatteryPercent() + "% -> " + s.endBatteryPercent() + "%",
                String.format("%.2f kWh", s.energyReading().kwhDelivered()),
                String.format("%.1f km", s.rangePrediction().estimatedRangeKm()),
                s.completedAt().format(TIME_FMT)
            );
        }
    }

    // =========================================================================
    //                  CO1 / CO2 / CO3 VERIFICATION SUITE
    // =========================================================================

    public void runVerificationSuite() {
        System.out.println();
        System.out.println("=========================================================================");
        System.out.println("               CO1 / CO2 / CO3 LIVE VERIFICATION SUITE                   ");
        System.out.println("=========================================================================");
        for (String line : co1Checks.runAllChecks()) {
            System.out.println(line);
        }
        System.out.println("-------------------------------------------------------------------------");
        for (String line : co2Checks.runAllContractChecks()) {
            System.out.println(line);
        }
        System.out.println("-------------------------------------------------------------------------");
        for (String line : co3ArchChecks.verifyRules()) {
            System.out.println(line);
        }
        System.out.println("-------------------------------------------------------------------------");
        for (String line : co3BlastReport.generate()) {
            System.out.println(line);
        }
        System.out.println("=========================================================================");
    }

    // =========================================================================
    //                            INPUT HELPERS
    // =========================================================================

    private ConnectorType promptConnectorType() {
        System.out.println("Connector Types:");
        System.out.println("  1. TYPE2_AC (22 kW)   2. CCS2_DC (120 kW)   3. CHADEMO (62 kW)   4. BHARAT_DC001 (15 kW)");
        String pick = readLine("Select Connector (1-4): ");
        if (pick.equals("2")) {
            return ConnectorType.CCS2_DC;
        }
        if (pick.equals("3")) {
            return ConnectorType.CHADEMO;
        }
        if (pick.equals("4")) {
            return ConnectorType.BHARAT_DC001;
        }
        return ConnectorType.TYPE2_AC;
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim();
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException ex) {
                System.out.println("  [ERROR] Enter a valid whole number.");
            }
        }
    }

    private long readLong(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim();
            try {
                return Long.parseLong(raw);
            } catch (NumberFormatException ex) {
                System.out.println("  [ERROR] Enter a valid integer amount.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = scanner.nextLine().trim();
            try {
                return Double.parseDouble(raw);
            } catch (NumberFormatException ex) {
                System.out.println("  [ERROR] Enter a valid decimal number.");
            }
        }
    }
}
