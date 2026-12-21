package com.vehiclerental.booking.dto;
 
import java.time.LocalDate;
 
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
 
public class BookingRequest {
 
    @NotNull(message = "Vehicle ID is required")
    @Positive(message = "Vehicle ID must be positive")
    private Long vehicleId;
 
    @NotNull(message = "Start date is required")
    private LocalDate startDate;
 
    @NotNull(message = "End date is required")
    private LocalDate endDate;
 
    public Long getVehicleId() { return vehicleId; }
    public void setVehicleId(Long id) { this.vehicleId = id; }
 
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate date) {
        this.startDate = date;
    }
 
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate date) {
        this.endDate = date;
    }
}
 