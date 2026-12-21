package com.vehiclerental.booking.service;
 
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
 
import lombok.extern.slf4j.Slf4j;
 
@Service
@Slf4j
public class BookingEventService {
 
    @Async
    public void publishBookingEvent(Long bookingId, String event) {
 
        log.info("Booking Event: {} for Booking ID: {}",
                event, bookingId);
    }
}