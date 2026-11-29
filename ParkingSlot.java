/**
 * Represents a single parking slot in the commercial complex.
 */
public class ParkingSlot {

    public enum SlotType {
        CAR,
        MOTORCYCLE,
        EV,
        ACCESSIBLE
    }

    private String slotId;
    private SlotType slotType;
    private int slotSize;
    private boolean available;
    private Vehicle parkedVehicle;

    public ParkingSlot(String slotId, SlotType slotType) {
        this.slotId = slotId;
        this.slotType = slotType;
        this.slotSize = determineSlotSize(slotType);
        this.available = true;
        this.parkedVehicle = null;
    }

    private int determineSlotSize(SlotType type) {
        switch (type) {
            case MOTORCYCLE:
                return 1;
            case CAR:
            case EV:
                return 2;
            case ACCESSIBLE:
                return 3;
            default:
                return 2;
        }
    }

    public String getSlotId() {
        return slotId;
    }

    public SlotType getSlotType() {
        return slotType;
    }

    public int getSlotSize() {
        return slotSize;
    }

    public synchronized boolean isAvailable() {
        return available;
    }

    public synchronized Vehicle getParkedVehicle() {
        return parkedVehicle;
    }

    /**
     * Assigns a vehicle to this slot if it is available.
     * Synchronized to prevent double-booking in concurrent scenarios.
     */
    public synchronized boolean assignVehicle(Vehicle vehicle) {
        if (!available || vehicle == null) {
            return false;
        }
        this.parkedVehicle = vehicle;
        this.available = false;
        return true;
    }

    /**
     * Frees the slot when the parked vehicle exits.
     */
    public synchronized Vehicle removeVehicle() {
        if (available) {
            return null;
        }
        Vehicle removed = this.parkedVehicle;
        this.parkedVehicle = null;
        this.available = true;
        return removed;
    }

    @Override
    public String toString() {
        if (available) {
            return String.format("Slot %-4s | Type: %-10s | Size: %d | Status: AVAILABLE",
                    slotId, slotType, slotSize);
        }
        return String.format("Slot %-4s | Type: %-10s | Size: %d | Status: OCCUPIED  | Vehicle: %s (%s)",
                slotId, slotType, slotSize,
                parkedVehicle.getVehicleNumber(), parkedVehicle.getVehicleType());
    }
}
