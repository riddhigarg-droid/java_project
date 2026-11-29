/**
 * Represents an Electric Vehicle (EV) in the Smart Parking Management System.
 */
public class ElectricVehicle extends Vehicle {
    private static final double HOURLY_RATE = 4.00;
    private static final int REQUIRED_SLOT_SIZE = 2;

    private double batteryCapacityKwh;

    public ElectricVehicle(String vehicleNumber, String ownerName, double batteryCapacityKwh) {
        super(vehicleNumber, ownerName, "EV");
        this.batteryCapacityKwh = batteryCapacityKwh;
    }

    public double getBatteryCapacityKwh() {
        return batteryCapacityKwh;
    }

    public void setBatteryCapacityKwh(double batteryCapacityKwh) {
        this.batteryCapacityKwh = batteryCapacityKwh;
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
        return "Battery: " + String.format("%.1f", batteryCapacityKwh) + " kWh | Rate: $"
                + String.format("%.2f", HOURLY_RATE) + "/hr";
    }
}
