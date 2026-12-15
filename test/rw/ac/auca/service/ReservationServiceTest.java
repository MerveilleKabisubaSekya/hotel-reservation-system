package rw.ac.auca.service;

import java.time.LocalDate;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Test;
import static org.junit.Assert.*;
import rw.ac.auca.dao.GuestDao;
import rw.ac.auca.dao.HibernateUtil;
import rw.ac.auca.dao.RoomDao;
import rw.ac.auca.exception.*;
import rw.ac.auca.model.*;

public class ReservationServiceTest {

    private final ReservationService service = new ReservationService();
    private final GuestDao guestDao = new GuestDao();
    private final RoomDao roomDao = new RoomDao();
    private final LocalDate today = LocalDate.now();

    @AfterClass
    public static void closeFactory() {
        HibernateUtil.getSessionFactory().close();
    }

    // Remove only the test data (junit.* guests and JT* rooms), never your sample data
    @After
    public void cleanUp() {
        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = s.beginTransaction();
        s.createQuery("delete from Reservation r where r.guest.id in "
                + "(select g.id from Guest g where g.email like 'junit.%')").executeUpdate();
        s.createQuery("delete from Guest g where g.email like 'junit.%'").executeUpdate();
        s.createQuery("delete from Room r where r.roomNumber like 'JT%'").executeUpdate();
        tx.commit();
        s.close();
    }

    // ---------- helpers ----------
    private Guest saveGuest() {
        long n = System.nanoTime();
        Guest g = guestDao.registerGuest(new Guest("JUnit Guest",
                "junit." + n + "@example.com",
                String.format("07%08d", n % 100000000), "JUNIT" + n));
        assertNotNull("Test setup: guest could not be saved", g);
        return g;
    }

    private Room saveRoom(RoomStatus status, int capacity) {
        Room r = roomDao.saveRoom(new Room("JT" + (System.nanoTime() % 1000000),
                RoomType.DOUBLE, capacity, 60000, status));
        assertNotNull("Test setup: room could not be saved", r);
        return r;
    }

    private Reservation reservation(Guest g, Room r, LocalDate in, LocalDate out) {
        return new Reservation(g, r, in, out, 1, ReservationStatus.CONFIRMED);
    }

    // ---------- Test 1: To Valid Reservation ----------
    @Test
    public void validReservation_isCreatedAndStored() {
        Guest guest = saveGuest();
        Room room = saveRoom(RoomStatus.AVAILABLE, 2);

        Reservation saved = service.createReservation(
                reservation(guest, room, today.plusDays(10), today.plusDays(13)));

        assertNotNull("Reservation should be returned", saved);
        assertNotNull("Reservation should get an ID", saved.getId());

        Session s = HibernateUtil.getSessionFactory().openSession();
        Reservation found = (Reservation) s.get(Reservation.class, saved.getId());
        assertNotNull("Reservation should exist in the database", found);
        assertEquals(guest.getId(), found.getGuest().getId());
        assertEquals(room.getId(), found.getRoom().getId());
        s.close();
    }

    // ---------- Test 2: Invalid Reservation Date ----------
    @Test
    public void invalidDates_checkOutNotAfterCheckIn_isRejected() {
        Guest guest = saveGuest();
        Room room = saveRoom(RoomStatus.AVAILABLE, 2);

        // check-out EQUAL to check-in
        try {
            service.createReservation(
                    reservation(guest, room, today.plusDays(10), today.plusDays(10)));
            fail("Equal check-in and check-out dates should be rejected");
        } catch (InvalidStayDatesException expected) {
            // correct behaviour
        }

        // check-out BEFORE check-in
        try {
            service.createReservation(
                    reservation(guest, room, today.plusDays(10), today.plusDays(8)));
            fail("Check-out before check-in should be rejected");
        } catch (InvalidStayDatesException expected) {
            // correct behaviour
        }
    }

    // ---------- Test 3: Overlapping Reservation ----------
    @Test
    public void overlappingReservation_isRejected() {
        Guest guest = saveGuest();
        Room room = saveRoom(RoomStatus.AVAILABLE, 2);

        Reservation first = service.createReservation(
                reservation(guest, room, today.plusDays(10), today.plusDays(13)));
        assertNotNull("The first reservation should be accepted", first);

        try {
            service.createReservation(
                    reservation(guest, room, today.plusDays(11), today.plusDays(12)));
            fail("A second booking for the same room and dates should be rejected");
        } catch (OverlappingBookingException expected) {
            // correct behaviour
        }
    }

    // ---------- Test 4: Unavailable Room ----------
    @Test
    public void unavailableRoom_cannotBeReserved() {
        Guest guest = saveGuest();
        Room room = saveRoom(RoomStatus.MAINTENANCE, 2);

        try {
            service.createReservation(
                    reservation(guest, room, today.plusDays(10), today.plusDays(13)));
            fail("A room under maintenance should not be reservable");
        } catch (RoomUnavailableException expected) {
            // correct behaviour
        }
    }

    // ---------- Test 6: Guest Not Found ----------
    @Test
    public void guestNotFound_throwsGuestNotFoundException() {
        // Guest with an ID that does not exist in the database
        Guest ghost = new Guest("Nobody Here", "nobody@example.com", "0000000000", "NONE");
        ghost.setId(999999999L);

        try {
            service.createReservation(
                    reservation(ghost, null, today.plusDays(10), today.plusDays(13)));
            fail("An unknown guest should raise GuestNotFoundException");
        } catch (GuestNotFoundException expected) {
            // correct behaviour
        }

        // Guest that was never saved (no ID at all)
        Guest unsaved = new Guest("Unsaved Guest", "unsaved@example.com", "0000000001", "NONE");
        try {
            service.createReservation(
                    reservation(unsaved, null, today.plusDays(10), today.plusDays(13)));
            fail("A guest without an ID should raise GuestNotFoundException");
        } catch (GuestNotFoundException expected) {
            // correct behaviour
        }
    }
}