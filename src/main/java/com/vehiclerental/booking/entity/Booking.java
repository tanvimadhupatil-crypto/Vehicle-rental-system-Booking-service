package com.vehiclerental.booking.entity;
 
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
 
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
 
import lombok.Getter;
import lombok.Setter;
 
@Entity
@Table(name = "bookings")
@Getter
@Setter
public class Booking {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bookingId;
 
    @Column(nullable = false)
    private String userEmail;
 
    @Column(nullable = false)
    private Long vehicleId;
 
    @Column(nullable = false)
    private LocalDate startDate;
 
    @Column(nullable = false)
    private LocalDate endDate;
 
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;
 
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status;
 
    private LocalDateTime createdAt;
 
    @PrePersist
    public void onCreate() {
 
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
 
        if (status == null) {
            status = BookingStatus.PENDING;
        }
    }
}