/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package rw.ac.auca.service;

import java.util.List;
import rw.ac.auca.dao.PaymentDao;
import rw.ac.auca.model.Payment;

/**
 *
 * @author Admin
 */
public class PaymentService {
    private PaymentDao paymentDao = new PaymentDao();

    public Payment processPayment(Payment payment) {
        if (payment.getAmount() <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }
        if (payment.getReservation() == null || payment.getReservation().getId() == null) {
            throw new IllegalArgumentException("Payment must be linked to a valid reservation.");
        }
        return paymentDao.savePayment(payment);
    }

    public List<Payment> getAllPayments() {
        return paymentDao.getAllPayments();
    }

    public Payment getPaymentById(Long id) {
        return paymentDao.getPaymentById(id);
    }
}
