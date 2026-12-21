package com.vehiclerental.booking.exception;
 
import java.util.HashMap;
import java.util.Map;
 
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
 
@RestControllerAdvice 
public class GlobalExceptionHandler {
 
    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);
 
    @ExceptionHandler(BookingNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleBookingNotFound(
            BookingNotFoundException ex) {
 
        logger.warn("Booking not found: {}", ex.getMessage());
 
        Map<String, String> error = new HashMap<>();
        error.put("message", ex.getMessage());
 
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }
    /**
     * invalid input exception such as wrong info, negative id etc.
     * @param ex
     * @return
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(
            IllegalArgumentException ex) {
 
        logger.warn("Invalid booking request: {}", ex.getMessage());
 
        Map<String, String> error = new HashMap<>();
        error.put("message", ex.getMessage());
 
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }
    /**
     * This method handles unexpected exceptions that are not handled by more specific handler.
     * such as nullpointer exception, database exception or other unhandled exception errors. 
     * @param ex
     * @return
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneralException(
            Exception ex) {
 
        // Print the complete exception and stack trace in STS Console
        logger.error("Unexpected error in Booking Service:", ex);
 
        Map<String, String> error = new HashMap<>();
        error.put("message", "An unexpected error occurred");
        error.put("error", ex.getClass().getSimpleName());
        error.put("details",
                ex.getMessage() != null ? ex.getMessage() : "No details available");
 
        return new ResponseEntity<>(
                error, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}