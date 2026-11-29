import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a parking ticket issued when a vehicle enters the parking lot.
 * Tracks entry/exit times, parking fees, EV charging fees, and lost-ticket penalties.
 */
public class ParkingTicket {
    public static final double EV_RATE_PER_KWH = 0.50;
    public static final double LOST_TICKET_PENALTY = 25.00;

    private static int ticketCounter = 1001;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private String ticketId;
    private Vehicle vehicle;
    private String slotId;
    private ParkingSlot.SlotType slotType;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private double parkingFee;
    private double evChargingKwh;
    private double evChargingFee;
    private double lostTicketPenalty;
    private boolean lostTicket;

    public ParkingTicket(Vehicle vehicle, String slotId, ParkingSlot.SlotType slotType) {
        this.ticketId = "TKT-" + getNextTicketNumber();
        this.vehicle = vehicle;
        this.slotId = slotId;
        this.slotType = slotType;
        this.entryTime = LocalDateTime.now();
        this.exitTime = null;
        this.parkingFee = 0.0;
        this.evChargingKwh = 0.0;
        this.evChargingFee = 0.0;
        this.lostTicketPenalty = 0.0;
        this.lostTicket = false;
    }

    private static synchronized int getNextTicketNumber() {
        return ticketCounter++;
    }

    public String getTicketId() {
        return ticketId;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public String getSlotId() {
        return slotId;
    }

    public ParkingSlot.SlotType getSlotType() {
        return slotType;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public double getParkingFee() {
        return parkingFee;
    }

    public double getEvChargingKwh() {
        return evChargingKwh;
    }

    public double getEvChargingFee() {
        return evChargingFee;
    }

    public double getLostTicketPenalty() {
        return lostTicketPenalty;
    }

    public boolean isLostTicket() {
        return lostTicket;
    }

    public String getFormattedEntryTime() {
        return entryTime.format(FORMATTER);
    }

    public String getFormattedExitTime() {
        return exitTime == null ? "Still Parked" : exitTime.format(FORMATTER);
    }

    public long getDurationMinutes(LocalDateTime endTime) {
        long minutes = Duration.between(entryTime, endTime).toMinutes();
        return Math.max(0, minutes);
    }

    /**
     * Rounds up partial hours, with a minimum charge of 1 hour.
     */
    public long getBillableHours(LocalDateTime endTime) {
        long minutes = getDurationMinutes(endTime);
        if (minutes == 0) {
            return 1;
        }
        return (long) Math.ceil(minutes / 60.0);
    }

    public String getFormattedDuration(LocalDateTime endTime) {
        long totalMinutes = getDurationMinutes(endTime);
        long hours = totalMinutes / 60;
        long mins = totalMinutes % 60;
        long billableHours = getBillableHours(endTime);
        return String.format("%d hr(s) %d min(s) (Billed: %d hr(s) minimum/ceil)",
                hours, mins, billableHours);
    }

    public double calculateParkingFee(LocalDateTime endTime) {
        long billableHours = getBillableHours(endTime);
        return billableHours * vehicle.getHourlyRate();
    }

    /**
     * Records electricity consumed in kWh and updates the EV charging fee.
     */
    public void addEvCharging(double kwh) {
        if (kwh > 0) {
            this.evChargingKwh += kwh;
            this.evChargingFee = this.evChargingKwh * EV_RATE_PER_KWH;
        }
    }

    /**
     * Finalizes the ticket when the vehicle exits.
     */
    public void closeTicket(LocalDateTime exitTime, boolean isLostTicket) {
        this.exitTime = exitTime;
        this.parkingFee = calculateParkingFee(exitTime);
        if (isLostTicket) {
            this.lostTicket = true;
            this.lostTicketPenalty = LOST_TICKET_PENALTY;
        }
    }

    public double getTotalPayable(LocalDateTime referenceTime) {
        double currentParkingFee = (exitTime != null) ? parkingFee : calculateParkingFee(referenceTime);
        return currentParkingFee + evChargingFee + lostTicketPenalty;
    }
}
