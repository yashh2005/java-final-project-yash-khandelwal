RAILEASE — RAILWAY TICKET MANAGEMENT SYSTEM
Java Swing class-level project

ABOUT
RailEase is an offline desktop simulation built with Java and Swing. It is intended
for classroom demonstration and learning Java syllabus concepts. It is not connected
to IRCTC or live railway services. The timetable and fares are sample data.

REQUIREMENTS
- JDK 17 or newer recommended
- No external libraries
- No database server or internet connection required

RUN
Open a terminal in the RailEase project folder:

    javac -d out src/railease/*.java
    java -cp out railease.RailEaseApp

FEATURES
1. Search by source, destination, train name/number and maximum fare.
2. Sort results by fare ascending/descending or departure time.
3. Select an available seat for the selected train and journey date.
4. Book a ticket and receive a PNR.
5. If seats are full, join the waiting list.
6. View booking history with Confirmed, Waiting and Cancelled status.
7. Cancel a booking. The first waiting passenger for the same train/date is
   promoted automatically when a confirmed seat is released.
8. View, save as a text file, or print a demo e-ticket.
9. Admin tab to add, edit and remove sample trains.
10. Save train and booking data locally through Java object serialization.

PROJECT CLASSES
Train.java
  Holds train number, name, route, times, fare and seat capacity.

Booking.java
  Holds passenger and journey details, PNR, seat, status and waiting-list number.

BookingManager.java
  Contains application logic: searching, seat availability, booking, cancellation,
  waiting-list promotion, train administration and file persistence.

RailEaseApp.java
  Contains the Swing user interface, tables, forms, buttons and event handlers.

JAVA CONCEPTS DEMONSTRATED
- Classes, objects, constructors, encapsulation
- ArrayList, List, Set and sorting with Comparator
- Methods, loops, conditions and String handling
- Exception handling
- File I/O and object serialization
- Swing components, AWT layout managers and ActionListener
- Date handling with LocalDate

DATA FILE
The application creates railease-data-v2.dat in the working directory. It stores
the local demo trains and booking history. Keep this file to retain records.
If you want a fresh demo, close the app and delete that data file.

LIMITATIONS / PRESENTATION NOTE
- This is a learning simulator, not a real ticketing service.
- Demo trains, fares and capacity are locally managed.
- A booking is for one passenger/seat in this beginner-friendly version.
- No payment, login security, live train schedule or network service is included.
