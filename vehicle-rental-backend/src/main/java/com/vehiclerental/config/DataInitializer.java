package com.vehiclerental.config;

import com.vehiclerental.model.*;
import com.vehiclerental.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private VehicleRepository vehicleRepository;

    @Override
    public void run(String... args) throws Exception {
        // Add sample vehicles if database is empty
        if (vehicleRepository.count() == 0) {
            // Sample Cars
            Vehicle car1 = new Car("Toyota", "Camry", "ABC123", 2022, 
                new BigDecimal("45.00"), "Black", 4, "PETROL", true, true, "AUTOMATIC", 5);
            car1.setStatus(VehicleStatus.AVAILABLE);
            
            Vehicle car2 = new Car("Honda", "Civic", "XYZ789", 2023, 
                new BigDecimal("40.00"), "White", 4, "PETROL", true, false, "MANUAL", 5);
            car2.setStatus(VehicleStatus.AVAILABLE);
            
            // Sample Bike
            Vehicle bike = new Bike("Yamaha", "MT-15", "BIKE001", 2023, 
                new BigDecimal("25.00"), "Blue", 155, "SPORT", true, false, "PETROL", true);
            bike.setStatus(VehicleStatus.AVAILABLE);
            
            // Sample Truck
            Vehicle truck = new Truck("Ford", "F-150", "TRUCK01", 2022, 
                new BigDecimal("80.00"), "Red", 2.5, "PICKUP", false, true, "DIESEL", 2, false, 5.5);
            truck.setStatus(VehicleStatus.AVAILABLE);
            
            vehicleRepository.save(car1);
            vehicleRepository.save(car2);
            vehicleRepository.save(bike);
            vehicleRepository.save(truck);
            
            System.out.println("Sample data initialized successfully!");
        }
    }
}