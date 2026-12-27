============================================================
  ELECTRIC VEHICLE CHARGING MANAGEMENT SYSTEM (CO1 - CO3)
============================================================

Requirements:
  - JDK 17 or newer
  - VS Code (Java Extension Pack optional)

Project Folder Structure:
  CO1/
    conditions/   DomainException, Invariants, IllegalStateExamples
    models/       User, Vehicle, ChargingSlot, ChargingStation, Booking, Payment, ChargingSession
    service/      InvariantVerificationService
    type/         Typed IDs, Money (paise), Role, ConnectorType, sealed ChargingStatus,
                  BookingState, PaymentStatus, PaymentMethod, EnergyReading, RangePrediction,
                  CollectionBox
  CO2/
    contracts/    SpotAllocator, PaymentGateway, NotificationSender, StationQuery,
                  ContractAssertions, ContractViolationException
    allocators/   FirstAvailableSpotAllocator, FastestChargerSpotAllocator,
                  LowestLoadSpotAllocator, SaboteurSpotAllocator
    tests/        SpotAllocatorContractSuite, ContractDemoService
  CO3/
    ports/        UserRepository, VehicleRepository, StationRepository, BookingRepository,
                  PaymentRepository, SessionRepository, TariffStrategy, ChargingEventListener
    patterns/     ConnectorFactory, StationBuilder, LegacyWalletAdapter, TariffStrategies,
                  TariffDecorators, BookingStateMachine, ChargingEventBus, BookingCommand,
                  StationNetworkComposite, ChargingFacade
    services/     AuthService, VehicleService, StationService, BookingService,
                  PaymentService, RangePredictionService
    analysis/     DesignRule, ArchitectureRuleChecker, BlastRadiusReport
  data/
    storage/      users.csv, vehicles.csv, stations.csv, slots.csv,
                  bookings.csv, payments.csv, sessions.csv
    AppData.java
    CSVStorage.java
  out/            Compiled .class files
  Main.java       Composition root and interactive CLI
  README.txt

Compile and Run (from project root in VS Code terminal):
  PowerShell:
    $files = Get-ChildItem -Recurse -Filter *.java | ForEach-Object { $_.FullName }
    javac -d out $files
    java -cp out Main

  Run CO1 / CO2 / CO3 Verification Suite directly:
    java -cp out Main --verify

Demo Accounts (auto-seeded into data/storage/users.csv on first launch):
  Admin    : admin / admin123
  Customer : mini  / mini123
  Customer : arjun / arjun123
  (You can also register new customer accounts from the main menu.)

Customer Dashboard Options:
  1. Register Electric Vehicle
  2. View My Vehicles
  3. View Charging Stations
  4. Book Charging Slot
  5. View My Bookings
  6. Make Payment
  7. View Payment History
  8. Complete Charging Session and View Range Prediction
  9. View My Profile
 10. Logout

Admin Dashboard Options:
  1. Add Charging Station
  2. View All Charging Stations and Network Capacity
  3. Update Station Tariff / Status
  4. Manage Charging Slots (Add / Maintenance / Release)
  5. View All Registered Users
  6. View All Vehicles
  7. View All Bookings
  8. View All Payments and Revenue Report
  9. View All Charging Sessions
 10. Logout
