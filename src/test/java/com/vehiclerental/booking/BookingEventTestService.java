 
package com.vehiclerental.booking;
 
import com.vehiclerental.booking.service.BookingEventService;
 
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
 
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
 
@SpringBootTest
class BookingEventServiceTest {
 
    @Autowired
    private BookingEventService bookingEventService;
 
    @Test
    void testBookingCreatedEvent() {
        assertDoesNotThrow(() ->
                bookingEventService.publishBookingEvent(
                        1L, "BOOKING_CREATED"));
    }
 
    @Test
    void testBookingCancelledEvent() {
        assertDoesNotThrow(() ->
                bookingEventService.publishBookingEvent(
                        2L, "BOOKING_CANCELLED"));
    }
 
    @Test
    void testRentalStartedEvent() {
        assertDoesNotThrow(() ->
                bookingEventService.publishBookingEvent(
                        3L, "RENTAL_STARTED"));
    }
 
    @Test
    void testRentalCompletedEvent() {
        assertDoesNotThrow(() ->
                bookingEventService.publishBookingEvent(
                        4L, "RENTAL_COMPLETED"));
    }
}