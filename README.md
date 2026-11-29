# Smart Parking Management System

A console-based, menu-driven **Java Object-Oriented Programming (OOP)** project designed for managing parking operations in a commercial complex. The system supports multiple vehicle categories, **Best-Fit slot allocation**, **thread-safe synchronized entry/exit**, **time-based billing**, **EV charging fee calculation**, **lost-ticket penalty processing**, and **real-time parking statistics**.

---

## Table of Contents

- [Features](#features)
- [OOP Design & Architecture](#oop-design--architecture)
- [Parking Layout & Fee Structure](#parking-layout--fee-structure)
- [Best-Fit Allocation Strategy](#best-fit-allocation-strategy)
- [Project Structure](#project-structure)
- [How to Compile & Run](#how-to-compile--run)
- [Menu Options Overview](#menu-options-overview)
- [Sample Run Output](#sample-run-output)
- [Input Validation & Concurrency Safety](#input-validation--concurrency-safety)

---

## Features

- **Multi-Vehicle Support**: Supports Cars, Motorcycles, Electric Vehicles (EVs), and Accessible Vehicles via an extensible inheritance hierarchy.
- **Best-Fit Slot Allocation**: Automatically assigns the compatible available slot that minimizes wasted space.
- **Thread-Safe Operations**: Uses `synchronized` methods in `ParkingManager`, `ParkingSlot`, and `ParkingTicket` to prevent race conditions, duplicate slot bookings, or ID collisions during simultaneous entry/exit requests.
- **Duration-Based Billing**: Records entry and exit timestamps (`LocalDateTime`) and calculates parking charges using vehicle-specific hourly rates (rounded up to the nearest hour, 1-hour minimum).
- **EV Charging Management**: Identifies `ElectricVehicle` instances, records electricity consumption in kWh, calculates charging fees separately (`$0.50/kWh`), and adds them to the exit bill.
- **Lost-Ticket Processing**: Allows vehicles to exit without a physical ticket by applying a fixed `$25.00` lost-ticket penalty on top of applicable parking and EV charging fees.
- **Live Statistics & Search**: Search parked vehicles by vehicle number, inspect all or available slots, and view real-time occupancy counts by vehicle category.
- **Zero External Dependencies**: Built entirely using core Java (`java.util`, `java.time`).

---

## OOP Design & Architecture

```mermaid
classDiagram
    class Vehicle {
        <<abstract>>
        -String vehicleNumber
        -String ownerName
        -String vehicleType
        +getHourlyRate()* double
        +getRequiredSlotSize()* int
        +getVehicleDetails()* String
    }
    class Car {
        -String carModel
        +getHourlyRate() double
        +getRequiredSlotSize() int
    }
    class Motorcycle {
        -int engineCC
        +getHourlyRate() double
        +getRequiredSlotSize() int
    }
    class ElectricVehicle {
        -double batteryCapacityKwh
        +getHourlyRate() double
        +getRequiredSlotSize() int
    }
    class AccessibleVehicle {
        -String accessibilityPermitId
        +getHourlyRate() double
        +getRequiredSlotSize() int
    }
    class ParkingSlot {
        -String slotId
        -SlotType slotType
        -int slotSize
        -boolean available
        -Vehicle parkedVehicle
        +assignVehicle(Vehicle) boolean
        +removeVehicle() Vehicle
    }
    class ParkingTicket {
        -String ticketId
        -Vehicle vehicle
        -String slotId
        -LocalDateTime entryTime
        -LocalDateTime exitTime
        -double parkingFee
        -double evChargingFee
        -double lostTicketPenalty
        +calculateParkingFee(LocalDateTime) double
        +addEvCharging(double) void
        +closeTicket(LocalDateTime, boolean) void
    }
    class ParkingManager {
        -ArrayList~ParkingSlot~ parkingSlots
        -ArrayList~ParkingTicket~ activeTickets
        -ArrayList~ParkingTicket~ completedTickets
        +parkVehicle(Vehicle) ParkingTicket
        +removeVehicle(String, boolean) ParkingTicket
        +findActiveTicket(String) ParkingTicket
    }
    class Main {
        -Scanner scanner
        -ParkingManager manager
        +main(String[]) void
        +run() void
    }

    Vehicle <|-- Car
    Vehicle <|-- Motorcycle
    Vehicle <|-- ElectricVehicle
    Vehicle <|-- AccessibleVehicle
    ParkingSlot o-- Vehicle
    ParkingTicket --> Vehicle
    ParkingManager *-- ParkingSlot
    ParkingManager *-- ParkingTicket
    Main --> ParkingManager
```

### Core OOP Principles Applied

| Principle | Implementation in This Project |
| :--- | :--- |
| **Abstraction** | `Vehicle` is an `abstract` class declaring abstract methods (`getHourlyRate()`, `getRequiredSlotSize()`, `getVehicleDetails()`) without exposing implementation details. |
| **Encapsulation** | Class fields (`vehicleNumber`, `available`, `parkingSlots`, `activeTickets`, etc.) are `private` and accessed/modified through validated getters, setters, and synchronized methods. |
| **Inheritance** | `Car`, `Motorcycle`, `ElectricVehicle`, and `AccessibleVehicle` extend `Vehicle`, inheriting shared attributes and `toString()` formatting while adding type-specific fields. |
| **Polymorphism** | `ParkingManager` and `ParkingTicket` operate on the `Vehicle` reference type and dynamically invoke subclass implementations of `getHourlyRate()`, `getRequiredSlotSize()`, and `getVehicleDetails()`. |

---

## Parking Layout & Fee Structure

### Initial Slot Configuration (12 Slots Total)

| Slot IDs | Slot Type (`SlotType`) | Slot Size | Count | Compatible Vehicles |
| :--- | :--- | :---: | :---: | :--- |
| `M-1` to `M-3` | `MOTORCYCLE` | `1` | 3 | Motorcycle |
| `C-1` to `C-4` | `CAR` | `2` | 4 | Car, Motorcycle (fallback), EV (fallback) |
| `E-1` to `E-3` | `EV` | `2` | 3 | Electric Vehicle (EV) |
| `A-1` to `A-2` | `ACCESSIBLE` | `3` | 2 | Accessible Vehicle |

### Rates & Penalties

| Item | Rate / Amount | Notes |
| :--- | :--- | :--- |
| **Motorcycle** | `$2.00 / hour` | Minimum 1 hour; partial hours rounded up (`Math.ceil`) |
| **Accessible Vehicle** | `$3.00 / hour` | Minimum 1 hour; partial hours rounded up |
| **Electric Vehicle (EV)** | `$4.00 / hour` | Minimum 1 hour; partial hours rounded up |
| **Car** | `$5.00 / hour` | Minimum 1 hour; partial hours rounded up |
| **EV Charging** | `$0.50 / kWh` | Tracked in `ParkingTicket` via `EV_RATE_PER_KWH` |
| **Lost Ticket Penalty** | `$25.00` (fixed) | Applied via `LOST_TICKET_PENALTY` when ticket is lost |

---

## Best-Fit Allocation Strategy

Inside `ParkingManager.findBestFitSlot(Vehicle)`, every available and compatible `ParkingSlot` is scored using:

```text
score = (slot.getSlotSize() - vehicle.getRequiredSlotSize()) * 10 + typePenalty
```

- **Minimum wasted space**: Smaller compatible slots always win over larger ones.
- **Exact type preference**: `typePenalty` is `0` when the slot type matches the vehicle's primary type (e.g., `EV` -> `EV` slot, `MOTORCYCLE` -> `MOTORCYCLE` slot) and `1` for fallback `CAR` slots.
- **Fallback behavior**:
  - A `Motorcycle` (size `1`) parks in `M-1`..`M-3` first; if all motorcycle slots are full, it falls back to `C-1`..`C-4`.
  - An `ElectricVehicle` (size `2`) parks in `E-1`..`E-3` first; if all EV slots are full, it falls back to `C-1`..`C-4`.
  - `Car` only uses `CAR` slots, and `AccessibleVehicle` only uses `ACCESSIBLE` slots so reserved/charging spots are protected when needed.

---

## Project Structure

```text
java_project/
├── Vehicle.java             # Abstract base class for all vehicles
├── Car.java                 # Car subclass (carModel, $5.00/hr, size 2)
├── Motorcycle.java          # Motorcycle subclass (engineCC, $2.00/hr, size 1)
├── ElectricVehicle.java     # EV subclass (batteryCapacityKwh, $4.00/hr, size 2)
├── AccessibleVehicle.java   # Accessible vehicle subclass (accessibilityPermitId, $3.00/hr, size 3)
├── ParkingSlot.java         # Slot state, SlotType enum, synchronized assign/remove
├── ParkingTicket.java       # Ticket generation, duration & fee calculation, EV & lost-ticket billing
├── ParkingManager.java      # ArrayList management, Best-Fit allocation, synchronization, statistics
├── Main.java                # Console menu loop (options 1–10) and input validation
└── README.md                # Project documentation
```

---

## How to Compile & Run

### Option 1: Using Terminal / Command Prompt

Ensure a Java JDK (JDK 8 or higher) is installed, then navigate to the project directory:

```bash
javac *.java
java Main
```

> **Windows Note (if `javac` / `java` is not in `PATH`):**
> Run directly using your installed JDK path, for example:
> ```powershell
> & "C:\Users\vaibh\.jdks\corretto-24.0.2\bin\javac.exe" *.java
> & "C:\Users\vaibh\.jdks\corretto-24.0.2\bin\java.exe" Main
> ```

### Option 2: Using VS Code

1. Install **Extension Pack for Java** from the VS Code Extensions marketplace.
2. Open the `java_project` folder in VS Code (**File → Open Folder...**).
3. Open `Main.java` and click **Run** above `public static void main(String[] args)` (or press `F5`).
4. Use the integrated **Terminal** panel to interact with the menu.

---

## Menu Options Overview

1. **Park a Vehicle** — Select vehicle type, enter validated vehicle number, owner name, and type-specific detail; allocates a best-fit slot and issues a ticket.
2. **Remove Vehicle / Vehicle Exit** — Calculates duration and total payable (including EV charging fee if applicable), prints receipt, and frees the slot.
3. **Display All Parking Slots** — Lists all 12 slots with their ID, type, size, occupancy status, and parked vehicle.
4. **Display Available Parking Slots** — Lists only currently free slots and total available count.
5. **Search Vehicle by Vehicle Number** — Looks up an active parked vehicle and displays its ticket, slot, entry time, and EV charging details.
6. **Calculate Parking Charges** — Previews live accrued duration, parking fee, and EV charging fee without removing the vehicle.
7. **Process Lost Ticket** — Exits a parked vehicle with the fixed `$25.00` lost-ticket penalty added to the bill.
8. **EV Charging and Charging Fee** — Verifies the vehicle is an `ElectricVehicle`, accepts positive kWh input, and computes `$0.50/kWh`.
9. **Parking Statistics** — Displays total, occupied, and available slots, plus counts of parked Cars, Motorcycles, EVs, and Accessible Vehicles.
10. **Exit** — Exits the menu loop cleanly and closes `Scanner`.

---

## Sample Run Output

```text
====================================================
     WELCOME TO SMART PARKING MANAGEMENT SYSTEM     
====================================================

----------------------------------------------------
                      MAIN MENU                     
----------------------------------------------------
1.  Park a Vehicle
2.  Remove Vehicle / Vehicle Exit
3.  Display All Parking Slots
4.  Display Available Parking Slots
5.  Search Vehicle by Vehicle Number
6.  Calculate Parking Charges
7.  Process Lost Ticket
8.  EV Charging and Charging Fee
9.  Parking Statistics
10. Exit
----------------------------------------------------
Enter your choice (1-10): 1

--- Park a Vehicle ---
Select Vehicle Type:
1. Car ($5.00/hr)
2. Motorcycle ($2.00/hr)
3. Electric Vehicle ($4.00/hr)
4. Accessible Vehicle ($3.00/hr)
Enter vehicle type (1-4): 3
Enter Vehicle Number (e.g., MH12AB1234): KA01EV2026
Enter Owner Name: Priya Nair
Enter Battery Capacity in kWh (e.g., 50.0): 60.5

[Success] Vehicle parked successfully!
Ticket ID    : TKT-1002
Slot ID      : E-1 (EV)
Vehicle      : [EV] Number: KA01EV2026 | Owner: Priya Nair | Battery: 60.5 kWh | Rate: $4.00/hr
Entry Time   : 29-11-2026 16:34:58
```

```text
====================================================
              VEHICLE EXIT RECEIPT
====================================================
Ticket ID          : TKT-1002
Slot Freed         : E-1 (EV)
Vehicle            : KA01EV2026 (EV)
Owner              : Priya Nair
Entry Time         : 29-11-2026 16:34:58
Exit Time          : 29-11-2026 16:34:58
Parking Duration   : 0 hr(s) 0 min(s) (Billed: 1 hr(s) minimum/ceil)
Hourly Rate        : $4.00/hr
Parking Fee        : $4.00
EV Charging Fee    : $7.50 (15.00 kWh @ $0.50/kWh)
----------------------------------------------------
TOTAL PAYABLE      : $11.50
====================================================
```

---

## Input Validation & Concurrency Safety

- **Menu & Numeric Validation**: Uses `Scanner.nextLine()` with `Integer.parseInt` / `Double.parseDouble` inside validation loops to prevent `InputMismatchException` and reject negative or zero values where invalid.
- **Vehicle Number Validation**: Enforces `^[A-Z0-9-]{4,15}$` (automatically uppercased and trimmed) and rejects duplicate active vehicle entries.
- **Non-Parked Checks**: Prevents removing, searching, charging, or billing vehicles that are not currently parked.
- **Synchronization**: `ParkingManager.parkVehicle()`, `ParkingManager.removeVehicle()`, `ParkingSlot.assignVehicle()`, `ParkingSlot.removeVehicle()`, and `ParkingTicket.getNextTicketNumber()` are all `synchronized` to ensure thread-safe access under concurrent requests.
