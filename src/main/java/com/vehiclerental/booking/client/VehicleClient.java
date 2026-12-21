package com.vehiclerental.booking.client;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.vehiclerental.booking.dto.VehicleDto;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class VehicleClient {
    /**
     * Logger is used to record application activities 
     * used SLF4J logging to track application activities and errors instead of sopln().
     */
    private static final Logger logger = LoggerFactory.getLogger(VehicleClient.class);
    /**
     * This feign client used to communicate with the Vehicle service 
     */
    private final VehicleFeignClient vehicleFeignClient;

    public double getPricePerDay(Long vehicleId) {
        List<VehicleDto> vehicles;
        try {
            logger.info("Fetching vehicles from vehicle-service via OpenFeign");
            vehicles = vehicleFeignClient.getAllVehicles();
        } catch (Exception e) {
            logger.error("Vehicle service is unavailable via OpenFeign: {}", e.getMessage());
            throw new IllegalStateException("Vehicle Service is not available", e);
        }

        if (vehicles == null || vehicles.isEmpty()) {
            throw new IllegalStateException("Unable to retrieve vehicles");
        }

        for (VehicleDto vehicle : vehicles) {
            if (vehicle.getId() != null && vehicle.getId().equals(vehicleId)) {
                if (!vehicle.isAvailable()) {
                    throw new IllegalArgumentException("Vehicle is not available");
                }
                double price = vehicle.getPricePerDay();
                if (price <= 0) {
                    throw new IllegalArgumentException("Invalid vehicle price");
                }
                return price;
            }
        }

        throw new IllegalArgumentException("Vehicle not found: " + vehicleId);
    }
}
