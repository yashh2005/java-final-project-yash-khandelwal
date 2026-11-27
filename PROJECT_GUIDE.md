# RailEase - Implementation Walkthrough

## How the application works

1. `RailEaseApp` starts on the Swing Event Dispatch Thread and builds three tabs: Search & Book, Booking History, and Admin: Trains.
2. The Search tab asks `BookingManager.search(...)` to filter the local train list. Results are displayed in a non-editable `JTable`.
3. When the user selects a train, the booking form collects passenger name, phone, date, and number of seats. `availableSeats(...)` checks existing confirmed bookings for the same train and date and returns free seat labels (`S1`, `S2`, ...).
4. If enough seats are available, the user chooses them and `book(...)` creates a `Booking` with a PNR and CONFIRMED status. If the train has insufficient seats, the manager creates a WAITING booking with its queue number.
5. The booking manager serializes train data and booking history to `railease-data-v2.dat`, so records remain after the app closes.
6. The History tab shows every record. Cancelling a confirmed booking marks it CANCELLED; it does not erase history. The manager then promotes the earliest waiting passenger for that train and date to the freed seat.
7. The ticket view formats the booking as a text e-ticket. The user can save it as a `.txt` file or send it to the system print dialog.
8. The Admin tab allows adding, editing and removing the sample timetable. Active bookings prevent a train from being removed.

## Class responsibilities

- **Train**: encapsulates train details and capacity.
- **Booking**: encapsulates passenger/ticket details, PNR, status and assigned seat.
- **BookingManager**: business rules, search, availability, waitlist, cancellation, administration and serialization.
- **RailEaseApp**: Swing screen layout and user interaction. It calls manager methods rather than implementing storage rules itself.

## Syllabus mapping

| Syllabus concept | Where it appears |
|---|---|
| Classes, objects, constructors | Train, Booking, BookingManager, RailEaseApp |
| Encapsulation | Private fields and public getters/setters/methods |
| Arrays / collections | ArrayList, List, Set |
| Control statements | Validation, search and seat allocation |
| Exception handling | Input validation, IOException, date parsing |
| File I/O | ObjectInputStream / ObjectOutputStream |
| AWT and Swing | JFrame, JPanel, JTable, JTabbedPane, JOptionPane |
| Layout managers | BorderLayout, GridLayout, FlowLayout |
| Event handling | Button ActionListener lambdas |
| Date API | LocalDate for journey dates |

## Suggested learning/build order

1. Read `Train.java` and explain what data a Train object stores.
2. Read `Booking.java`; follow how a PNR and ticket status are created.
3. Understand `BookingManager.availableSeats()` and `book()` before studying the GUI.
4. Trace `cancel()` and `promoteNext()` to understand the waiting-list algorithm.
5. Study `save()` and `load()` to see object serialization.
6. Finally, explore `RailEaseApp` tab by tab and connect each button to the manager method it calls.

## Classroom limitations to state honestly

This is an offline academic simulation. Trains and fares are sample data, not live railway information. It has no payment gateway, IRCTC connection or multi-user server. The booking flow supports selecting the number of seats and specific seats per ticket. The data file is local to the folder from which the app is launched.
