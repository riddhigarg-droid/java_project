import java.util.ArrayList;

/**
 * Manages all parking slots, vehicle allocation (Best-Fit strategy),
 * thread-safe synchronization, vehicle exits, and parking statistics.
 */
public class ParkingManager {
    private ArrayList<ParkingSlot> parkingSlots;
    private ArrayList<ParkingTicket> activeTickets;
    private ArrayList<ParkingTicket> completedTickets;

    public ParkingManager() {
        this.parkingSlots = new ArrayList<>();
        this.activeTickets = new ArrayList<>();
        this.completedTickets = new ArrayList<>();
        initializeSlots();
    }

    /**
     * Initializes the commercial complex parking layout.
     */
    private void initializeSlots() {
        // 3 Motorcycle slots (Size 1)
        for (int i = 1; i <= 3; i++) {
            parkingSlots.add(new ParkingSlot("M-" + i, ParkingSlot.SlotType.MOTORCYCLE));
        }
        // 4 Car slots (Size 2)
        for (int i = 1; i <= 4; i++) {
            parkingSlots.add(new ParkingSlot("C-" + i, ParkingSlot.SlotType.CAR));
        }
        // 3 Electric Vehicle slots (Size 2 + Charger)
        for (int i = 1; i <= 3; i++) {
            parkingSlots.add(new ParkingSlot("E-" + i, ParkingSlot.SlotType.EV));
        }
        // 2 Accessible slots (Size 3)
        for (int i = 1; i <= 2; i++) {
            parkingSlots.add(new ParkingSlot("A-" + i, ParkingSlot.SlotType.ACCESSIBLE));
        }
    }

    /**
     * Checks whether a given vehicle is allowed to park in the given slot.
     */
    private boolean canVehicleUseSlot(Vehicle vehicle, ParkingSlot slot) {
        if (vehicle instanceof Motorcycle) {
            return slot.getSlotType() == ParkingSlot.SlotType.MOTORCYCLE
                    || slot.getSlotType() == ParkingSlot.SlotType.CAR;
        } else if (vehicle instanceof Car) {
            return slot.getSlotType() == ParkingSlot.SlotType.CAR;
        } else if (vehicle instanceof ElectricVehicle) {
            return slot.getSlotType() == ParkingSlot.SlotType.EV
                    || slot.getSlotType() == ParkingSlot.SlotType.CAR;
        } else if (vehicle instanceof AccessibleVehicle) {
            return slot.getSlotType() == ParkingSlot.SlotType.ACCESSIBLE;
        }
        return false;
    }

    /**
     * Computes a fit score for Best-Fit allocation (lower score = less wasted space).
     */
    private int getBestFitScore(Vehicle vehicle, ParkingSlot slot) {
        int wastedSpace = slot.getSlotSize() - vehicle.getRequiredSlotSize();
        int typePenalty = 0;

        // Prefer exact slot type over fallback CAR slot
        if (vehicle instanceof Motorcycle && slot.getSlotType() != ParkingSlot.SlotType.MOTORCYCLE) {
            typePenalty = 1;
        } else if (vehicle instanceof ElectricVehicle && slot.getSlotType() != ParkingSlot.SlotType.EV) {
            typePenalty = 1;
        }
        return (wastedSpace * 10) + typePenalty;
    }

    /**
     * Finds the available compatible slot with minimum wasted space (Best-Fit strategy).
     */
    private ParkingSlot findBestFitSlot(Vehicle vehicle) {
        ParkingSlot bestSlot = null;
        int bestScore = Integer.MAX_VALUE;

        for (ParkingSlot slot : parkingSlots) {
            if (slot.isAvailable() && canVehicleUseSlot(vehicle, slot)) {
                int score = getBestFitScore(vehicle, slot);
                if (score < bestScore) {
                    bestScore = score;
                    bestSlot = slot;
                }
            }
        }
        return bestSlot;
    }

    /**
     * Synchronized method to handle simultaneous entry requests safely.
     * Prevents duplicate entries and double-booking of slots.
     */
    public synchronized ParkingTicket parkVehicle(Vehicle vehicle) {
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle cannot be null.");
        }
        if (isVehicleParked(vehicle.getVehicleNumber())) {
            throw new IllegalArgumentException(
                    "Vehicle " + vehicle.getVehicleNumber() + " is already parked inside.");
        }

        ParkingSlot bestSlot = findBestFitSlot(vehicle);
        if (bestSlot == null) {
            return null; // No suitable slot available
        }

        boolean assigned = bestSlot.assignVehicle(vehicle);
        if (!assigned) {
            return null;
        }

        ParkingTicket ticket = new ParkingTicket(vehicle, bestSlot.getSlotId(), bestSlot.getSlotType());
        activeTickets.add(ticket);
        return ticket;
    }

    /**
     * Synchronized method to safely process a vehicle exit (normal or lost ticket).
     */
    public synchronized ParkingTicket removeVehicle(String vehicleNumber, boolean isLostTicket) {
        ParkingTicket ticket = findActiveTicket(vehicleNumber);
        if (ticket == null) {
            return null;
        }

        ParkingSlot slot = findSlotById(ticket.getSlotId());
        if (slot != null) {
            slot.removeVehicle();
        }

        ticket.closeTicket(java.time.LocalDateTime.now(), isLostTicket);
        activeTickets.remove(ticket);
        completedTickets.add(ticket);
        return ticket;
    }

    public synchronized boolean isVehicleParked(String vehicleNumber) {
        return findActiveTicket(vehicleNumber) != null;
    }

    public synchronized ParkingTicket findActiveTicket(String vehicleNumber) {
        if (vehicleNumber == null) {
            return null;
        }
        String normalized = vehicleNumber.toUpperCase().trim();
        for (ParkingTicket ticket : activeTickets) {
            if (ticket.getVehicle().getVehicleNumber().equalsIgnoreCase(normalized)) {
                return ticket;
            }
        }
        return null;
    }

    public synchronized ParkingSlot findSlotById(String slotId) {
        for (ParkingSlot slot : parkingSlots) {
            if (slot.getSlotId().equalsIgnoreCase(slotId)) {
                return slot;
            }
        }
        return null;
    }

    public synchronized ArrayList<ParkingSlot> getAllSlots() {
        return new ArrayList<>(parkingSlots);
    }

    public synchronized ArrayList<ParkingSlot> getAvailableSlots() {
        ArrayList<ParkingSlot> available = new ArrayList<>();
        for (ParkingSlot slot : parkingSlots) {
            if (slot.isAvailable()) {
                available.add(slot);
            }
        }
        return available;
    }

    public synchronized ArrayList<ParkingTicket> getActiveTickets() {
        return new ArrayList<>(activeTickets);
    }

    public synchronized ArrayList<ParkingTicket> getCompletedTickets() {
        return new ArrayList<>(completedTickets);
    }

    // Statistics methods
    public synchronized int getTotalSlots() {
        return parkingSlots.size();
    }

    public synchronized int getOccupiedSlotsCount() {
        return activeTickets.size();
    }

    public synchronized int getAvailableSlotsCount() {
        return parkingSlots.size() - activeTickets.size();
    }

    public synchronized int getParkedCountByType(Class<?> vehicleClass) {
        int count = 0;
        for (ParkingTicket ticket : activeTickets) {
            if (vehicleClass.isInstance(ticket.getVehicle())) {
                count++;
            }
        }
        return count;
    }
}
