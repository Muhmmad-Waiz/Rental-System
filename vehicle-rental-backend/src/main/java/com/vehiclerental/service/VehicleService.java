package com.vehiclerental.service;

import com.vehiclerental.model.Vehicle;
import com.vehiclerental.model.VehicleStatus;
import com.vehiclerental.model.Car;
import com.vehiclerental.model.Bike;
import com.vehiclerental.model.Truck;
import com.vehiclerental.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class VehicleService {
    
    private final VehicleRepository vehicleRepository;
    
    @Autowired
    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }
    
    // BASIC CRUD OPERATIONS
    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }
    
    public Optional<Vehicle> getVehicleById(Long id) {
        return vehicleRepository.findById(id);
    }
    
    public Vehicle saveVehicle(Vehicle vehicle) {
        validateVehicle(vehicle);
        
        if (vehicle.getId() == null && vehicleRepository.existsByLicensePlate(vehicle.getLicensePlate())) {
            throw new IllegalArgumentException("Vehicle with license plate " + vehicle.getLicensePlate() + " already exists");
        }
        
        return vehicleRepository.save(vehicle);
    }
    
    public void deleteVehicle(Long id) {
        Optional<Vehicle> vehicle = vehicleRepository.findById(id);
        if (vehicle.isPresent()) {
            if (vehicle.get().getStatus() == VehicleStatus.RENTED) {
                throw new IllegalStateException("Cannot delete vehicle that is currently rented");
            }
            vehicleRepository.deleteById(id);
        } else {
            throw new IllegalArgumentException("Vehicle with ID " + id + " not found");
        }
    }
    
    // BUSINESS LOGIC METHODS
    public List<Vehicle> getAvailableVehicles() {
        return vehicleRepository.findAvailableVehicles();
    }
    
    public List<Vehicle> getVehiclesByType(String vehicleType) {
        List<Vehicle> allVehicles = vehicleRepository.findAvailableVehicles();
        
        return allVehicles.stream()
            .filter(vehicle -> {
                switch (vehicleType.toLowerCase()) {
                    case "car":
                        return vehicle instanceof Car;
                    case "bike":
                        return vehicle instanceof Bike;
                    case "truck":
                        return vehicle instanceof Truck;
                    default:
                        return false;
                }
            })
            .collect(Collectors.toList());
    }
    
    public List<Vehicle> searchVehicles(String brand, String model, BigDecimal maxPrice, Integer minYear) {
        List<Vehicle> results = vehicleRepository.findAvailableVehicles();
        
        if (brand != null && !brand.trim().isEmpty()) {
            results = results.stream()
                .filter(v -> v.getBrand().toLowerCase().contains(brand.toLowerCase()))
                .collect(Collectors.toList());
        }
        
        if (model != null && !model.trim().isEmpty()) {
            results = results.stream()
                .filter(v -> v.getModel().toLowerCase().contains(model.toLowerCase()))
                .collect(Collectors.toList());
        }
        
        if (maxPrice != null) {
            results = results.stream()
                .filter(v -> v.getBasePricePerDay().compareTo(maxPrice) <= 0)
                .collect(Collectors.toList());
        }
        
        if (minYear != null) {
            results = results.stream()
                .filter(v -> v.getYear() >= minYear)
                .collect(Collectors.toList());
        }
        
        return results;
    }
    
    public List<Vehicle> getVehiclesByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return vehicleRepository.findByBasePricePerDayBetween(minPrice, maxPrice);
    }
    
    public List<Vehicle> getNewestVehicles(int limit) {
        return vehicleRepository.findNewestAvailableVehicles()
            .stream()
            .limit(limit)
            .collect(Collectors.toList());
    }
    
    public List<Vehicle> getCheapestVehicles(int limit) {
        return vehicleRepository.findCheapestAvailableVehicles()
            .stream()
            .limit(limit)
            .collect(Collectors.toList());
    }
    
    public BigDecimal calculateRentalPrice(Long vehicleId, int days) {
        Optional<Vehicle> vehicle = vehicleRepository.findById(vehicleId);
        if (vehicle.isPresent()) {
            return vehicle.get().calculateRentalPrice(days);
        }
        throw new IllegalArgumentException("Vehicle not found");
    }
    
    public void markVehicleAsRented(Long vehicleId) {
        Optional<Vehicle> vehicle = vehicleRepository.findById(vehicleId);
        if (vehicle.isPresent()) {
            if (vehicle.get().isAvailable()) {
                vehicle.get().rentOut();
                vehicleRepository.save(vehicle.get());
            } else {
                throw new IllegalStateException("Vehicle is not available for rental");
            }
        } else {
            throw new IllegalArgumentException("Vehicle not found");
        }
    }
    
    public void markVehicleAsReturned(Long vehicleId) {
        Optional<Vehicle> vehicle = vehicleRepository.findById(vehicleId);
        if (vehicle.isPresent()) {
            if (vehicle.get().getStatus() == VehicleStatus.RENTED) {
                vehicle.get().returnVehicle();
                vehicleRepository.save(vehicle.get());
            } else {
                throw new IllegalStateException("Vehicle is not currently rented");
            }
        } else {
            throw new IllegalArgumentException("Vehicle not found");
        }
    }
    
    public void markVehicleForMaintenance(Long vehicleId, String reason) {
        Optional<Vehicle> vehicle = vehicleRepository.findById(vehicleId);
        if (vehicle.isPresent()) {
            if (vehicle.get().getStatus() == VehicleStatus.RENTED) {
                throw new IllegalStateException("Cannot put rented vehicle in maintenance");
            }
            vehicle.get().setStatus(VehicleStatus.MAINTENANCE);
            vehicleRepository.save(vehicle.get());
        } else {
            throw new IllegalArgumentException("Vehicle not found");
        }
    }
    
    public void completeVehicleMaintenance(Long vehicleId) {
        Optional<Vehicle> vehicle = vehicleRepository.findById(vehicleId);
        if (vehicle.isPresent()) {
            if (vehicle.get().getStatus() == VehicleStatus.MAINTENANCE) {
                vehicle.get().setStatus(VehicleStatus.AVAILABLE);
                vehicleRepository.save(vehicle.get());
            } else {
                throw new IllegalStateException("Vehicle is not in maintenance");
            }
        } else {
            throw new IllegalArgumentException("Vehicle not found");
        }
    }
    
    public VehicleStats getVehicleStatistics() {
        List<Object[]> stats = vehicleRepository.getVehicleStatsByStatus();
        
        VehicleStats vehicleStats = new VehicleStats();
        for (Object[] stat : stats) {
            VehicleStatus status = (VehicleStatus) stat[0];
            Long count = (Long) stat[1];
            
            switch (status) {
                case AVAILABLE:
                    vehicleStats.setAvailableCount(count.intValue());
                    break;
                case RENTED:
                    vehicleStats.setRentedCount(count.intValue());
                    break;
                case MAINTENANCE:
                    vehicleStats.setMaintenanceCount(count.intValue());
                    break;
                case OUT_OF_SERVICE:
                    vehicleStats.setOutOfServiceCount(count.intValue());
                    break;
            }
        }
        
        return vehicleStats;
    }
    
    // VALIDATION METHODS
    private void validateVehicle(Vehicle vehicle) {
        if (vehicle.getBrand() == null || vehicle.getBrand().trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle brand is required");
        }
        
        if (vehicle.getModel() == null || vehicle.getModel().trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle model is required");
        }
        
        if (vehicle.getLicensePlate() == null || vehicle.getLicensePlate().trim().isEmpty()) {
            throw new IllegalArgumentException("License plate is required");
        }
        
        if (vehicle.getYear() == null || vehicle.getYear() < 1900 || vehicle.getYear() > 2030) {
            throw new IllegalArgumentException("Valid vehicle year is required (1900-2030)");
        }
        
        if (vehicle.getBasePricePerDay() == null || vehicle.getBasePricePerDay().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Base price per day must be greater than 0");
        }
    }
    
    // INNER CLASS for statistics
    public static class VehicleStats {
        private int availableCount;
        private int rentedCount;
        private int maintenanceCount;
        private int outOfServiceCount;
        
        public int getAvailableCount() { return availableCount; }
        public void setAvailableCount(int availableCount) { this.availableCount = availableCount; }
        
        public int getRentedCount() { return rentedCount; }
        public void setRentedCount(int rentedCount) { this.rentedCount = rentedCount; }
        
        public int getMaintenanceCount() { return maintenanceCount; }
        public void setMaintenanceCount(int maintenanceCount) { this.maintenanceCount = maintenanceCount; }
        
        public int getOutOfServiceCount() { return outOfServiceCount; }
        public void setOutOfServiceCount(int outOfServiceCount) { this.outOfServiceCount = outOfServiceCount; }
        
        public int getTotalCount() {
            return availableCount + rentedCount + maintenanceCount + outOfServiceCount;
        }
    }
}