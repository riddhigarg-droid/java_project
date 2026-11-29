/**
 * Abstract base class representing a generic Vehicle in the parking system.
 * Demonstrates Abstraction, Encapsulation, and serves as the parent for Inheritance & Polymorphism.
 */
public abstract class Vehicle {
    private String vehicleNumber;
    private String ownerName;
    private String vehicleType;

    public Vehicle(String vehicleNumber, String ownerName, String vehicleType) {
        this.vehicleNumber = vehicleNumber.toUpperCase().trim();
        this.ownerName = ownerName.trim();
        this.vehicleType = vehicleType;
    }

    // Encapsulated getters and setters
    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber.toUpperCase().trim();
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName.trim();
    }

    public String getVehicleType() {
        return vehicleType;
    }

    // Abstract methods implemented polymorphically by subclasses
    public abstract double getHourlyRate();

    public abstract int getRequiredSlotSize();

    public abstract String getVehicleDetails();

    @Override
    public String toString() {
        return String.format("[%s] Number: %s | Owner: %s | %s",
                vehicleType, vehicleNumber, ownerName, getVehicleDetails());
    }
}
