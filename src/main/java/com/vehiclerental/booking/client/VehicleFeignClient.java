package com.vehiclerental.booking.client;

import java.util.List;



import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;

import com.vehiclerental.booking.dto.VehicleDto;

@FeignClient(name = "vehicle-service") 
public interface VehicleFeignClient { 

    @GetMapping("/api/vehicles")
    List<VehicleDto> getAllVehicles();

    @GetMapping("/api/vehicles/{id}")
    VehicleDto getVehicleById(@PathVariable("id") Long id);
    
    
    
}


