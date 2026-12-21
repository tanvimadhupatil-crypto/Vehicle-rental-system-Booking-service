package com.vehiclerental.booking.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Parameter;
import com.vehiclerental.booking.client.VehicleClient;
import com.vehiclerental.booking.dto.BookingRequest;
import com.vehiclerental.booking.dto.BookingResponse;
import com.vehiclerental.booking.service.BookingService;

import lombok.RequiredArgsConstructor;

/**
 * REST Controller for managing vehicle rental reservations.
 *
 * Coordinates booking creation, customer booking history, lifecycle transitions
 * (PENDING -> CONFIRMED -> COMPLETED / CANCELLED), and inter-service data resolution.
 * Automatically resolves customer identity from centralized Gateway JWT headers.
 */
@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;
    private final VehicleClient vehicleClient;

    /**
     * Creates a new vehicle rental booking in PENDING state.
     * The customer provides only the vehicleId and rental dates.
     * The system automatically fetches the vehicle's official daily rate from vehicle-service via OpenFeign.
     *
     * @param request JSON body with vehicleId, startDate, and endDate
     * @param userEmail injected automatically by API Gateway from verified JWT claims
     * @param pricePerDay optional internal override; if null, auto-fetched from Vehicle Service
     * @param authentication Spring Security context established by GatewayAuthenticationFilter
     * @return 201 CREATED with BookingResponse details and total calculated amount
     */
    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(
            @RequestBody BookingRequest request,
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Email", required = false) String userEmail,
            @Parameter(hidden = true) @RequestParam(required = false) BigDecimal pricePerDay,
            Authentication authentication) {

        String email = resolveEmail(authentication, userEmail);

        BigDecimal effectivePrice = pricePerDay;
        if (effectivePrice == null && request != null && request.getVehicleId() != null && vehicleClient != null) {
            try {
                effectivePrice = BigDecimal.valueOf(vehicleClient.getPricePerDay(request.getVehicleId()));
            } catch (Exception e) {
                throw new IllegalArgumentException("Could not fetch vehicle price: " + e.getMessage());
            }
        }
        if (effectivePrice == null) {
            throw new IllegalArgumentException("Could not determine vehicle price for vehicle ID: " 
                    + (request != null ? request.getVehicleId() : "null"));
        }

        BookingResponse response = bookingService.createBooking(
                request, email, effectivePrice);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Retrieves all bookings created by the currently authenticated user.
     *
     * @param userEmail injected automatically by API Gateway
     * @param authentication Spring Security context
     * @return 200 OK with list of personal BookingResponse objects
     */
    @GetMapping("/my")
    public ResponseEntity<List<BookingResponse>> getMyBookings(
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Email", required = false) String userEmail,
            Authentication authentication) {

        String email = resolveEmail(authentication, userEmail);
        return ResponseEntity.ok(
                bookingService.getMyBookings(email));
    }

    /**
     * Retrieves all bookings across the entire system.
     * Restricted to ROLE_ADMIN via centralized Gateway RBAC.
     *
     * @return 200 OK with list of all BookingResponse records
     */
    @GetMapping
    public ResponseEntity<List<BookingResponse>> getAllBookings() {

        return ResponseEntity.ok(
                bookingService.getAllBookings());
    }

    /**
     * Retrieves a single booking record by its unique booking ID.
     *
     * @param id the booking ID
     * @return 200 OK with BookingResponse details
     */
    @GetMapping("/{id}")
    public ResponseEntity<BookingResponse> getBooking(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                bookingService.getBooking(id));
    }

    /**
     * Cancels an active reservation requested by the customer.
     *
     * @param id the booking ID to cancel
     * @param userEmail injected automatically by API Gateway
     * @param authentication Spring Security context
     * @return 200 OK with updated BookingResponse having CANCELLED status
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(
            @PathVariable Long id,
            @Parameter(hidden = true) @RequestHeader(value = "X-User-Email", required = false) String userEmail,
            Authentication authentication) {

        String email = resolveEmail(authentication, userEmail);
        return ResponseEntity.ok(
                bookingService.cancelBooking(id, email));
    }

    /**
     * Confirms a booking upon successful payment verification.
     * Accessible by ADMINISTRATOR or internal service Feign calls.
     *
     * @param id the booking ID to confirm
     * @return 200 OK with updated BookingResponse having CONFIRMED status
     */
    @PutMapping("/{id}/confirm")
    public ResponseEntity<BookingResponse> confirmBooking(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                bookingService.confirmBooking(id));
    }

    /**
     * Marks the vehicle as handed over to the customer and starts the rental.
     * Accessible by ADMINISTRATOR.
     *
     * @param id the booking ID
     * @return 200 OK with updated BookingResponse
     */
    @PutMapping("/{id}/start")
    public ResponseEntity<BookingResponse> startRental(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                bookingService.startRental(id));
    }

    /**
     * Marks the vehicle as returned and completes the rental lifecycle.
     * Accessible by ADMINISTRATOR.
     *
     * @param id the booking ID
     * @return 200 OK with updated BookingResponse having COMPLETED status
     */
    @PutMapping("/{id}/complete")
    public ResponseEntity<BookingResponse> completeRental(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                bookingService.completeRental(id));
    }

    /**
     * Helper method: extracts logged-in email from Spring Security context or Gateway Header fallback.
     */
    private String resolveEmail(Authentication authentication, String headerEmail) {
        if (authentication != null && authentication.getName() != null && !authentication.getName().isBlank()) {
            return authentication.getName();
        }
        if (headerEmail != null && !headerEmail.isBlank()) {
            return headerEmail;
        }
        return "customer@vehiclerental.com";
    }
}
 