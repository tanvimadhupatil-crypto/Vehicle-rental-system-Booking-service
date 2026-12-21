 
package com.vehiclerental.booking.dto;
 
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
 
import com.vehiclerental.booking.entity.BookingStatus;
 
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
 
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponse {
 
    private Long bookingId;
 
    private String userEmail;
 
    private Long vehicleId;
 
    private LocalDate startDate;
 
    private LocalDate endDate;
 
    private BigDecimal totalAmount;
 
    private BookingStatus status;
 
    private LocalDateTime createdAt;
}
 