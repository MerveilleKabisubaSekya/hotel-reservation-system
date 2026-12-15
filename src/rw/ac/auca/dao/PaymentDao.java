/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package rw.ac.auca.dao;
import org.hibernate.Session;
import org.hibernate.Transaction;
import rw.ac.auca.model.Payment;
import java.util.List;
/**
 *
 * @author Admin
 */
public class PaymentDao {
    public Payment savePayment(Payment paymentObj) {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            Transaction tr = ss.beginTransaction();
            ss.save(paymentObj);
            tr.commit();
            ss.close();
            return paymentObj;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public List<Payment> getAllPayments() {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            List<Payment> list = ss.createQuery("from Payment").list();
            ss.close();
            return list;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public Payment getPaymentById(Long id) {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            Payment payment = (Payment) ss.get(Payment.class, id);
            ss.close();
            return payment;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public Payment updatePayment(Payment paymentObj) {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            Transaction tr = ss.beginTransaction();
            ss.update(paymentObj);
            tr.commit();
            ss.close();
            return paymentObj;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public Payment deletePayment(Payment paymentObj) {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            Transaction tr = ss.beginTransaction();
            ss.delete(paymentObj);
            tr.commit();
            ss.close();
            return paymentObj;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }
    
}
