 
package com.vehiclerental.booking;
 
import com.vehiclerental.booking.dto.BookingRequest;
import com.vehiclerental.booking.dto.BookingResponse;
import com.vehiclerental.booking.entity.Booking;
import com.vehiclerental.booking.entity.BookingStatus;
import com.vehiclerental.booking.exception.BookingNotFoundException;
import com.vehiclerental.booking.repository.BookingRepository;
import com.vehiclerental.booking.service.BookingEventService;
import com.vehiclerental.booking.service.BookingService;
 
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
 
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
 
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
 
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
 
@ExtendWith(MockitoExtension.class)
class BookingServiceTest {
 
    @Mock
    private BookingRepository bookingRepository;
 
    @Mock
    private BookingEventService bookingEventService;
 
    @InjectMocks
    private BookingService bookingService;
 
    private Booking booking;
 
    @BeforeEach
    void setup() {
 
        booking = new Booking();
 
        booking.setBookingId(1L);
        booking.setUserEmail("user@gmail.com");
        booking.setVehicleId(101L);
 
        booking.setStartDate(LocalDate.now().plusDays(1));
        booking.setEndDate(LocalDate.now().plusDays(3));
 
        booking.setTotalAmount(new BigDecimal("2000"));
        booking.setStatus(BookingStatus.PENDING);
    }
 
    private BookingRequest validRequest() {
 
        BookingRequest request = new BookingRequest();
 
        request.setVehicleId(101L);
        request.setStartDate(LocalDate.now().plusDays(1));
        request.setEndDate(LocalDate.now().plusDays(3));
 
        return request;
    }
 
    // CREATE BOOKING
 
    @Test
    void testCreateBooking() {
 
        when(bookingRepository.save(any(Booking.class)))
                .thenReturn(booking);
 
        BookingResponse response =
                bookingService.createBooking(
                        validRequest(),
                        "user@gmail.com",
                        new BigDecimal("1000"));
 
        assertNotNull(response);
        assertEquals(1L, response.getBookingId());
        assertEquals(BookingStatus.PENDING, response.getStatus());
 
        verify(bookingRepository).save(any(Booking.class));
 
        verify(bookingEventService)
                .publishBookingEvent(1L, "BOOKING_CREATED");
    }
 
    @Test
    void testCreateBookingNullRequest() {
 
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking(
                        null,
                        "user@gmail.com",
                        new BigDecimal("1000")));
    }
 
    @Test
    void testCreateBookingNullEmail() {
 
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking(
                        validRequest(),
                        null,
                        new BigDecimal("1000")));
    }
 
    @Test
    void testCreateBookingEmptyEmail() {
 
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking(
                        validRequest(),
                        "",
                        new BigDecimal("1000")));
    }
 
    @Test
    void testCreateBookingBlankEmail() {
 
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking(
                        validRequest(),
                        "   ",
                        new BigDecimal("1000")));
    }
 
    @Test
    void testCreateBookingNullPrice() {
 
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking(
                        validRequest(),
                        "user@gmail.com",
                        null));
    }
 
    @Test
    void testCreateBookingZeroPrice() {
 
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking(
                        validRequest(),
                        "user@gmail.com",
                        BigDecimal.ZERO));
    }
 
    @Test
    void testCreateBookingNegativePrice() {
 
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking(
                        validRequest(),
                        "user@gmail.com",
                        new BigDecimal("-100")));
    }
 
    @Test
    void testCreateBookingInvalidVehicleId() {
 
        BookingRequest request = validRequest();
        request.setVehicleId(0L);
 
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking(
                        request,
                        "user@gmail.com",
                        new BigDecimal("1000")));
    }
 
    @Test
    void testCreateBookingPastStartDate() {
 
        BookingRequest request = validRequest();
 
        request.setStartDate(LocalDate.now().minusDays(1));
        request.setEndDate(LocalDate.now().plusDays(2));
 
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking(
                        request,
                        "user@gmail.com",
                        new BigDecimal("1000")));
    }
 
    @Test
    void testCreateBookingSameDates() {
 
        BookingRequest request = validRequest();
 
        request.setStartDate(LocalDate.now().plusDays(2));
        request.setEndDate(LocalDate.now().plusDays(2));
 
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking(
                        request,
                        "user@gmail.com",
                        new BigDecimal("1000")));
    }
 
    @Test
    void testCreateBookingEndDateBeforeStartDate() {
 
        BookingRequest request = validRequest();
 
        request.setStartDate(LocalDate.now().plusDays(3));
        request.setEndDate(LocalDate.now().plusDays(1));
 
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking(
                        request,
                        "user@gmail.com",
                        new BigDecimal("1000")));
    }
 
    // GET MY BOOKINGS
 
    @Test
    void testGetMyBookings() {
 
        when(bookingRepository.findByUserEmail("user@gmail.com"))
                .thenReturn(List.of(booking));
 
        List<BookingResponse> result =
                bookingService.getMyBookings("user@gmail.com");
 
        assertEquals(1, result.size());
        assertEquals("user@gmail.com", result.get(0).getUserEmail());
    }
 
    @Test
    void testGetMyBookingsEmpty() {
 
        when(bookingRepository.findByUserEmail("user@gmail.com"))
                .thenReturn(List.of());
 
        List<BookingResponse> result =
                bookingService.getMyBookings("user@gmail.com");
 
        assertTrue(result.isEmpty());
    }
 
    // GET ALL BOOKINGS
 
    @Test
    void testGetAllBookings() {
 
        when(bookingRepository.findAll())
                .thenReturn(List.of(booking));
 
        List<BookingResponse> result =
                bookingService.getAllBookings();
 
        assertEquals(1, result.size());
    }
 
    @Test
    void testGetAllBookingsEmpty() {
 
        when(bookingRepository.findAll())
                .thenReturn(List.of());
 
        List<BookingResponse> result =
                bookingService.getAllBookings();
 
        assertTrue(result.isEmpty());
    }
 
    // GET BOOKING BY ID
 
    @Test
    void testGetBooking() {
 
        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));
 
        BookingResponse response =
                bookingService.getBooking(1L);
 
        assertNotNull(response);
        assertEquals(1L, response.getBookingId());
        assertEquals("user@gmail.com", response.getUserEmail());
    }
 
    @Test
    void testGetBookingNotFound() {
 
        when(bookingRepository.findById(99L))
                .thenReturn(Optional.empty());
 
        assertThrows(BookingNotFoundException.class,
                () -> bookingService.getBooking(99L));
    }
 
    // CANCEL BOOKING
 
    @Test
    void testCancelPendingBooking() {
 
        booking.setStatus(BookingStatus.PENDING);
 
        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));
 
        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
 
        BookingResponse response =
                bookingService.cancelBooking(1L, "user@gmail.com");
 
        assertEquals(BookingStatus.CANCELLED, response.getStatus());
 
        verify(bookingEventService)
                .publishBookingEvent(1L, "BOOKING_CANCELLED");
    }
 
    @Test
    void testCancelConfirmedBooking() {
 
        booking.setStatus(BookingStatus.CONFIRMED);
 
        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));
 
        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
 
        BookingResponse response =
                bookingService.cancelBooking(1L, "user@gmail.com");
 
        assertEquals(BookingStatus.CANCELLED, response.getStatus());
    }
 
    @Test
    void testCancelOtherUserBooking() {
 
        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));
 
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.cancelBooking(
                        1L, "other@gmail.com"));
    }
 
    @Test
    void testCancelOngoingBooking() {
 
        booking.setStatus(BookingStatus.ONGOING);
 
        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));
 
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.cancelBooking(
                        1L, "user@gmail.com"));
    }
 
    @Test
    void testCancelCompletedBooking() {
 
        booking.setStatus(BookingStatus.COMPLETED);
 
        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));
 
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.cancelBooking(
                        1L, "user@gmail.com"));
    }
 
 // START RENTAL
    
    @Test
    void testStartRental() {
     
        booking.setStatus(BookingStatus.CONFIRMED);
     
        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));
     
        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
     
        BookingResponse response =
                bookingService.startRental(1L);
     
        assertEquals(BookingStatus.ONGOING, response.getStatus());
     
        verify(bookingEventService)
                .publishBookingEvent(1L, "RENTAL_STARTED");
    }
     
    @Test
    void testStartRentalPendingBooking() {
     
        booking.setStatus(BookingStatus.PENDING);
     
        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));
     
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.startRental(1L));
    }
     
    @Test
    void testStartRentalBookingNotFound() {
     
        when(bookingRepository.findById(99L))
                .thenReturn(Optional.empty());
     
        assertThrows(BookingNotFoundException.class,
                () -> bookingService.startRental(99L));
    }
     
     
    // COMPLETE RENTAL
     
    @Test
    void testCompleteRental() {
     
        booking.setStatus(BookingStatus.ONGOING);
     
        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));
     
        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
     
        BookingResponse response =
                bookingService.completeRental(1L);
     
        assertEquals(BookingStatus.COMPLETED, response.getStatus());
     
        verify(bookingEventService)
                .publishBookingEvent(1L, "RENTAL_COMPLETED");
    }
     
    @Test
    void testCompleteRentalConfirmedBooking() {
     
        booking.setStatus(BookingStatus.CONFIRMED);
     
        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));
     
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.completeRental(1L));
    }
     
    @Test
    void testCompleteRentalBookingNotFound() {
     
        when(bookingRepository.findById(99L))
                .thenReturn(Optional.empty());
     
        assertThrows(BookingNotFoundException.class,
                () -> bookingService.completeRental(99L));
    }
    
 // CONFIRM BOOKING
    
    @Test
    void testConfirmBooking() {
     
        booking.setStatus(BookingStatus.PENDING);
     
        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));
     
        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
     
        BookingResponse response =
                bookingService.confirmBooking(1L);
     
        assertEquals(BookingStatus.CONFIRMED, response.getStatus());
     
        verify(bookingRepository).save(any(Booking.class));
    }
     
    @Test
    void testConfirmAlreadyConfirmedBooking() {
     
        booking.setStatus(BookingStatus.CONFIRMED);
     
        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));
     
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.confirmBooking(1L));
     
        verify(bookingRepository, never()).save(any(Booking.class));
    }
     
    @Test
    void testConfirmCancelledBooking() {
     
        booking.setStatus(BookingStatus.CANCELLED);
     
        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));
     
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.confirmBooking(1L));
     
        verify(bookingRepository, never()).save(any(Booking.class));
    }
     
    @Test
    void testConfirmBookingNotFound() {
     
        when(bookingRepository.findById(99L))
                .thenReturn(Optional.empty());
     
        assertThrows(BookingNotFoundException.class,
                () -> bookingService.confirmBooking(99L));
    }
}
 
   