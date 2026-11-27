package railease;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

/** One passenger booking record, including waiting and cancellation history. */
public class Booking implements Serializable {
    private static final long serialVersionUID = 2L;
    public static final String CONFIRMED = "CONFIRMED", WAITING = "WAITING", CANCELLED = "CANCELLED";
    private final String pnr, passengerName, phone, trainNumber;
    private final LocalDate journeyDate;
    private final int passengerCount;
    private String status, seatNumber;
    private final double farePerPassenger;
    private int waitlistNumber;

    public Booking(String passengerName, String phone, Train train, LocalDate date, int count) {
        this.pnr = UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
        this.passengerName = passengerName; this.phone = phone; this.trainNumber = train.getNumber();
        this.journeyDate = date; this.passengerCount = count; this.farePerPassenger = train.getFare();
        this.status = WAITING; this.seatNumber = "Not assigned";
    }
    public String getPnr() { return pnr; }
    public String getPassengerName() { return passengerName; }
    public String getPhone() { return phone; }
    public String getTrainNumber() { return trainNumber; }
    public LocalDate getJourneyDate() { return journeyDate; }
    public int getPassengerCount() { return passengerCount; }
    public String getStatus() { return status; }
    public String getSeatNumber() { return seatNumber; }
    public int getWaitlistNumber() { return waitlistNumber; }
    public double getTotalFare() { return farePerPassenger * passengerCount; }
    public void confirm(String seat) { status = CONFIRMED; seatNumber = seat; waitlistNumber = 0; }
    public void waitlist(int number) { status = WAITING; seatNumber = "Not assigned"; waitlistNumber = number; }
    public void cancel() { status = CANCELLED; }
}
