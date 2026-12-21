package com.vehiclerental.booking.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.vehiclerental.booking.dto.VehicleDto;

@ExtendWith(MockitoExtension.class)
class VehicleClientTest {

    @Mock
    private VehicleFeignClient vehicleFeignClient;

    private VehicleClient vehicleClient;

    @BeforeEach
    void setUp() {
        vehicleClient = new VehicleClient(vehicleFeignClient);
    }

    @Test
    void testGetPricePerDaySuccess() {
        VehicleDto vehicle = new VehicleDto(1L, "Toyota", "Camry", 1500.0, true);
        when(vehicleFeignClient.getAllVehicles()).thenReturn(List.of(vehicle));

        double price = vehicleClient.getPricePerDay(1L);

        assertEquals(1500.0, price);
    }

    @Test
    void testVehicleServiceUnavailable() {
        when(vehicleFeignClient.getAllVehicles()).thenThrow(new RuntimeException("Service Down"));

        assertThrows(
                IllegalStateException.class,
                () -> vehicleClient.getPricePerDay(1L));
    }

    @Test
    void testVehicleNotAvailable() {
        VehicleDto vehicle = new VehicleDto(1L, "Toyota", "Camry", 1500.0, false);
        when(vehicleFeignClient.getAllVehicles()).thenReturn(List.of(vehicle));

        assertThrows(
                IllegalArgumentException.class,
                () -> vehicleClient.getPricePerDay(1L));
    }

    @Test
    void testInvalidVehiclePrice() {
        VehicleDto vehicle = new VehicleDto(1L, "Toyota", "Camry", 0.0, true);
        when(vehicleFeignClient.getAllVehicles()).thenReturn(List.of(vehicle));

        assertThrows(
                IllegalArgumentException.class,
                () -> vehicleClient.getPricePerDay(1L));
    }

    @Test
    void testVehicleNotFound() {
        VehicleDto vehicle = new VehicleDto(2L, "Toyota", "Camry", 1500.0, true);
        when(vehicleFeignClient.getAllVehicles()).thenReturn(List.of(vehicle));

        assertThrows(
                IllegalArgumentException.class,
                () -> vehicleClient.getPricePerDay(1L));
    }

    @Test
    void testInvalidVehicleResponse() {
        when(vehicleFeignClient.getAllVehicles()).thenReturn(List.of());

        assertThrows(
                IllegalStateException.class,
                () -> vehicleClient.getPricePerDay(1L));
    }
}
