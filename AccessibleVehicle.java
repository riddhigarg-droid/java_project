/**
 * Represents a vehicle requiring accessible parking in the Smart Parking Management System.
 */
public class AccessibleVehicle extends Vehicle {
    private static final double HOURLY_RATE = 3.00;
    private static final int REQUIRED_SLOT_SIZE = 3;

    private String accessibilityPermitId;

    public AccessibleVehicle(String vehicleNumber, String ownerName, String accessibilityPermitId) {
        super(vehicleNumber, ownerName, "ACCESSIBLE");
        this.accessibilityPermitId = accessibilityPermitId.toUpperCase().trim();
    }

    public String getAccessibilityPermitId() {
        return accessibilityPermitId;
    }

    public void setAccessibilityPermitId(String accessibilityPermitId) {
        this.accessibilityPermitId = accessibilityPermitId.toUpperCase().trim();
    }

    @Override
    public double getHourlyRate() {
        return HOURLY_RATE;
    }

    @Override
    public int getRequiredSlotSize() {
        return REQUIRED_SLOT_SIZE;
    }

    @Override
    public String getVehicleDetails() {
        return "Permit ID: " + accessibilityPermitId + " | Rate: $" + String.format("%.2f", HOURLY_RATE) + "/hr";
    }
}
