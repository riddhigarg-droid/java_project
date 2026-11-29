/**
 * Represents a Motorcycle in the Smart Parking Management System.
 */
public class Motorcycle extends Vehicle {
    private static final double HOURLY_RATE = 2.00;
    private static final int REQUIRED_SLOT_SIZE = 1;

    private int engineCC;

    public Motorcycle(String vehicleNumber, String ownerName, int engineCC) {
        super(vehicleNumber, ownerName, "MOTORCYCLE");
        this.engineCC = engineCC;
    }

    public int getEngineCC() {
        return engineCC;
    }

    public void setEngineCC(int engineCC) {
        this.engineCC = engineCC;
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
        return "Engine: " + engineCC + "cc | Rate: $" + String.format("%.2f", HOURLY_RATE) + "/hr";
    }
}
