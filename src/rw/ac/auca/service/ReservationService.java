/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package rw.ac.auca.service;
import rw.ac.auca.dao.GuestDao;
import rw.ac.auca.dao.ReservationDao;
import rw.ac.auca.dao.RoomDao;
import rw.ac.auca.exception.GuestNotFoundException;
import rw.ac.auca.exception.InvalidStayDatesException;
import rw.ac.auca.exception.OverlappingBookingException;
import rw.ac.auca.exception.RoomCapacityExceededException;
import rw.ac.auca.exception.RoomUnavailableException;
import rw.ac.auca.model.Guest;
import rw.ac.auca.model.Reservation;
import rw.ac.auca.model.Room;
import rw.ac.auca.model.RoomStatus;

import java.time.LocalDate;
import java.util.List;
/**
 *
 * @author Admin
 */
public class ReservationService {
    private ReservationDao reservationDao = new ReservationDao();
    private RoomDao roomDao = new RoomDao();
    private GuestDao guestDao = new GuestDao();

    public Reservation createReservation(Reservation reservation) {
    
    LocalDate checkIn = reservation.getCheckInDate();
    LocalDate checkOut = reservation.getCheckOutDate();
    LocalDate today = LocalDate.now();

    // 1. Validate Stay Dates
    if (checkIn == null || checkOut == null || checkIn.isBefore(today)) {
        throw new InvalidStayDatesException("Check-in date cannot be in the past or null.");
    }
    if (!checkIn.isBefore(checkOut)) {
        throw new InvalidStayDatesException("Check-out date must be strictly after the check-in date.");
    }

    // 2. Validate Guest Exists
    if (reservation.getGuest() == null || reservation.getGuest().getId() == null) {
        throw new GuestNotFoundException("Reservation must be assigned to a valid guest.");
    }
    Guest existingGuest = guestDao.getGuestById(reservation.getGuest().getId());
    if (existingGuest == null) {
        throw new GuestNotFoundException("Guest does not exist.");
    }

    // 3. Validate Room Exists and is Available
    if (reservation.getRoom() == null || reservation.getRoom().getId() == null) {
        throw new RoomUnavailableException("Reservation must be assigned to a valid room.");
    }
    Room existingRoom = roomDao.getRoomById(reservation.getRoom().getId());
    if (existingRoom == null) {
        throw new RoomUnavailableException("Room does not exist.");
    }
    if (existingRoom.getStatus() != RoomStatus.AVAILABLE) {
        throw new RoomUnavailableException("Room is currently unavailable.");
    }

    // 4. Validate Room Capacity (Using the field straight from the reservation!)
    if (reservation.getNumberOfGuests() > existingRoom.getCapacity()) {
        throw new RoomCapacityExceededException("Number of guests exceeds room capacity.");
    }

    // 5. Validate No Overlapping Bookings
    List<Reservation> allReservations = reservationDao.getAllReservations();
    if (allReservations != null) {
        for (Reservation existing : allReservations) {
            if (existing.getRoom().getId().equals(existingRoom.getId())) {
                boolean isOverlapping = checkIn.isBefore(existing.getCheckOutDate()) && checkOut.isAfter(existing.getCheckInDate());
                if (isOverlapping) {
                    throw new OverlappingBookingException("Room is already booked for these dates.");
                }
            }
        }
    }

    // Save and return
    return reservationDao.saveReservation(reservation);
}
    public Reservation updateReservation(Reservation reservation) {
        // You can add validation here if needed, or pass straight to DAO
        return reservationDao.updateReservation(reservation);
    }

    public void deleteReservation(Long id) {
        Reservation res = reservationDao.getReservationById(id);
        if (res != null) {
            reservationDao.deleteReservation(res);
        } else {
            throw new RuntimeException("Reservation with ID " + id + " not found.");
        }
    }

    public List<Reservation> getAllReservations() {
        return reservationDao.getAllReservations();
    }
}
