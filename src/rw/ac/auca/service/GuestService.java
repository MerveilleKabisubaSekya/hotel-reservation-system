/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package rw.ac.auca.service;
import rw.ac.auca.model.User;
import java.util.List;
import rw.ac.auca.dao.GuestDao;
import rw.ac.auca.exception.GuestNotFoundException;
import rw.ac.auca.model.Guest;

/**
 *
 * @author Admin
 */
public class GuestService {
    private GuestDao guestDao = new GuestDao();

    public Guest registerGuest(Guest guest) {
        if (guest.getFullName() == null || guest.getFullName().trim().isEmpty()) {
            throw new IllegalArgumentException("Guest full name cannot be empty.");
        }
        return guestDao.registerGuest(guest);
    }

    public List<Guest> getAllGuests() {
        return guestDao.getAllGuests();
    }

    public Guest getGuestById(Long id) {
        Guest guest = guestDao.getGuestById(id);
        if (guest == null) {
            throw new GuestNotFoundException("Guest with ID " + id + " was not found.");
        }
        return guest;
    }

    public Guest updateGuest(Guest guest) {
        getGuestById(guest.getId()); // Ensure it exists first
        return guestDao.updateGuest(guest);
    }
    public Guest findOrCreateGuestForUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("No logged-in user.");
        }
        String email = user.getEmail() == null ? "" : user.getEmail().trim();
        if (!email.isEmpty()) {
            List<Guest> all = guestDao.getAllGuests();
            if (all != null) {
                for (Guest g : all) {
                    if (g.getEmail() != null && g.getEmail().trim().equalsIgnoreCase(email)) {
                        return g;
                    }
                }
            }
        }
        Guest guest = new Guest();
        guest.setFullName(user.getUsername());
        guest.setEmail(email);
        guest.setPhone("");
        guest.setIdentificationNumber("USER-" + user.getId());
        return guestDao.registerGuest(guest);
    }
}
