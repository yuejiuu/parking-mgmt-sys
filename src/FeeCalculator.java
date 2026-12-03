import java.util.Date;

// Figures out how long a vehicle stayed and how much to charge (used by ParkingFacade).
public class FeeCalculator {

    // Total minutes parked, with a minimum of 1 minute.
    public long minutesParked(Date in, Date out) {
        return Math.max(1, (out.getTime() - in.getTime()) / 60000);
    }

    // Rounds minutes up to whole hours, with a minimum of 1 hour.
    public long billedHours(long minutes) {
        return Math.max(1, (minutes + 59) / 60);
    }

    // Multiplies billed hours by the vehicle's hourly rate.
    public long fee(long hours, int hourlyRate) {
        return hours * hourlyRate;
    }
}
