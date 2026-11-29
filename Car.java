/**
 * Represents a standard Car in the Smart Parking Management System.
 */
public class Car extends Vehicle {
    private static final double HOURLY_RATE = 5.00;
    private static final int REQUIRED_SLOT_SIZE = 2;

    private String carModel;

    public Car(String vehicleNumber, String ownerName, String carModel) {
        super(vehicleNumber, ownerName, "CAR");
        this.carModel = carModel.trim();
    }

    public String getCarModel() {
        return carModel;
    }

    public void setCarModel(String carModel) {
        this.carModel = carModel.trim();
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
        return "Model: " + carModel + " | Rate: $" + String.format("%.2f", HOURLY_RATE) + "/hr";
    }
}
