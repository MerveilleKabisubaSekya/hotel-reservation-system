/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package rw.ac.auca.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import rw.ac.auca.model.Reservation;
import java.util.List;


/**
 *
 * @author Admin
 */
public class ReservationDao {
    public Reservation saveReservation(Reservation resObj) {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            Transaction tr = ss.beginTransaction();
            ss.save(resObj);
            tr.commit();
            ss.close();
            return resObj;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public List<Reservation> getAllReservations() {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            List<Reservation> list = ss.createQuery("from Reservation").list();
            ss.close();
            return list;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public Reservation getReservationById(Long id) {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            Reservation res = (Reservation)ss.get(Reservation.class, id);
            ss.close();
            return res;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public Reservation updateReservation(Reservation resObj) {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            Transaction tr = ss.beginTransaction();
            ss.update(resObj);
            tr.commit();
            ss.close();
            return resObj;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public Reservation deleteReservation(Reservation resObj) {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            Transaction tr = ss.beginTransaction();
            ss.delete(resObj);
            tr.commit();
            ss.close();
            return resObj;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }
    
}
