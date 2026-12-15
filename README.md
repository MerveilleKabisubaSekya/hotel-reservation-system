# Hotel Reservation Management System

A Java Swing desktop application for managing hotel guests, rooms, reservations and payments. Data is stored in an Oracle database through Hibernate. Receptionists manage everything from a dashboard; guests log in to a portal and book available rooms.

**Group 5:** Irakoze Egide, Walet Abdoul Salam Fatma, Merveille Kabisuba Sekya, Nkaka Ganza Ivo, Hangi Raha Josué

## Features

- Role-based login (RECEPTIONIST or GUEST); deactivated accounts cannot log in
- Receptionist dashboard: add, update, delete and search reservations; register guests and rooms; process payments (RWF or USD)
- Guest portal: browse available rooms, filter by room type, book a room
- Booking rules: valid dates, guest must exist, room must be AVAILABLE, capacity respected, no overlapping bookings

## Technologies

Java 8, Swing (NetBeans GUI builder), Hibernate 4.3.1 (JPA annotations), Oracle Database XE, JUnit 4, Ant

## Project structure

```
src/rw/ac/auca/
  view/        Swing screens (LoginFrame, ReceptionistDashboard, GuestPortalFrame)
  service/     Business rules and validation
  dao/         Database access and HibernateUtil
  model/       Entities and enums (Guest, Room, Reservation, Payment, User)
  exception/   Custom exceptions
test/          JUnit tests
docs/          Diagrams and presentation
```

## Database design

![Class diagram](docs/impala-hotel-class-diagram.png)
![ER diagram](docs/impala-hotel-er-diagram.png)

## Setup

1. Install JDK 8, NetBeans and Oracle Database XE.
2. Clone the repository and open it in NetBeans (File, Open Project).
3. Add the libraries under Project Properties, Libraries: Hibernate 4, JPA 2 Persistence, the Oracle JDBC driver (`ojdbc8.jar`), and JUnit 4 with Hamcrest for tests. The project file points to the jar location on the original author's computer, so re-add it from your own copy.
4. Edit `src/hibernate.cfg.xml`: set your Oracle username, password and connection URL. The password in the repository is only a placeholder.
5. Run the application once. Hibernate creates the tables automatically (`hbm2ddl.auto = update`).
6. Insert a first user with the role RECEPTIONIST, then run `LoginFrame`.

## Running the tests

Make sure Oracle is running, then right-click the project and choose Test (Alt+F6). The eight tests cover valid and invalid reservations, overlaps, unavailable rooms, guest registration, guest not found, reservation persistence and transaction rollback. The tests delete the data they create (emails starting with `junit.` and room numbers starting with `JT`).

## Known limitations

- Passwords are stored as plain text and should be hashed
- Money uses `double`; `BigDecimal` would be exact
- The overlap check is not protected against two simultaneous bookings
