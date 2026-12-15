/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package rw.ac.auca.dao;
import org.hibernate.Session;
import org.hibernate.Transaction;
import rw.ac.auca.model.Room;
import java.util.List;

/**
 *
 * @author Admin
 */
public class RoomDao {
    public Room saveRoom(Room roomObj) {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            Transaction tr = ss.beginTransaction();
            ss.save(roomObj);
            tr.commit();
            ss.close();
            return roomObj;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public List<Room> getAllRooms() {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            List<Room> list = ss.createQuery("from Room").list();
            ss.close();
            return list;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public Room getRoomById(Long id) {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            Room room = (Room)ss.get(Room.class, id);
            ss.close();
            return room;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public Room updateRoom(Room roomObj) {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            Transaction tr = ss.beginTransaction();
            ss.update(roomObj);
            tr.commit();
            ss.close();
            return roomObj;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public Room deleteRoom(Room roomObj) {
        try {
            Session ss = HibernateUtil.getSessionFactory().openSession();
            Transaction tr = ss.beginTransaction();
            ss.delete(roomObj);
            tr.commit();
            ss.close();
            return roomObj;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }
    
}
