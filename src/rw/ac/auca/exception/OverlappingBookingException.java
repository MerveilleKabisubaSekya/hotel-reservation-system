/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package rw.ac.auca.exception;

/**
 *
 * @author Admin
 */
public class OverlappingBookingException extends RuntimeException{
    public OverlappingBookingException(String message) {
        super(message);
    }
}
