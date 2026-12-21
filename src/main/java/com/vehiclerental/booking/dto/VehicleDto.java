package com.vehiclerental.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleDto {

    private Long id;
    private String brand;
    private String model;
    private double pricePerDay;
    private boolean available;
}
