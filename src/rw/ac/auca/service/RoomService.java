/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package rw.ac.auca.service;

import java.util.List;
import rw.ac.auca.dao.RoomDao;
import rw.ac.auca.model.Room;
import rw.ac.auca.model.RoomStatus;

/**
 *
 * @author Admin
 */
public class RoomService {
    private RoomDao roomDao = new RoomDao();

    public Room saveRoom(Room room) {
        if (room.getCapacity() <= 0) {
            throw new IllegalArgumentException("Room capacity must be greater than zero.");
        }
        if (room.getStatus() == null) {
            room.setStatus(RoomStatus.AVAILABLE); // Default status
        }
        return roomDao.saveRoom(room);
    }

    public List<Room> getAllRooms() {
        return roomDao.getAllRooms();
    }

    public Room getRoomById(Long id) {
        Room room = roomDao.getRoomById(id);
        if (room == null) {
            throw new IllegalArgumentException("Room with ID " + id + " does not exist.");
        }
        return room;
    }

    public Room updateRoom(Room room) {
        getRoomById(room.getId());
        return roomDao.updateRoom(room);
    }
    
}
