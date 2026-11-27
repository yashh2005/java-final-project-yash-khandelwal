package railease;

import java.io.*;
import java.time.LocalDate;
import java.util.*;

/** Business logic and local persistence; UI code calls these methods. */
public class BookingManager {
    private final ArrayList<Train> trains = new ArrayList<>();
    private final ArrayList<Booking> history = new ArrayList<>();
    private final File dataFile = new File("railease-data-v2.dat");

    public BookingManager() { load(); if (trains.isEmpty()) addDemoTrains(); }
    public List<Train> getTrains() { return new ArrayList<>(trains); }
    public List<Booking> getHistory() { return new ArrayList<>(history); }
    public Train findTrain(String number) { for (Train t: trains) if (t.getNumber().equals(number)) return t; return null; }

    public List<Train> search(String from, String to, String keyword, double maxFare, String sort) {
        ArrayList<Train> result = new ArrayList<>();
        for (Train t: trains) {
            boolean route = (from.isBlank() || t.getSource().toLowerCase().contains(from.toLowerCase()))
                    && (to.isBlank() || t.getDestination().toLowerCase().contains(to.toLowerCase()));
            boolean name = keyword.isBlank() || t.getName().toLowerCase().contains(keyword.toLowerCase())
                    || t.getNumber().contains(keyword);
            if (route && name && t.getFare() <= maxFare) result.add(t);
        }
        if ("Fare: low to high".equals(sort)) result.sort(Comparator.comparingDouble(Train::getFare));
        else if ("Fare: high to low".equals(sort)) result.sort(Comparator.comparingDouble(Train::getFare).reversed());
        else if ("Departure".equals(sort)) result.sort(Comparator.comparing(Train::getDeparture));
        return result;
    }

    public List<String> availableSeats(Train train, LocalDate date) {
        Set<String> occupied = new HashSet<>();
        for (Booking b: history) {
            if (b.getStatus().equals(Booking.CONFIRMED)
                    && b.getTrainNumber().equals(train.getNumber()) && b.getJourneyDate().equals(date)) {
                if (b.getSeatNumber() != null && !b.getSeatNumber().isBlank()) {
                    for (String s : b.getSeatNumber().split(",")) {
                        String trimmed = s.trim();
                        if (!trimmed.isEmpty() && !trimmed.equalsIgnoreCase("Not assigned")) {
                            occupied.add(trimmed);
                        }
                    }
                }
            }
        }
        ArrayList<String> available = new ArrayList<>();
        for (int i=1; i<=train.getSeatCapacity(); i++) { String seat="S"+i; if (!occupied.contains(seat)) available.add(seat); }
        return available;
    }

    public Booking book(String passenger, String phone, Train train, LocalDate date, int count, List<String> chosenSeats) throws IOException {
        if (count < 1) throw new IllegalArgumentException("Number of seats must be at least 1.");
        Booking b = new Booking(passenger, phone, train, date, count);
        List<String> seats = availableSeats(train, date);
        if (seats.size() >= count) {
            if (chosenSeats == null || chosenSeats.size() != count || !seats.containsAll(chosenSeats)) {
                throw new IllegalArgumentException("Selected seats are not available. Please select " + count + " available seats.");
            }
            b.confirm(String.join(", ", chosenSeats));
        } else {
            b.waitlist(nextWaitlistNumber(train.getNumber(), date));
        }
        history.add(b); save(); return b;
    }

    public Booking book(String passenger, String phone, Train train, LocalDate date, int count, String chosenSeat) throws IOException {
        List<String> seats = new ArrayList<>();
        if (chosenSeat != null && !chosenSeat.isBlank()) {
            for (String s : chosenSeat.split(",")) {
                String trimmed = s.trim();
                if (!trimmed.isEmpty()) seats.add(trimmed);
            }
        }
        return book(passenger, phone, train, date, count, seats);
    }

    public boolean cancel(String pnr) throws IOException {
        Booking found = null;
        for (Booking b: history) if (b.getPnr().equalsIgnoreCase(pnr) && !b.getStatus().equals(Booking.CANCELLED)) { found=b; break; }
        if (found == null) return false;
        boolean wasConfirmed = found.getStatus().equals(Booking.CONFIRMED);
        String trainNo = found.getTrainNumber(); LocalDate date = found.getJourneyDate();
        found.cancel();
        if (wasConfirmed) promoteNext(trainNo, date);
        save(); return true;
    }

    private int nextWaitlistNumber(String train, LocalDate date) {
        int max=0; for (Booking b:history) if (b.getStatus().equals(Booking.WAITING)
                && b.getTrainNumber().equals(train) && b.getJourneyDate().equals(date)) max=Math.max(max,b.getWaitlistNumber());
        return max+1;
    }
    private void promoteNext(String trainNo, LocalDate date) {
        Train train = findTrain(trainNo);
        if (train == null) return;
        boolean promoted;
        do {
            promoted = false;
            Booking next = null;
            for (Booking b: history) {
                if (b.getStatus().equals(Booking.WAITING) && b.getTrainNumber().equals(trainNo)
                        && b.getJourneyDate().equals(date) && (next == null || b.getWaitlistNumber() < next.getWaitlistNumber())) {
                    next = b;
                }
            }
            if (next != null) {
                List<String> seats = availableSeats(train, date);
                if (seats.size() >= next.getPassengerCount()) {
                    List<String> allocated = new ArrayList<>(seats.subList(0, next.getPassengerCount()));
                    next.confirm(String.join(", ", allocated));
                    promoted = true;
                }
            }
        } while (promoted);
    }

    public void addTrain(Train t) throws IOException { if (findTrain(t.getNumber())!=null) throw new IllegalArgumentException("Train number already exists."); trains.add(t); save(); }
    public void updateTrain(Train edited) throws IOException {
        Train old=findTrain(edited.getNumber()); if(old==null) throw new IllegalArgumentException("Train not found.");
        old.setName(edited.getName()); old.setSource(edited.getSource()); old.setDestination(edited.getDestination());
        old.setDeparture(edited.getDeparture()); old.setArrival(edited.getArrival()); old.setFare(edited.getFare()); old.setSeatCapacity(edited.getSeatCapacity()); save();
    }
    public void removeTrain(String number) throws IOException {
        for (Booking b:history) if (b.getTrainNumber().equals(number) && !b.getStatus().equals(Booking.CANCELLED))
            throw new IllegalArgumentException("Cancel active bookings for this train before removing it.");
        trains.removeIf(t->t.getNumber().equals(number)); save();
    }

    private void addDemoTrains() {
        trains.add(new Train("12951","Mumbai Rajdhani","Delhi","Mumbai","16:55","08:35",1850,12));
        trains.add(new Train("12002","Shatabdi Express","Delhi","Chandigarh","07:20","10:20",780,10));
        trains.add(new Train("12301","Howrah Rajdhani","Delhi","Kolkata","16:50","09:55",2100,12));
        trains.add(new Train("12957","Swarna Jayanti","Jaipur","Delhi","06:00","10:45",620,8));
        trains.add(new Train("12414","Gomti Express","Lucknow","Delhi","06:00","12:40",950,10));
        trains.add(new Train("12627","Karnataka Express","Delhi","Bengaluru","20:20","06:40",1950,12));
        trains.add(new Train("12015","Ajmer Shatabdi","Jaipur","Ajmer","06:10","08:00",430,8));
        try { save(); } catch(IOException ignored) { }
    }
    private void save() throws IOException {
        try(ObjectOutputStream out=new ObjectOutputStream(new FileOutputStream(dataFile))) {
            out.writeObject(trains); out.writeObject(history);
        }
    }
    @SuppressWarnings("unchecked") private void load() {
        if(!dataFile.exists()) return;
        try(ObjectInputStream in=new ObjectInputStream(new FileInputStream(dataFile))) {
            trains.addAll((ArrayList<Train>)in.readObject()); history.addAll((ArrayList<Booking>)in.readObject());
        } catch(IOException | ClassNotFoundException | ClassCastException ex) { trains.clear(); history.clear(); }
    }
}
