package rw.ac.auca.dao;

import java.time.LocalDate;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Test;
import static org.junit.Assert.*;
import rw.ac.auca.model.*;

public class HotelDatabaseTest {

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

    private Session open() {
        return HibernateUtil.getSessionFactory().openSession();
    }

    private Guest newGuest() {
        long n = System.nanoTime();
        return new Guest("JUnit Guest", "junit." + n + "@example.com",
                String.format("07%08d", n % 100000000), "JUNIT" + n);
    }

    private Room newRoom() {
        return new Room("JT" + (System.nanoTime() % 1000000),
                RoomType.SINGLE, 1, 50000, RoomStatus.AVAILABLE);
    }

    // ---------- Test 5: Guest Registration ----------
    @Test
    public void guestRegistration_savesAndCanBeFound() {
        Guest guest = newGuest();

        Session s = open();
        Transaction tx = s.beginTransaction();
        s.save(guest);
        tx.commit();
        s.close();

        assertNotNull("An ID should be generated", guest.getId());

        Session s2 = open();
        Guest found = (Guest) s2.get(Guest.class, guest.getId());
        assertNotNull("Guest should exist in the database", found);
        assertEquals(guest.getEmail(), found.getEmail());
        assertEquals("JUnit Guest", found.getFullName());
        s2.close();
    }

    // ---------- Test 7: Reservation Database ----------
    @Test
    public void reservation_savedAndRetrievedFromDatabase() {
        Guest guest = newGuest();
        Room room = newRoom();
        LocalDate in = LocalDate.of(2027, 1, 10);
        LocalDate out = LocalDate.of(2027, 1, 13);
        Reservation reservation =
                new Reservation(guest, room, in, out, 1, ReservationStatus.CONFIRMED);

        Session s = open();
        Transaction tx = s.beginTransaction();
        s.save(guest);
        s.save(room);
        s.save(reservation);
        tx.commit();
        s.close();

        Session s2 = open();
        Reservation found = (Reservation) s2.get(Reservation.class, reservation.getId());
        assertNotNull("Reservation should exist in the database", found);
        assertEquals(guest.getId(), found.getGuest().getId());
        assertEquals(room.getId(), found.getRoom().getId());
        assertEquals(in, found.getCheckInDate());
        assertEquals(out, found.getCheckOutDate());
        assertEquals(ReservationStatus.CONFIRMED, found.getStatus());
        s2.close();
    }

    // ---------- Test 8: Transaction Rollback ----------
    @Test
    public void transactionRollback_undoesEverythingWhenAStepFails() {
        Guest guest = newGuest();
        boolean failed = false;

        Session s = open();
        Transaction tx = s.beginTransaction();
        try {
            s.save(guest);
            s.flush(); // the guest INSERT really runs inside the transaction

            // Step 2 is invalid on purpose: a reservation with no room
            Reservation bad = new Reservation(guest, null,
                    LocalDate.of(2027, 2, 1), LocalDate.of(2027, 2, 3),
                    1, ReservationStatus.CONFIRMED);
            s.save(bad);
            tx.commit();
        } catch (Exception e) {
            failed = true;
            if (tx.isActive()) {
                tx.rollback();
            }
        } finally {
            s.close();
        }

        assertTrue("The invalid step should have raised an error", failed);

        Session s2 = open();
        Long count = (Long) s2.createQuery("select count(g) from Guest g where g.email = :e")
                .setParameter("e", guest.getEmail())
                .uniqueResult();
        s2.close();
        assertEquals("The guest saved in step 1 must be rolled back", Long.valueOf(0), count);
    }
}