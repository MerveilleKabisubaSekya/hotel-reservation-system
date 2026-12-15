package rw.ac.auca.model;

import javax.persistence.*;
import java.time.LocalDate;
import java.util.Date;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    @Column(nullable = false)
    private double amount;

    @Column(nullable = false)
    private String currency;

    // Stored as a real Oracle DATE (Hibernate 4.3 cannot map LocalDate)
    @Temporal(TemporalType.DATE)
    @Column(nullable = false)
    private Date paymentDate;

    @Column(nullable = false)
    private String paymentMethod; // e.g., MOBILE_MONEY, CASH, CREDIT_CARD

    @Column(nullable = false)
    private String paymentStatus; // e.g., COMPLETED, PENDING

    public Payment() {
    }

    public Payment(Reservation reservation, double amount, String currency,
                   LocalDate paymentDate, String paymentMethod, String paymentStatus) {
        this.reservation = reservation;
        this.amount = amount;
        this.currency = currency;
        setPaymentDate(paymentDate);
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
    }

    private static Date toDate(LocalDate d) {
        return d == null ? null : java.sql.Date.valueOf(d);
    }

    private static LocalDate toLocalDate(Date d) {
        return d == null ? null : new java.sql.Date(d.getTime()).toLocalDate();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Reservation getReservation() { return reservation; }
    public void setReservation(Reservation reservation) { this.reservation = reservation; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public LocalDate getPaymentDate() { return toLocalDate(paymentDate); }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = toDate(paymentDate); }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
}