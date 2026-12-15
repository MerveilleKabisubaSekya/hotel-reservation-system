/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package rw.ac.auca.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import rw.ac.auca.model.User;
import java.util.List;

/**
 *
 * @author Admin
 */
public class UserDao {
    public User saveUser(User userObj) {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            Transaction tr = ss.beginTransaction();
            ss.save(userObj);
            tr.commit();
            ss.close();
            return userObj;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public List<User> getAllUsers() {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            List<User> list = ss.createQuery("from User").list();
            ss.close();
            return list;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public User getUserById(Long id) {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            User user = (User) ss.get(User.class, id);
            ss.close();
            return user;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public User updateUser(User userObj) {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            Transaction tr = ss.beginTransaction();
            ss.update(userObj);
            tr.commit();
            ss.close();
            return userObj;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public User deleteUser(User userObj) {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            Transaction tr = ss.beginTransaction();
            ss.delete(userObj);
            tr.commit();
            ss.close();
            return userObj;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }
}
