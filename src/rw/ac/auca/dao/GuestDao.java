/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package rw.ac.auca.dao;
import org.hibernate.Session;
import org.hibernate.Transaction;
import rw.ac.auca.model.Guest;
import java.util.List;
/**
 *
 * @author Admin
 */
public class GuestDao {
    // CREATE / REGISTER
    public Guest registerGuest(Guest guestObj) {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            Transaction tr = ss.beginTransaction();
            ss.save(guestObj);
            tr.commit();
            ss.close();
            return guestObj;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    // RETRIEVE ALL
    public List<Guest> getAllGuests() {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            List<Guest> list = ss.createQuery("from Guest").list();
            ss.close();
            return list;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    // RETRIEVE ONE BY ID
    public Guest getGuestById(Long id) {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            Guest guest =(Guest) ss.get(Guest.class, id);
            ss.close();
            return guest;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    // UPDATE
    public Guest updateGuest(Guest guestObj) {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            Transaction tr = ss.beginTransaction();
            ss.update(guestObj);
            tr.commit();
            ss.close();
            return guestObj;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    // DELETE
    public Guest deleteGuest(Guest guestObj) {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            Transaction tr = ss.beginTransaction();
            ss.delete(guestObj);
            tr.commit();
            ss.close();
            return guestObj;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }
    
}
