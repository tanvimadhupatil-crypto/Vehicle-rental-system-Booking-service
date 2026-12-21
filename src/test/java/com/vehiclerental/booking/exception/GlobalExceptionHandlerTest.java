package com.vehiclerental.booking.exception;

import static org.junit.jupiter.api.Assertions.*;
 
import java.util.Map;
 
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
 
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
 
class GlobalExceptionHandlerTest {
 
    private GlobalExceptionHandler exceptionHandler;
 
    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }
 
    @Test
    void testBookingNotFoundException() {
 
        BookingNotFoundException exception =
                new BookingNotFoundException("Booking not found");
 
        assertEquals("Booking not found", exception.getMessage());
    }
 
    @Test
    void testHandleBookingNotFound() {
 
        BookingNotFoundException exception =
                new BookingNotFoundException("Booking not found");
 
        ResponseEntity<Map<String, String>> response =
                exceptionHandler.handleBookingNotFound(exception);
 
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
 
        assertNotNull(response.getBody());
 
        assertEquals("Booking not found",
                response.getBody().get("message"));
    }
 
    @Test
    void testHandleIllegalArgument() {
 
        IllegalArgumentException exception =
                new IllegalArgumentException("Invalid booking request");
 
        ResponseEntity<Map<String, String>> response =
                exceptionHandler.handleIllegalArgument(exception);
 
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
 
        assertNotNull(response.getBody());
 
        assertEquals("Invalid booking request",
                response.getBody().get("message"));
    }
 
    @Test
    void testHandleGeneralException() {
 
        Exception exception =
                new RuntimeException("Database connection failed");
 
        ResponseEntity<Map<String, String>> response =
                exceptionHandler.handleGeneralException(exception);
 
        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR,
                response.getStatusCode());
 
        assertNotNull(response.getBody());
 
        assertEquals(
                "An unexpected error occurred",
                response.getBody().get("message"));
 
        assertEquals(
                "RuntimeException",
                response.getBody().get("error"));
 
        assertEquals(
                "Database connection failed",
                response.getBody().get("details"));
    }
 
    @Test
    void testHandleGeneralExceptionWithNullMessage() {
 
        Exception exception = new RuntimeException();
 
        ResponseEntity<Map<String, String>> response =
                exceptionHandler.handleGeneralException(exception);
 
        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR,
                response.getStatusCode());
 
        assertNotNull(response.getBody());
 
        assertEquals(
                "No details available",
                response.getBody().get("details"));
    }
}
