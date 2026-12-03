import java.util.Date;

// Holds all details for one parked vehicle so we can print its ticket and receipt.
public class ParkingRecord {
    private final String ticketNo;
    private final Vehicle vehicle;
    private final String slot;
    private final Date timeIn;

    // Filled in when the vehicle checks out
    private Date timeOut;
    private long minutes;
    private long hours;
    private long fee;

    public ParkingRecord(String ticketNo, Vehicle vehicle, String slot, Date timeIn) {
        this.ticketNo = ticketNo;
        this.vehicle = vehicle;
        this.slot = slot;
        this.timeIn = timeIn;
    }

    // Saves checkout time, duration, billed hours, and total fee.
    public void checkOut(Date timeOut, long minutes, long hours, long fee) {
        this.timeOut = timeOut;
        this.minutes = minutes;
        this.hours = hours;
        this.fee = fee;
    }

    public String getTicketNo() { return ticketNo; }
    public Vehicle getVehicle() { return vehicle; }
    public String getSlot() { return slot; }
    public Date getTimeIn() { return timeIn; }
    public Date getTimeOut() { return timeOut; }
    public long getMinutes() { return minutes; }
    public long getHours() { return hours; }
    public long getFee() { return fee; }
}
