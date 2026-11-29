import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Entry point for the Smart Parking Management System.
 * Provides a menu-driven console interface running in a loop until Exit is selected.
 */
public class Main {
    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final Scanner scanner;
    private final ParkingManager manager;

    public Main() {
        this.scanner = new Scanner(System.in);
        this.manager = new ParkingManager();
    }

    public static void main(String[] args) {
        Main app = new Main();
        app.run();
    }

    public void run() {
        System.out.println("====================================================");
        System.out.println("     WELCOME TO SMART PARKING MANAGEMENT SYSTEM     ");
        System.out.println("====================================================");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice (1-10): ");

            switch (choice) {
                case 1:
                    handleParkVehicle();
                    break;
                case 2:
                    handleRemoveVehicle();
                    break;
                case 3:
                    handleDisplayAllSlots();
                    break;
                case 4:
                    handleDisplayAvailableSlots();
                    break;
                case 5:
                    handleSearchVehicle();
                    break;
                case 6:
                    handleCalculateParkingCharges();
                    break;
                case 7:
                    handleLostTicket();
                    break;
                case 8:
                    handleEvCharging();
                    break;
                case 9:
                    handleParkingStatistics();
                    break;
                case 10:
                    System.out.println("\nThank you for using Smart Parking Management System. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("\n[Error] Invalid menu choice. Please select a number between 1 and 10.");
            }
        }
        scanner.close();
    }

    private void printMenu() {
        System.out.println("\n----------------------------------------------------");
        System.out.println("                      MAIN MENU                     ");
        System.out.println("----------------------------------------------------");
        System.out.println("1.  Park a Vehicle");
        System.out.println("2.  Remove Vehicle / Vehicle Exit");
        System.out.println("3.  Display All Parking Slots");
        System.out.println("4.  Display Available Parking Slots");
        System.out.println("5.  Search Vehicle by Vehicle Number");
        System.out.println("6.  Calculate Parking Charges");
        System.out.println("7.  Process Lost Ticket");
        System.out.println("8.  EV Charging and Charging Fee");
        System.out.println("9.  Parking Statistics");
        System.out.println("10. Exit");
        System.out.println("----------------------------------------------------");
    }

    // Option 1: Park a Vehicle
    private void handleParkVehicle() {
        System.out.println("\n--- Park a Vehicle ---");
        System.out.println("Select Vehicle Type:");
        System.out.println("1. Car ($5.00/hr)");
        System.out.println("2. Motorcycle ($2.00/hr)");
        System.out.println("3. Electric Vehicle ($4.00/hr)");
        System.out.println("4. Accessible Vehicle ($3.00/hr)");

        int typeChoice = readInt("Enter vehicle type (1-4): ");
        if (typeChoice < 1 || typeChoice > 4) {
            System.out.println("[Error] Invalid vehicle type selection.");
            return;
        }

        String vehicleNumber = readValidVehicleNumber("Enter Vehicle Number (e.g., MH12AB1234): ");
        if (manager.isVehicleParked(vehicleNumber)) {
            System.out.println("[Error] Duplicate entry! Vehicle " + vehicleNumber + " is already parked.");
            return;
        }

        String ownerName = readNonEmptyString("Enter Owner Name: ");
        Vehicle vehicle = createVehicleByType(typeChoice, vehicleNumber, ownerName);

        try {
            ParkingTicket ticket = manager.parkVehicle(vehicle);
            if (ticket == null) {
                System.out.println("\n[Sorry] No suitable parking slot is currently available for "
                        + vehicle.getVehicleType() + ".");
                return;
            }

            System.out.println("\n[Success] Vehicle parked successfully!");
            System.out.println("Ticket ID    : " + ticket.getTicketId());
            System.out.println("Slot ID      : " + ticket.getSlotId() + " (" + ticket.getSlotType() + ")");
            System.out.println("Vehicle      : " + vehicle);
            System.out.println("Entry Time   : " + ticket.getFormattedEntryTime());
        } catch (IllegalArgumentException e) {
            System.out.println("[Error] " + e.getMessage());
        }
    }

    private Vehicle createVehicleByType(int typeChoice, String vehicleNumber, String ownerName) {
        switch (typeChoice) {
            case 1:
                String model = readNonEmptyString("Enter Car Model (e.g., Honda City): ");
                return new Car(vehicleNumber, ownerName, model);
            case 2:
                int engineCC = readPositiveInt("Enter Engine CC (e.g., 150): ");
                return new Motorcycle(vehicleNumber, ownerName, engineCC);
            case 3:
                double battery = readPositiveDouble("Enter Battery Capacity in kWh (e.g., 50.0): ");
                return new ElectricVehicle(vehicleNumber, ownerName, battery);
            case 4:
                String permitId = readNonEmptyString("Enter Accessibility Permit ID (e.g., ACC-101): ");
                return new AccessibleVehicle(vehicleNumber, ownerName, permitId);
            default:
                return null;
        }
    }

    // Option 2: Remove Vehicle / Vehicle Exit
    private void handleRemoveVehicle() {
        System.out.println("\n--- Vehicle Exit ---");
        String vehicleNumber = readValidVehicleNumber("Enter Vehicle Number to exit: ");

        ParkingTicket activeTicket = manager.findActiveTicket(vehicleNumber);
        if (activeTicket == null) {
            System.out.println("[Error] Vehicle " + vehicleNumber + " is not currently parked.");
            return;
        }

        // If EV hasn't recorded charging yet, allow entering kWh at exit
        if (activeTicket.getVehicle() instanceof ElectricVehicle && activeTicket.getEvChargingKwh() == 0) {
            double kwh = readNonNegativeDouble(
                    "EV detected. Enter electricity consumed in kWh (or 0 if not charged): ");
            if (kwh > 0) {
                activeTicket.addEvCharging(kwh);
            }
        }

        ParkingTicket closedTicket = manager.removeVehicle(vehicleNumber, false);
        if (closedTicket != null) {
            printReceipt(closedTicket, "VEHICLE EXIT RECEIPT");
        }
    }

    // Option 3: Display All Parking Slots
    private void handleDisplayAllSlots() {
        System.out.println("\n--- All Parking Slots ---");
        ArrayList<ParkingSlot> slots = manager.getAllSlots();
        for (ParkingSlot slot : slots) {
            System.out.println(slot);
        }
    }

    // Option 4: Display Available Parking Slots
    private void handleDisplayAvailableSlots() {
        System.out.println("\n--- Available Parking Slots ---");
        ArrayList<ParkingSlot> available = manager.getAvailableSlots();
        if (available.isEmpty()) {
            System.out.println("No parking slots are currently available.");
            return;
        }
        for (ParkingSlot slot : available) {
            System.out.println(slot);
        }
        System.out.println("Total Available Slots: " + available.size());
    }

    // Option 5: Search Vehicle by Vehicle Number
    private void handleSearchVehicle() {
        System.out.println("\n--- Search Vehicle ---");
        String vehicleNumber = readValidVehicleNumber("Enter Vehicle Number to search: ");

        ParkingTicket ticket = manager.findActiveTicket(vehicleNumber);
        if (ticket == null) {
            System.out.println("[Info] Vehicle " + vehicleNumber + " is not currently parked in the lot.");
            return;
        }

        System.out.println("\n[Found] Vehicle Details:");
        System.out.println("Ticket ID    : " + ticket.getTicketId());
        System.out.println("Slot ID      : " + ticket.getSlotId() + " (" + ticket.getSlotType() + ")");
        System.out.println("Vehicle Info : " + ticket.getVehicle());
        System.out.println("Entry Time   : " + ticket.getFormattedEntryTime());
        if (ticket.getEvChargingKwh() > 0) {
            System.out.printf("EV Charged   : %.2f kWh ($%.2f)%n",
                    ticket.getEvChargingKwh(), ticket.getEvChargingFee());
        }
    }

    // Option 6: Calculate Parking Charges (preview without exiting)
    private void handleCalculateParkingCharges() {
        System.out.println("\n--- Calculate Parking Charges ---");
        String vehicleNumber = readValidVehicleNumber("Enter Vehicle Number: ");

        ParkingTicket ticket = manager.findActiveTicket(vehicleNumber);
        if (ticket == null) {
            System.out.println("[Error] Vehicle " + vehicleNumber + " is not currently parked.");
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        double parkingFee = ticket.calculateParkingFee(now);
        double total = ticket.getTotalPayable(now);

        System.out.println("\n--- Current Parking Charge Summary ---");
        System.out.println("Ticket ID       : " + ticket.getTicketId());
        System.out.println("Vehicle Number  : " + ticket.getVehicle().getVehicleNumber()
                + " (" + ticket.getVehicle().getVehicleType() + ")");
        System.out.println("Entry Time      : " + ticket.getFormattedEntryTime());
        System.out.println("Current Time    : " + now.format(TIME_FORMATTER));
        System.out.println("Duration        : " + ticket.getFormattedDuration(now));
        System.out.printf("Hourly Rate     : $%.2f/hr%n", ticket.getVehicle().getHourlyRate());
        System.out.printf("Parking Fee     : $%.2f%n", parkingFee);
        if (ticket.getVehicle() instanceof ElectricVehicle) {
            System.out.printf("EV Charging Fee : $%.2f (%.2f kWh)%n",
                    ticket.getEvChargingFee(), ticket.getEvChargingKwh());
        }
        System.out.printf("Total Payable   : $%.2f%n", total);
    }

    // Option 7: Process Lost Ticket
    private void handleLostTicket() {
        System.out.println("\n--- Process Lost Ticket ---");
        String vehicleNumber = readValidVehicleNumber("Enter Vehicle Number: ");

        ParkingTicket activeTicket = manager.findActiveTicket(vehicleNumber);
        if (activeTicket == null) {
            System.out.println("[Error] Vehicle " + vehicleNumber + " is not currently parked.");
            return;
        }

        System.out.printf("[Notice] Fixed Lost-Ticket Penalty of $%.2f will be applied.%n",
                ParkingTicket.LOST_TICKET_PENALTY);

        ParkingTicket closedTicket = manager.removeVehicle(vehicleNumber, true);
        if (closedTicket != null) {
            printReceipt(closedTicket, "LOST TICKET EXIT RECEIPT");
        }
    }

    // Option 8: EV Charging and Charging Fee
    private void handleEvCharging() {
        System.out.println("\n--- EV Charging and Charging Fee ---");
        String vehicleNumber = readValidVehicleNumber("Enter Vehicle Number: ");

        ParkingTicket ticket = manager.findActiveTicket(vehicleNumber);
        if (ticket == null) {
            System.out.println("[Error] Vehicle " + vehicleNumber + " is not currently parked.");
            return;
        }

        if (!(ticket.getVehicle() instanceof ElectricVehicle)) {
            System.out.println("[Error] Vehicle " + vehicleNumber + " is a "
                    + ticket.getVehicle().getVehicleType()
                    + ". EV charging is only available for Electric Vehicles.");
            return;
        }

        double kwh = readPositiveDouble("Enter electricity consumed in kWh: ");
        ticket.addEvCharging(kwh);

        LocalDateTime now = LocalDateTime.now();
        double currentParkingFee = ticket.calculateParkingFee(now);

        System.out.println("\n[Success] EV charging recorded!");
        System.out.printf("Total kWh Consumed : %.2f kWh%n", ticket.getEvChargingKwh());
        System.out.printf("EV Charging Rate   : $%.2f/kWh%n", ParkingTicket.EV_RATE_PER_KWH);
        System.out.printf("EV Charging Fee    : $%.2f%n", ticket.getEvChargingFee());
        System.out.printf("Current Parking Fee: $%.2f%n", currentParkingFee);
        System.out.printf("Combined Total     : $%.2f%n", ticket.getTotalPayable(now));
    }

    // Option 9: Parking Statistics
    private void handleParkingStatistics() {
        System.out.println("\n--- Parking Statistics ---");
        System.out.println("Total Parking Slots         : " + manager.getTotalSlots());
        System.out.println("Occupied Slots              : " + manager.getOccupiedSlotsCount());
        System.out.println("Available Slots             : " + manager.getAvailableSlotsCount());
        System.out.println("Parked Cars                 : " + manager.getParkedCountByType(Car.class));
        System.out.println("Parked Motorcycles          : " + manager.getParkedCountByType(Motorcycle.class));
        System.out.println("Parked Electric Vehicles    : " + manager.getParkedCountByType(ElectricVehicle.class));
        System.out.println("Parked Accessible Vehicles  : " + manager.getParkedCountByType(AccessibleVehicle.class));
    }

    private void printReceipt(ParkingTicket ticket, String title) {
        LocalDateTime exitTime = ticket.getExitTime();
        System.out.println("\n====================================================");
        System.out.println("              " + title);
        System.out.println("====================================================");
        System.out.println("Ticket ID          : " + ticket.getTicketId());
        System.out.println("Slot Freed         : " + ticket.getSlotId() + " (" + ticket.getSlotType() + ")");
        System.out.println("Vehicle            : " + ticket.getVehicle().getVehicleNumber()
                + " (" + ticket.getVehicle().getVehicleType() + ")");
        System.out.println("Owner              : " + ticket.getVehicle().getOwnerName());
        System.out.println("Entry Time         : " + ticket.getFormattedEntryTime());
        System.out.println("Exit Time          : " + ticket.getFormattedExitTime());
        System.out.println("Parking Duration   : " + ticket.getFormattedDuration(exitTime));
        System.out.printf("Hourly Rate        : $%.2f/hr%n", ticket.getVehicle().getHourlyRate());
        System.out.printf("Parking Fee        : $%.2f%n", ticket.getParkingFee());
        if (ticket.getEvChargingFee() > 0) {
            System.out.printf("EV Charging Fee    : $%.2f (%.2f kWh @ $%.2f/kWh)%n",
                    ticket.getEvChargingFee(), ticket.getEvChargingKwh(), ParkingTicket.EV_RATE_PER_KWH);
        }
        if (ticket.isLostTicket()) {
            System.out.printf("Lost Ticket Penalty: $%.2f%n", ticket.getLostTicketPenalty());
        }
        System.out.println("----------------------------------------------------");
        System.out.printf("TOTAL PAYABLE      : $%.2f%n", ticket.getTotalPayable(exitTime));
        System.out.println("====================================================");
    }

    // ---------------- Input Validation Helpers ----------------

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("[Error] Invalid input. Please enter a valid integer.");
            }
        }
    }

    private int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("[Error] Value must be greater than 0.");
        }
    }

    private double readPositiveDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (value > 0) {
                    return value;
                }
                System.out.println("[Error] Value must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("[Error] Invalid number. Please enter a valid decimal value.");
            }
        }
    }

    private double readNonNegativeDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (value >= 0) {
                    return value;
                }
                System.out.println("[Error] Value cannot be negative.");
            } catch (NumberFormatException e) {
                System.out.println("[Error] Invalid number. Please enter a valid decimal value.");
            }
        }
    }

    private String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("[Error] Input cannot be empty.");
        }
    }

    private String readValidVehicleNumber(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.matches("^[A-Z0-9-]{4,15}$")) {
                return input;
            }
            System.out.println("[Error] Invalid vehicle number. Use 4-15 letters, digits, or hyphens (e.g., MH12AB1234).");
        }
    }
}
