package com.vehiclerental.booking.entity;

import static org.junit.jupiter.api.Assertions.*;
 
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
 
import org.junit.jupiter.api.Test;
 
class BookingTest {
 
    @Test
    void testBookingGettersAndSetters() {
 
        Booking booking = new Booking();
 
        LocalDate startDate = LocalDate.of(2026, 11, 20);
        LocalDate endDate = LocalDate.of(2026, 11, 25);
        LocalDateTime createdAt =
                LocalDateTime.of(2026, 11, 15, 10, 30);
 
        BigDecimal totalAmount = new BigDecimal("7500.00");
 
        booking.setBookingId(1L);
        booking.setUserEmail("user@gmail.com");
        booking.setVehicleId(101L);
        booking.setStartDate(startDate);
        booking.setEndDate(endDate);
        booking.setTotalAmount(totalAmount);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setCreatedAt(createdAt);
 
        assertEquals(1L, booking.getBookingId());
        assertEquals("user@gmail.com", booking.getUserEmail());
        assertEquals(101L, booking.getVehicleId());
        assertEquals(startDate, booking.getStartDate());
        assertEquals(endDate, booking.getEndDate());
        assertEquals(totalAmount, booking.getTotalAmount());
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertEquals(createdAt, booking.getCreatedAt());
    }
 
    @Test
    void testOnCreateSetsDefaultValues() {
 
        Booking booking = new Booking();
 
        booking.onCreate();
 
        assertNotNull(booking.getCreatedAt());
        assertEquals(BookingStatus.PENDING, booking.getStatus());
    }
 
    @Test
    void testOnCreatePreservesExistingValues() {
 
        Booking booking = new Booking();
 
        LocalDateTime existingDate =
                LocalDateTime.of(2026, 10, 10, 12, 0);
 
        booking.setCreatedAt(existingDate);
        booking.setStatus(BookingStatus.CONFIRMED);
 
        booking.onCreate();
 
        assertEquals(existingDate, booking.getCreatedAt());
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
    }
 
    @Test
    void testOnCreateSetsCreatedAtWhenNull() {
 
        Booking booking = new Booking();
 
        booking.setStatus(BookingStatus.CANCELLED);
 
        booking.onCreate();
 
        assertNotNull(booking.getCreatedAt());
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
    }
 
    @Test
    void testOnCreateSetsStatusWhenNull() {
 
        Booking booking = new Booking();
 
        booking.setCreatedAt(
                LocalDateTime.of(2026, 11, 15, 10, 0));
 
        booking.setStatus(null);
 
        booking.onCreate();
 
        assertNotNull(booking.getCreatedAt());
        assertEquals(BookingStatus.PENDING, booking.getStatus());
    }
}
