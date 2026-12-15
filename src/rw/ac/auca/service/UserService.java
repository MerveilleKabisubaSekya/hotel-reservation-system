/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 *
 * @author Admin
 */
package rw.ac.auca.service;
 
import java.util.List;
import rw.ac.auca.dao.UserDao;
import rw.ac.auca.exception.DuplicateRecordException;
import rw.ac.auca.exception.InvalidCredentialsException;
import rw.ac.auca.model.User;
 
public class UserService {
 
    private final UserDao userDao = new UserDao();
 
    private static boolean same(String a, String b) {
        return a != null && a.equals(b);
    }
 
    public User registerUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User details are required.");
        }
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        // Check uniqueness of username or email
        List<User> existingUsers = userDao.getAllUsers();
        if (existingUsers != null) {
            for (User u : existingUsers) {
                if (same(u.getUsername(), user.getUsername())) {
                    throw new DuplicateRecordException("Username '" + user.getUsername() + "' is already taken.");
                }
                if (user.getEmail() != null && same(u.getEmail(), user.getEmail())) {
                    throw new DuplicateRecordException("Email '" + user.getEmail() + "' is already registered.");
                }
            }
        }
        return userDao.saveUser(user);
    }
 
    public User login(String username, String password) {
        List<User> users = userDao.getAllUsers();
        if (users != null) {
            for (User u : users) {
                if (same(u.getUsername(), username) && same(u.getPassword(), password)) {
                    if (!u.isActive()) {
                        throw new InvalidCredentialsException("Account is deactivated.");
                    }
                    return u; // Login successful, returns the user with their role.
                }
            }
        }
        throw new InvalidCredentialsException("Invalid username or password.");
    }
 
    public List<User> getAllUsers() {
        return userDao.getAllUsers();
    }
}
 