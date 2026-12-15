package rw.ac.auca.view;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import org.hibernate.Session;
import org.hibernate.Transaction;
import rw.ac.auca.dao.HibernateUtil;
import rw.ac.auca.model.Guest;
import rw.ac.auca.model.Payment;
import rw.ac.auca.model.Reservation;
import rw.ac.auca.model.Room;
import rw.ac.auca.model.RoomStatus;
import rw.ac.auca.model.RoomType;
import rw.ac.auca.service.PaymentService;
import rw.ac.auca.service.ReservationService;

/**
 *
 * @author Admin
 */
public class ReceptionistDashboard extends javax.swing.JFrame {

    /**
     * Creates new form ReceptionistDashboard
     */
    public ReceptionistDashboard() {
        initComponents();
        setTitle("Receptionist Dashboard");
        setLocationRelativeTo(null);
        loadReservationTable();
    }
    
    private void loadReservationTable() {
        DefaultTableModel model = (DefaultTableModel) reservationTable.getModel();
    model.setRowCount(0);

    Session session = null;
    try {
        session = HibernateUtil.getSessionFactory().openSession();
        List<?> rows = session.createQuery(
                "select r from Reservation r left join fetch r.guest left join fetch r.room order by r.id").list();

        for (Object o : rows) {
            Reservation res = (Reservation) o;
            Guest g = res.getGuest();
            Room r = res.getRoom();
            
            // Fetch total amount paid for this specific reservation from the Payment table
            Double totalPaid = (Double) session.createQuery(
                    "select sum(p.amount) from Payment p where p.reservation.id = :resId")
                    .setParameter("resId", res.getId())
                    .uniqueResult();
            
            if (totalPaid == null) {
                totalPaid = 0.0;
            }

            model.addRow(new Object[]{
                res.getId(),
                g != null ? g.getId() : "",
                r != null ? r.getId() : "",
                res.getCheckInDate() != null ? res.getCheckInDate().toString() : "",
                res.getCheckOutDate() != null ? res.getCheckOutDate().toString() : "",
                res.getStatus() != null ? res.getStatus().toString() : "",
                totalPaid // Displays the total amount paid in the table column
            });
        }
    } catch (Exception ex) {
        showError("Database Error", "Error loading reservations: " + messageOf(ex));
    } finally {
        closeSession(session);
    }
    }
    
    private static String messageOf(Throwable ex) {
        if (ex == null) {
            return "Unknown error.";
        }
        String m = ex.getMessage();
        return (m == null || m.trim().isEmpty()) ? ex.getClass().getSimpleName() : m;
    }

    private static void closeSession(Session s) {
        try {
            if (s != null && s.isOpen()) {
                s.close();
            }
        } catch (RuntimeException ignored) {
        }
    }

    private static void rollbackQuietly(Transaction tx) {
        try {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
        } catch (RuntimeException ignored) {
        }
    }

    private void validationError(String message, javax.swing.JComponent focusTarget) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.WARNING_MESSAGE);
        if (focusTarget != null) {
            focusTarget.requestFocusInWindow();
        }
    }

    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private static class ReservationInput {
        long guestId;
        long roomId;
        int guests;
        LocalDate checkIn;
        LocalDate checkOut;
    }

    private ReservationInput readReservationInput() {
        String guestIdStr = guestIdTxt.getText().trim();
        String roomIdStr = roomIdTxt.getText().trim();
        String checkInStr = checkInTxt.getText().trim();
        String checkOutStr = checkOutTxt.getText().trim();
        String guestsStr = guestsNumTxt.getText().trim();

        if (guestIdStr.isEmpty()) {
            validationError("Guest ID is required. Use NEW GUEST to register a guest first.", guestIdTxt);
            return null;
        }
        if (roomIdStr.isEmpty()) {
            validationError("Room ID is required. Use NEW ROOM to add a room first.", roomIdTxt);
            return null;
        }
        if (checkInStr.isEmpty()) {
            validationError("Check-In Date is required (format YYYY-MM-DD, e.g. 2026-12-24).", checkInTxt);
            return null;
        }
        if (checkOutStr.isEmpty()) {
            validationError("Check-Out Date is required (format YYYY-MM-DD, e.g. 2026-12-27).", checkOutTxt);
            return null;
        }
        if (guestsStr.isEmpty()) {
            validationError("Number of Guests is required.", guestsNumTxt);
            return null;
        }

        ReservationInput in = new ReservationInput();
        try {
            in.guestId = Long.parseLong(guestIdStr);
        } catch (NumberFormatException e) {
            validationError("Guest ID must be a whole number (for example 1).", guestIdTxt);
            return null;
        }
        try {
            in.roomId = Long.parseLong(roomIdStr);
        } catch (NumberFormatException e) {
            validationError("Room ID must be a whole number (for example 1).", roomIdTxt);
            return null;
        }
        try {
            in.guests = Integer.parseInt(guestsStr);
        } catch (NumberFormatException e) {
            validationError("Number of Guests must be a whole number (for example 2).", guestsNumTxt);
            return null;
        }
        if (in.guests <= 0) {
            validationError("Number of Guests must be at least 1.", guestsNumTxt);
            return null;
        }
        try {
            in.checkIn = LocalDate.parse(checkInStr);
        } catch (DateTimeParseException e) {
            validationError("Check-In Date \"" + checkInStr + "\" is not valid. Use YYYY-MM-DD (e.g. 2026-12-24).", checkInTxt);
            return null;
        }
        try {
            in.checkOut = LocalDate.parse(checkOutStr);
        } catch (DateTimeParseException e) {
            validationError("Check-Out Date \"" + checkOutStr + "\" is not valid. Use YYYY-MM-DD (e.g. 2026-12-27).", checkOutTxt);
            return null;
        }
        if (!in.checkIn.isBefore(in.checkOut)) {
            validationError("Check-Out Date must be after the Check-In Date.", checkOutTxt);
            return null;
        }
        return in;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        idTxt = new javax.swing.JTextField();
        searchBtn = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        guestIdTxt = new javax.swing.JTextField();
        roomIdTxt = new javax.swing.JTextField();
        checkInTxt = new javax.swing.JTextField();
        checkOutTxt = new javax.swing.JTextField();
        guestsNumTxt = new javax.swing.JTextField();
        addBtn = new javax.swing.JButton();
        updateBtn = new javax.swing.JButton();
        deleteBtn = new javax.swing.JButton();
        clearBtn = new javax.swing.JButton();
        refreshBtn = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        amountTxt = new javax.swing.JTextField();
        methodTxt = new javax.swing.JTextField();
        resIdTxt = new javax.swing.JTextField();
        currencyTxt = new javax.swing.JTextField();
        processPaymentBtn = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        reservationTable = new javax.swing.JTable();
        jLabel13 = new javax.swing.JLabel();
        newGuestBtn = new javax.swing.JButton();
        newRoomBtn = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel1.setText("RECEPTIONIST DASHBOARD");

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel2.setText("Reservation ID (to manage): ");

        searchBtn.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        searchBtn.setText("Search");
        searchBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchBtnActionPerformed(evt);
            }
        });

        jLabel3.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel3.setText("Guest ID:");

        jLabel4.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel4.setText("Room ID:");

        jLabel5.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel5.setText("Check-In Date:");

        jLabel6.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel6.setText("Check-Out Date:");

        jLabel7.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel7.setText("Number of Guests:");

        addBtn.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        addBtn.setText("ADD");
        addBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addBtnActionPerformed(evt);
            }
        });

        updateBtn.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        updateBtn.setText("UPDATE");
        updateBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                updateBtnActionPerformed(evt);
            }
        });

        deleteBtn.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        deleteBtn.setText("DELETE");
        deleteBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                deleteBtnActionPerformed(evt);
            }
        });

        clearBtn.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        clearBtn.setText("CLEAR");
        clearBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                clearBtnActionPerformed(evt);
            }
        });

        refreshBtn.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        refreshBtn.setText("REFRESH");
        refreshBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                refreshBtnActionPerformed(evt);
            }
        });

        jLabel8.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel8.setText("PROCESS PAYMENT:");

        jLabel9.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel9.setText("Reservation ID:");

        jLabel10.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel10.setText("Currency (RWF/USD):");

        jLabel11.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel11.setText("Amount:");

        jLabel12.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel12.setText("Method:");

        processPaymentBtn.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        processPaymentBtn.setText("PROCESS PAYMENT ");
        processPaymentBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                processPaymentBtnActionPerformed(evt);
            }
        });

        reservationTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Guest ID", "Room ID", "Check-In", "Check-Out", "Status", "Total Paid"
            }
        ));
        jScrollPane1.setViewportView(reservationTable);

        jLabel13.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel13.setText("RESERVATIONS");

        newGuestBtn.setText("NEW GUEST");
        newGuestBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                newGuestBtnActionPerformed(evt);
            }
        });

        newRoomBtn.setText("NEW ROOM");
        newRoomBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                newRoomBtnActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(194, 194, 194)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 269, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(41, 41, 41)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel2)
                                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel4)
                                    .addComponent(jLabel5)
                                    .addComponent(jLabel6)
                                    .addComponent(jLabel7))
                                .addGap(45, 45, 45)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addGroup(layout.createSequentialGroup()
                                                .addComponent(idTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 82, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGap(95, 95, 95)
                                                .addComponent(searchBtn))
                                            .addComponent(guestsNumTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(roomIdTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(checkOutTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGap(0, 0, Short.MAX_VALUE))
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addGroup(layout.createSequentialGroup()
                                                .addGap(0, 0, Short.MAX_VALUE)
                                                .addComponent(guestIdTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addComponent(checkInTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGap(92, 92, 92)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(newGuestBtn)
                                            .addComponent(newRoomBtn)))))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(addBtn)
                                .addGap(43, 43, 43)
                                .addComponent(updateBtn)
                                .addGap(48, 48, 48)
                                .addComponent(deleteBtn)
                                .addGap(65, 65, 65)
                                .addComponent(clearBtn)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(refreshBtn)))))
                .addGap(66, 66, 66))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(processPaymentBtn)
                .addGap(277, 277, 277))
            .addGroup(layout.createSequentialGroup()
                .addGap(54, 54, 54)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel8)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel13)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jLabel9)
                                        .addGap(52, 52, 52)
                                        .addComponent(resIdTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(113, 113, 113)
                                        .addComponent(jLabel11))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jLabel10)
                                        .addGap(18, 18, 18)
                                        .addComponent(currencyTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jLabel12)))
                                .addGap(71, 71, 71)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(amountTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(methodTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(0, 0, Short.MAX_VALUE))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(idTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(searchBtn))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(guestIdTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addComponent(newRoomBtn)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(roomIdTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(checkInTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(30, 30, 30)
                        .addComponent(newGuestBtn)))
                .addGap(11, 11, 11)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(checkOutTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(guestsNumTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7))
                .addGap(26, 26, 26)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(addBtn)
                    .addComponent(updateBtn)
                    .addComponent(deleteBtn)
                    .addComponent(clearBtn)
                    .addComponent(refreshBtn))
                .addGap(18, 18, 18)
                .addComponent(jLabel8)
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(resIdTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel11)
                    .addComponent(amountTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(32, 32, 32)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(currencyTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel12)
                    .addComponent(methodTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(processPaymentBtn)
                .addGap(11, 11, 11)
                .addComponent(jLabel13)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(17, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void deleteBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_deleteBtnActionPerformed
        String idText = idTxt.getText().trim();
        if (idText.isEmpty()) {
            validationError("Please enter the Reservation ID you want to delete.", idTxt);
            return;
        }
        long reservationId;
        try {
            reservationId = Long.parseLong(idText);
        } catch (NumberFormatException e) {
            validationError("Reservation ID must be a whole number.", idTxt);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete reservation ID: " + reservationId + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            new ReservationService().deleteReservation(reservationId);
            showInfo("Reservation deleted successfully!");
            clearFields();
            loadReservationTable();
        } catch (Exception ex) {
            showError("Delete Error", messageOf(ex));
        }
    }//GEN-LAST:event_deleteBtnActionPerformed

    private void addBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addBtnActionPerformed
        // TODO add your handling code here:
       ReservationInput in = readReservationInput();
        if (in == null) {
            return;
        }

        Guest guest = null;
        Room room = null;
        Session session = null;
        Transaction tx = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();

            guest = (Guest) session.get(Guest.class, in.guestId);
            room = (Room) session.get(Room.class, in.roomId);

            if (guest == null) {
                tx.rollback();
                showError("Error", "Guest with ID " + in.guestId + " not found in database!");
                return;
            }
            if (room == null) {
                tx.rollback();
                showError("Error", "Room with ID " + in.roomId + " not found in database!");
                return;
            }
            tx.commit();
        } catch (Exception ex) {
            rollbackQuietly(tx);
            showError("Database Error", "Could not look up guest/room: " + messageOf(ex));
            return;
        } finally {
            closeSession(session);
        }

        try {
            Reservation res = new Reservation();
            res.setGuest(guest);
            res.setRoom(room);
            res.setCheckInDate(in.checkIn);
            res.setCheckOutDate(in.checkOut);
            res.setNumberOfGuests(in.guests);
            res.setStatus(rw.ac.auca.model.ReservationStatus.CONFIRMED);

            new ReservationService().createReservation(res);

            showInfo("Reservation added successfully!");
            clearFields();
            loadReservationTable();
        } catch (Exception ex) {
            showError("Booking Error", messageOf(ex));
        }
    }//GEN-LAST:event_addBtnActionPerformed

    private void processPaymentBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_processPaymentBtnActionPerformed
        // TODO add your handling code here:
        String resIdStr = resIdTxt.getText().trim();
    String amountStr = amountTxt.getText().trim();
    String currency = currencyTxt.getText().trim().toUpperCase();
    String method = methodTxt.getText().trim();

    if (resIdStr.isEmpty()) {
        validationError("Reservation ID is required.", resIdTxt);
        return;
    }
    if (amountStr.isEmpty()) {
        validationError("Amount is required.", amountTxt);
        return;
    }
    if (currency.isEmpty()) {
        validationError("Currency is required (RWF or USD).", currencyTxt);
        return;
    }
    if (!currency.equals("RWF") && !currency.equals("USD")) {
        validationError("Currency must be RWF or USD.", currencyTxt);
        return;
    }
    if (method.isEmpty()) {
        validationError("Payment method is required (e.g. CASH, MOMO, CARD).", methodTxt);
        return;
    }

    long reservationId;
    double amount;
    try {
        reservationId = Long.parseLong(resIdStr);
    } catch (NumberFormatException e) {
        validationError("Reservation ID must be a whole number.", resIdTxt);
        return;
    }
    try {
        amount = Double.parseDouble(amountStr);
    } catch (NumberFormatException e) {
        validationError("Amount must be a number (for example 50000 or 120.50).", amountTxt);
        return;
    }
    if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
        validationError("Amount must be greater than zero.", amountTxt);
        return;
    }

    Session session = null;
    Transaction tx = null;
    try {
        session = HibernateUtil.getSessionFactory().openSession();
        tx = session.beginTransaction();

        // 1. Find the reservation using a safe HQL query instead of session.get()
        Reservation res = (Reservation) session.createQuery("from Reservation r where r.id = :id")
                .setParameter("id", reservationId)
                .uniqueResult();

        if (res == null) {
            validationError("Reservation with ID " + reservationId + " does not exist.", resIdTxt);
            if (tx != null) tx.rollback();
            return;
        }

        // 2. Create and save the payment
        Payment payment = new Payment();
        payment.setReservation(res);
        payment.setAmount(amount);
        payment.setCurrency(currency);
        payment.setPaymentMethod(method);
        payment.setPaymentDate(LocalDate.now());
        payment.setPaymentStatus("COMPLETED");

        session.save(payment);
        tx.commit(); // Saves to PostgreSQL

        showInfo("Payment processed successfully!");
        resIdTxt.setText("");
        amountTxt.setText("");
        currencyTxt.setText("");
        methodTxt.setText("");

        // 3. Refresh table instantly
        loadReservationTable();

    } catch (Exception ex) {
        if (tx != null) tx.rollback();
        showError("Payment Error", messageOf(ex));
    } finally {
        if (session != null && session.isOpen()) {
            session.close();
        }
    }
    }//GEN-LAST:event_processPaymentBtnActionPerformed

    private void clearBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_clearBtnActionPerformed
        // TODO add your handling code here:
        clearFields();
    }//GEN-LAST:event_clearBtnActionPerformed

    private void refreshBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshBtnActionPerformed
        // TODO add your handling code here:
        loadReservationTable();
    }//GEN-LAST:event_refreshBtnActionPerformed

    private void updateBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_updateBtnActionPerformed
        String idText = idTxt.getText().trim();
        if (idText.isEmpty()) {
            validationError("Please enter the Reservation ID you want to update.", idTxt);
            return;
        }
        long reservationId;
        try {
            reservationId = Long.parseLong(idText);
        } catch (NumberFormatException e) {
            validationError("Reservation ID must be a whole number.", idTxt);
            return;
        }
        ReservationInput in = readReservationInput();
        if (in == null) {
            return;
        }

        Reservation res = null;
        Session session = null;
        Transaction tx = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();

            res = (Reservation) session.get(Reservation.class, reservationId);
            Guest guest = (Guest) session.get(Guest.class, in.guestId);
            Room room = (Room) session.get(Room.class, in.roomId);

            if (res == null) {
                tx.rollback();
                showError("Not Found", "Reservation with ID " + reservationId + " not found.");
                return;
            }
            if (guest == null) {
                tx.rollback();
                showError("Error", "Guest with ID " + in.guestId + " not found in database!");
                return;
            }
            if (room == null) {
                tx.rollback();
                showError("Error", "Room with ID " + in.roomId + " not found in database!");
                return;
            }

            session.evict(res);
            res.setGuest(guest);
            res.setRoom(room);
            res.setCheckInDate(in.checkIn);
            res.setCheckOutDate(in.checkOut);
            res.setNumberOfGuests(in.guests);
            tx.commit();
        } catch (Exception ex) {
            rollbackQuietly(tx);
            showError("Database Error", "Could not load reservation data: " + messageOf(ex));
            return;
        } finally {
            closeSession(session);
        }

        try {
            new ReservationService().updateReservation(res);
            showInfo("Reservation updated successfully!");
            clearFields();
            loadReservationTable();
        } catch (Exception ex) {
            showError("Update Error", messageOf(ex));
        }
    }//GEN-LAST:event_updateBtnActionPerformed

    private void newGuestBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_newGuestBtnActionPerformed
        // TODO add your handling code here:
        javax.swing.JTextField fullNameField = new javax.swing.JTextField(15);
        javax.swing.JTextField emailField = new javax.swing.JTextField(15);
        javax.swing.JTextField phoneField = new javax.swing.JTextField(10);
        javax.swing.JTextField idNumField = new javax.swing.JTextField(10);

        javax.swing.JPanel panel = new javax.swing.JPanel(new java.awt.GridLayout(0, 1, 5, 5));
        panel.add(new javax.swing.JLabel("Full Name:"));
        panel.add(fullNameField);
        panel.add(new javax.swing.JLabel("Email:"));
        panel.add(emailField);
        panel.add(new javax.swing.JLabel("Phone:"));
        panel.add(phoneField);
        panel.add(new javax.swing.JLabel("Identification Number (National ID/Passport):"));
        panel.add(idNumField);

        while (true) {
            int result = JOptionPane.showConfirmDialog(this, panel, "Register New Guest",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            String fullName = fullNameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String idNumber = idNumField.getText().trim();

            if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty() || idNumber.isEmpty()) {
                validationError("Full name, email, phone and identification number are all required.", null);
                continue;
            }
            if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
                validationError("Please enter a valid email address (e.g. name@example.com).", null);
                continue;
            }

            Session session = null;
            Transaction tx = null;
            try {
                session = HibernateUtil.getSessionFactory().openSession();
                tx = session.beginTransaction();

                Guest guest = new Guest();
                guest.setFullName(fullName);
                guest.setEmail(email);
                guest.setPhone(phone);
                guest.setIdentificationNumber(idNumber);

                session.save(guest);
                tx.commit();

                Long newId = guest.getId();
                guestIdTxt.setText(String.valueOf(newId));
                showInfo("Guest saved successfully! Guest ID: " + newId);
            } catch (Exception ex) {
                rollbackQuietly(tx);
                showError("Database Error", "Could not save guest: " + messageOf(ex));
            } finally {
                closeSession(session);
            }
            return;
        }
    }//GEN-LAST:event_newGuestBtnActionPerformed

    private void newRoomBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_newRoomBtnActionPerformed
        // TODO add your handling code here:
        javax.swing.JTextField roomNumberField = new javax.swing.JTextField(10);
        javax.swing.JComboBox<RoomType> roomTypeCombo = new javax.swing.JComboBox<RoomType>(RoomType.values());
        javax.swing.JTextField capacityField = new javax.swing.JTextField(5);
        javax.swing.JTextField priceField = new javax.swing.JTextField(10);
        javax.swing.JComboBox<RoomStatus> statusCombo = new javax.swing.JComboBox<RoomStatus>(RoomStatus.values());
        statusCombo.setSelectedItem(RoomStatus.AVAILABLE);

        javax.swing.JPanel panel = new javax.swing.JPanel(new java.awt.GridLayout(0, 1, 5, 5));
        panel.add(new javax.swing.JLabel("Room Number:"));
        panel.add(roomNumberField);
        panel.add(new javax.swing.JLabel("Room Type:"));
        panel.add(roomTypeCombo);
        panel.add(new javax.swing.JLabel("Capacity:"));
        panel.add(capacityField);
        panel.add(new javax.swing.JLabel("Price Per Night:"));
        panel.add(priceField);
        panel.add(new javax.swing.JLabel("Status:"));
        panel.add(statusCombo);

        while (true) {
            int result = JOptionPane.showConfirmDialog(this, panel, "Add New Room",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            String roomNum = roomNumberField.getText().trim();
            RoomType type = (RoomType) roomTypeCombo.getSelectedItem();
            RoomStatus status = (RoomStatus) statusCombo.getSelectedItem();
            String capacityStr = capacityField.getText().trim();
            String priceStr = priceField.getText().trim();

            if (roomNum.isEmpty()) {
                validationError("Room number is required.", null);
                continue;
            }
            int capacity;
            double price;
            try {
                capacity = Integer.parseInt(capacityStr);
            } catch (NumberFormatException e) {
                validationError("Capacity must be a whole number (for example 2).", null);
                continue;
            }
            if (capacity <= 0) {
                validationError("Capacity must be at least 1.", null);
                continue;
            }
            try {
                price = Double.parseDouble(priceStr);
            } catch (NumberFormatException e) {
                validationError("Price per night must be a number (for example 45000 or 80.50).", null);
                continue;
            }
            if (Double.isNaN(price) || Double.isInfinite(price) || price < 0) {
                validationError("Price per night must be zero or more.", null);
                continue;
            }

            Session session = null;
            Transaction tx = null;
            try {
                session = HibernateUtil.getSessionFactory().openSession();
                tx = session.beginTransaction();

                Room room = new Room();
                room.setRoomNumber(roomNum);
                room.setRoomType(type);
                room.setCapacity(capacity);
                room.setPricePerNight(price);
                room.setStatus(status);

                session.save(room);
                tx.commit();

                Long newId = room.getId();
                roomIdTxt.setText(String.valueOf(newId));
                showInfo("Room saved successfully! Room ID: " + newId);
            } catch (Exception ex) {
                rollbackQuietly(tx);
                showError("Database Error", "Could not save room: " + messageOf(ex));
            } finally {
                closeSession(session);
            }
            return;
        }
    }//GEN-LAST:event_newRoomBtnActionPerformed

    private void searchBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchBtnActionPerformed
        // TODO add your handling code here:
        String searchIdText = idTxt.getText().trim();
        if (searchIdText.isEmpty()) {
            validationError("Please enter a Reservation ID to search.", idTxt);
            return;
        }
        long resId;
        try {
            resId = Long.parseLong(searchIdText);
        } catch (NumberFormatException e) {
            validationError("Reservation ID must be a whole number.", idTxt);
            return;
        }

        Session session = null;
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            Reservation res = (Reservation) session.get(Reservation.class, resId);

            if (res == null) {
                JOptionPane.showMessageDialog(this, "Reservation with ID " + resId + " not found.",
                        "Not Found", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Guest g = res.getGuest();
            Room r = res.getRoom();
            guestIdTxt.setText(g != null ? String.valueOf(g.getId()) : "");
            roomIdTxt.setText(r != null ? String.valueOf(r.getId()) : "");
            checkInTxt.setText(res.getCheckInDate() != null ? res.getCheckInDate().toString() : "");
            checkOutTxt.setText(res.getCheckOutDate() != null ? res.getCheckOutDate().toString() : "");
            guestsNumTxt.setText(String.valueOf(res.getNumberOfGuests()));

            JOptionPane.showMessageDialog(this, "Reservation found and loaded!", "Success",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            showError("Search Error", "Search Error: " + messageOf(ex));
        } finally {
            closeSession(session);
        }
    }//GEN-LAST:event_searchBtnActionPerformed
 private void clearFields() {
        if (idTxt != null) idTxt.setText("");
        if (guestIdTxt != null) guestIdTxt.setText("");
        if (roomIdTxt != null) roomIdTxt.setText("");
        if (checkInTxt != null) checkInTxt.setText("");
        if (checkOutTxt != null) checkOutTxt.setText("");
        if (guestsNumTxt != null) guestsNumTxt.setText("");
    }
 
 
    /**
     * 
     * 
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(ReceptionistDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ReceptionistDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ReceptionistDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ReceptionistDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ReceptionistDashboard().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addBtn;
    private javax.swing.JTextField amountTxt;
    private javax.swing.JTextField checkInTxt;
    private javax.swing.JTextField checkOutTxt;
    private javax.swing.JButton clearBtn;
    private javax.swing.JTextField currencyTxt;
    private javax.swing.JButton deleteBtn;
    private javax.swing.JTextField guestIdTxt;
    private javax.swing.JTextField guestsNumTxt;
    private javax.swing.JTextField idTxt;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField methodTxt;
    private javax.swing.JButton newGuestBtn;
    private javax.swing.JButton newRoomBtn;
    private javax.swing.JButton processPaymentBtn;
    private javax.swing.JButton refreshBtn;
    private javax.swing.JTextField resIdTxt;
    private javax.swing.JTable reservationTable;
    private javax.swing.JTextField roomIdTxt;
    private javax.swing.JButton searchBtn;
    private javax.swing.JButton updateBtn;
    // End of variables declaration//GEN-END:variables
}
