  
package com.vehiclerental.booking.service;
 
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
 
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
 
import com.vehiclerental.booking.dto.BookingRequest;
import com.vehiclerental.booking.dto.BookingResponse;
import com.vehiclerental.booking.entity.Booking;
import com.vehiclerental.booking.entity.BookingStatus;
import com.vehiclerental.booking.exception.BookingNotFoundException;
import com.vehiclerental.booking.repository.BookingRepository;
 
import lombok.RequiredArgsConstructor;
 
@Service
@RequiredArgsConstructor
@Transactional
public class BookingService {
 
    private final BookingRepository bookingRepository;
    private final BookingEventService bookingEventService;
 
    private static final Logger logger =
            LoggerFactory.getLogger(BookingService.class);
 
    public BookingResponse createBooking(
            BookingRequest request, String userEmail, BigDecimal pricePerDay) {
 
        if (request == null || userEmail == null || userEmail.isBlank()
                || pricePerDay == null || pricePerDay.compareTo(BigDecimal.ZERO) <= 0
                || request.getVehicleId() == null || request.getVehicleId() <= 0
                || request.getStartDate() == null || request.getEndDate() == null) {
            throw new IllegalArgumentException("Invalid booking details");
        }
 
        LocalDate today = LocalDate.now();
 
        if (request.getStartDate().isBefore(today)) {
            throw new IllegalArgumentException("Start date cannot be in the past");
        }
 
        if (!request.getEndDate().isAfter(request.getStartDate())) {
            throw new IllegalArgumentException("End date must be after start date");
        }
 
        long days = ChronoUnit.DAYS.between(
                request.getStartDate(), request.getEndDate());
 
        BigDecimal totalAmount =
                pricePerDay.multiply(BigDecimal.valueOf(days));
 
        Booking booking = new Booking();
        booking.setUserEmail(userEmail);
        booking.setVehicleId(request.getVehicleId());
        booking.setStartDate(request.getStartDate());
        booking.setEndDate(request.getEndDate());
        booking.setTotalAmount(totalAmount);
        booking.setStatus(BookingStatus.PENDING);
 
        Booking savedBooking = bookingRepository.save(booking);
 
        logger.info("Booking created successfully. ID: {}",
                savedBooking.getBookingId());
 
        bookingEventService.publishBookingEvent(
                savedBooking.getBookingId(), "BOOKING_CREATED");
 
        return convertToResponse(savedBooking);
    }
 
    @Transactional(readOnly = true)
    public List<BookingResponse> getMyBookings(String userEmail) {
 
        return bookingRepository.findByUserEmail(userEmail)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }
 
    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookings() {
 
        return bookingRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }
 
    @Transactional(readOnly = true)
    public BookingResponse getBooking(Long id) {
 
        return convertToResponse(findBooking(id));
    }
    
    
    //CANCEL BOOKING 
    public BookingResponse cancelBooking(Long id, String userEmail) {
    	 
        Booking booking = findBooking(id);
     
        if (!booking.getUserEmail().equals(userEmail)) {
            throw new IllegalArgumentException(
                    "You are not allowed to cancel this booking");
        }
     
        if (booking.getStatus() != BookingStatus.PENDING
                && booking.getStatus() != BookingStatus.CONFIRMED) {
     
            throw new IllegalArgumentException(
                    "Only pending or confirmed bookings can be cancelled");
        }
     
        booking.setStatus(BookingStatus.CANCELLED);
     
        Booking updatedBooking = bookingRepository.save(booking);
     
        logger.info("Booking cancelled. ID: {}", id);
     
        bookingEventService.publishBookingEvent(id, "BOOKING_CANCELLED");
     
        return convertToResponse(updatedBooking);
    }
    
 //start rental 
    public BookingResponse startRental(Long id) {
 
        Booking booking = findBooking(id);
 
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalArgumentException(
                    "Only confirmed bookings can be started");
        }
 
        booking.setStatus(BookingStatus.ONGOING);
 
        Booking updatedBooking = bookingRepository.save(booking);
 
        logger.info("Rental started. Booking ID: {}", id);
 
        bookingEventService.publishBookingEvent(id, "RENTAL_STARTED");
 
        return convertToResponse(updatedBooking);
    }
    
 //complete rental 
    public BookingResponse completeRental(Long id) {
 
        Booking booking = findBooking(id);
 
        if (booking.getStatus() != BookingStatus.ONGOING) {
            throw new IllegalArgumentException(
                    "Only ongoing rentals can be completed");
        }
 
        booking.setStatus(BookingStatus.COMPLETED);
 
        Booking updatedBooking = bookingRepository.save(booking);
 
        logger.info("Rental completed. Booking ID: {}", id);
 
        bookingEventService.publishBookingEvent(id, "RENTAL_COMPLETED");
 
        return convertToResponse(updatedBooking);
    }
 //confirm rental 
    public BookingResponse confirmBooking(Long id) {
    	 
        logger.info("Confirm booking requested. ID: {}", id);
     
        Booking booking = findBooking(id);
     
        logger.info("Booking found. Current status: {}", booking.getStatus());
     
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending bookings can be confirmed");
        }
     
        booking.setStatus(BookingStatus.CONFIRMED);
     
        Booking updatedBooking = bookingRepository.save(booking);
     
        logger.info("Booking saved with status: {}", updatedBooking.getStatus());
     
        return convertToResponse(updatedBooking);
    }
    
    private Booking findBooking(Long id) {
 
        return bookingRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(
                        "Booking not found with ID: " + id));
    }
 
    private BookingResponse convertToResponse(Booking booking) {
 
        return BookingResponse.builder()
                .bookingId(booking.getBookingId())
                .userEmail(booking.getUserEmail())
                .vehicleId(booking.getVehicleId())
                .startDate(booking.getStartDate())
                .endDate(booking.getEndDate())
                .totalAmount(booking.getTotalAmount())
                .status(booking.getStatus())
                .createdAt(booking.getCreatedAt())
                .build();
    }
}