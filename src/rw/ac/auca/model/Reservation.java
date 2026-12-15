package rw.ac.auca.model;

import javax.persistence.*;
import java.time.LocalDate;
import java.util.Date;

@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "guest_id", nullable = false)
    private Guest guest;

    @ManyToOne
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    // Stored as a real Oracle DATE (Hibernate 4.3 cannot map LocalDate)
    @Temporal(TemporalType.DATE)
    @Column(nullable = false)
    private Date checkInDate;

    @Temporal(TemporalType.DATE)
    @Column(nullable = false)
    private Date checkOutDate;

    @Column(nullable = false)
    private int numberOfGuests;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status;

    public Reservation() {
    }

    public Reservation(Guest guest, Room room, LocalDate checkInDate, LocalDate checkOutDate,
                       int numberOfGuests, ReservationStatus status) {
        this.guest = guest;
        this.room = room;
        setCheckInDate(checkInDate);
        setCheckOutDate(checkOutDate);
        this.numberOfGuests = numberOfGuests;
        this.status = status;
    }

    // ---- These are to help conversion  ----
    private static Date toDate(LocalDate d) {
        return d == null ? null : java.sql.Date.valueOf(d);
    }

    private static LocalDate toLocalDate(Date d) {
        return d == null ? null : new java.sql.Date(d.getTime()).toLocalDate();
    }

    // ---- getters and setters (LocalDate outside, Date inside) ----
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Guest getGuest() { return guest; }
    public void setGuest(Guest guest) { this.guest = guest; }

    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }

    public LocalDate getCheckInDate() { return toLocalDate(checkInDate); }
    public void setCheckInDate(LocalDate checkInDate) { this.checkInDate = toDate(checkInDate); }

    public LocalDate getCheckOutDate() { return toLocalDate(checkOutDate); }
    public void setCheckOutDate(LocalDate checkOutDate) { this.checkOutDate = toDate(checkOutDate); }

    public int getNumberOfGuests() { return numberOfGuests; }
    public void setNumberOfGuests(int numberOfGuests) { this.numberOfGuests = numberOfGuests; }

    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }
}