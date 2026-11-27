package railease;

import java.io.Serializable;

/** A train in RailEase's local demonstration timetable. */
public class Train implements Serializable {
    private static final long serialVersionUID = 2L;
    private String number, name, source, destination, departure, arrival;
    private double fare;
    private int seatCapacity;

    public Train(String number, String name, String source, String destination,
                 String departure, String arrival, double fare, int seatCapacity) {
        this.number = number; this.name = name; this.source = source;
        this.destination = destination; this.departure = departure; this.arrival = arrival;
        this.fare = fare; this.seatCapacity = seatCapacity;
    }
    public String getNumber() { return number; }
    public String getName() { return name; }
    public String getSource() { return source; }
    public String getDestination() { return destination; }
    public String getDeparture() { return departure; }
    public String getArrival() { return arrival; }
    public double getFare() { return fare; }
    public int getSeatCapacity() { return seatCapacity; }
    public void setName(String v) { name = v; }
    public void setSource(String v) { source = v; }
    public void setDestination(String v) { destination = v; }
    public void setDeparture(String v) { departure = v; }
    public void setArrival(String v) { arrival = v; }
    public void setFare(double v) { fare = v; }
    public void setSeatCapacity(int v) { seatCapacity = v; }
}
