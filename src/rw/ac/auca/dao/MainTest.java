package rw.ac.auca.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import rw.ac.auca.model.Guest;

public class MainTest {
    public static void main(String[] args) {
        System.out.println("Testing Hibernate connection to Oracle...");

        Session session = null;
        Transaction transaction = null;

        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();

            Guest guest = new Guest(
                "Merveille Kabisuba",
                "merveille@example.com",
                "0780000000",
                "1200380000000000"
            );

            session.save(guest);
            transaction.commit();
            System.out.println("Success! Guest saved and tables created in Oracle.");

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            System.err.println("Database test failed:");
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
            try {
                HibernateUtil.getSessionFactory().close();
            } catch (Throwable ignored) {
            }
            System.exit(0);
        }
    }
}