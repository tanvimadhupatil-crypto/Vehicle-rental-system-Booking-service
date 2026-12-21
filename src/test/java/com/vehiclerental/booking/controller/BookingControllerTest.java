package com.vehiclerental.booking.controller;
 
import com.fasterxml.jackson.databind.ObjectMapper;

import com.vehiclerental.booking.dto.BookingRequest;
import com.vehiclerental.booking.dto.BookingResponse;
import com.vehiclerental.booking.entity.BookingStatus;
import com.vehiclerental.booking.service.BookingService;
 
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.vehiclerental.booking.client.VehicleClient;

import java.io.ObjectInputFilter.Status;
//import java.lang.classfile.TypeAnnotation.ThrowsTarget;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
 
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
 
@WebMvcTest(BookingController.class)
@AutoConfigureMockMvc(addFilters = false)
class BookingControllerTest {
 
    @Autowired
    private MockMvc mockMvc;
 
    @Autowired
    private ObjectMapper objectMapper;
 
    @MockBean
    private BookingService bookingService;

    @MockBean
    private VehicleClient vehicleClient;
 
    private BookingResponse response() {
 
        return BookingResponse.builder()
                .bookingId(1L)
                .userEmail("user@gmail.com")
                .vehicleId(101L)
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(3))
                .totalAmount(new BigDecimal("2000"))
                .status(BookingStatus.PENDING)
                .build();
    }
 
    private BookingRequest request() {
 
        BookingRequest request = new BookingRequest();
 
        request.setVehicleId(101L);
        request.setStartDate(LocalDate.now().plusDays(1));
        request.setEndDate(LocalDate.now().plusDays(3));
 
        return request;
    }
 
    // CREATE BOOKING
 
    @Test
    void testCreateBooking() throws Exception {
 
        when(bookingService.createBooking(
                any(BookingRequest.class),
                eq("user@gmail.com"),
                eq(new BigDecimal("1000"))))
                .thenReturn(response()); 
 
        mockMvc.perform(post("/api/bookings")
                .header("X-User-Email", "user@gmail.com")
                .param("pricePerDay", "1000")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bookingId").value(1));
 
        verify(bookingService).createBooking(
                any(BookingRequest.class),
                eq("user@gmail.com"),
                eq(new BigDecimal("1000"))); 
    }

    @Test
    void testCreateBooking_WithoutPriceParam_FetchesFromVehicleClient() throws Exception {
        when(vehicleClient.getPricePerDay(101L)).thenReturn(1000.0);
        when(bookingService.createBooking(
                any(BookingRequest.class),
                eq("user@gmail.com"),
                eq(BigDecimal.valueOf(1000.0))))
                .thenReturn(response());

        mockMvc.perform(post("/api/bookings")
                .header("X-User-Email", "user@gmail.com")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bookingId").value(1));

        verify(vehicleClient).getPricePerDay(101L);
    }
 
    // GET MY BOOKINGS
 
    @Test
    void testGetMyBookings() throws Exception {
 
        when(bookingService.getMyBookings("user@gmail.com"))
                .thenReturn(List.of(response()));
 
        mockMvc.perform(get("/api/bookings/my")
                .header("X-User-Email", "user@gmail.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].bookingId").value(1));
    }
 
    @Test
    void testGetMyBookingsEmpty() throws Exception {
 
        when(bookingService.getMyBookings("user@gmail.com"))
                .thenReturn(List.of());
 
        mockMvc.perform(get("/api/bookings/my")
                .header("X-User-Email", "user@gmail.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
 
    // GET ALL BOOKINGS
 
    @Test
    void testGetAllBookings() throws Exception {
 
        when(bookingService.getAllBookings())
                .thenReturn(List.of(response()));
 
        mockMvc.perform(get("/api/bookings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].bookingId").value(1));
    }
 
    @Test
    void testGetAllBookingsEmpty() throws Exception {
 
        when(bookingService.getAllBookings())
                .thenReturn(List.of());
 
        mockMvc.perform(get("/api/bookings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
 
    // GET BOOKING BY ID
 
    @Test
    void testGetBooking() throws Exception {
 
        when(bookingService.getBooking(1L))
                .thenReturn(response());
 
        mockMvc.perform(get("/api/bookings/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookingId").value(1));
    }
 
    // CANCEL BOOKING
 
    @Test
    void testCancelBooking() throws Exception {
 
        BookingResponse cancelled = response();
        cancelled.setStatus(BookingStatus.CANCELLED);
 
        when(bookingService.cancelBooking(1L, "user@gmail.com"))
                .thenReturn(cancelled);
 
        mockMvc.perform(put("/api/bookings/1/cancel")
                .header("X-User-Email", "user@gmail.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }
 
    // CONFIRM BOOKING
 
    @Test
    void testConfirmBooking() throws Exception {
 
        BookingResponse confirmed = response();
        confirmed.setStatus(BookingStatus.CONFIRMED);
 
        when(bookingService.confirmBooking(1L))
                .thenReturn(confirmed);
 
        mockMvc.perform(put("/api/bookings/1/confirm"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }
 
    // START RENTAL
 
    @Test
    void testStartRental() throws Exception {
 
        BookingResponse ongoing = response();
        ongoing.setStatus(BookingStatus.ONGOING);
 
        when(bookingService.startRental(1L))
                .thenReturn(ongoing);
 
        mockMvc.perform(put("/api/bookings/1/start"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ONGOING"));
    }
 
    // COMPLETE RENTAL
 
    @Test
    void testCompleteRental() throws Exception {
 
        BookingResponse completed = response();
        completed.setStatus(BookingStatus.COMPLETED);
 
        when(bookingService.completeRental(1L))
                .thenReturn(completed);
 
        mockMvc.perform(put("/api/bookings/1/complete"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }
  	
    	
    }



 
