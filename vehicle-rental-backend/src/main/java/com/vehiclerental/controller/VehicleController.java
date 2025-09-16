package com.vehiclerental.controller;

import com.vehiclerental.dto.VehicleRequestDTO;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.model.Car;
import com.vehiclerental.model.Bike;
import com.vehiclerental.model.Truck;
import com.vehiclerental.model.VehicleStatus;
import com.vehiclerental.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@CrossOrigin(origins = "http://localhost:3000")
public class VehicleController {
    
    private final VehicleService vehicleService;
    
    @Autowired
    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }
    
    // BASIC CRUD ENDPOINTS
    @GetMapping
    public ResponseEntity<List<Vehicle>> getAllVehicles() {
        try {
            List<Vehicle> vehicles = vehicleService.getAllVehicles();
            return ResponseEntity.ok(vehicles);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Vehicle> getVehicleById(@PathVariable Long id) {
        try {
            java.util.Optional<Vehicle> vehicle = vehicleService.getVehicleById(id);
            return vehicle.map(ResponseEntity::ok)
                       .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // UPDATED: Enhanced vehicle creation with better logging and validation
    @PostMapping
    public ResponseEntity<?> createVehicle(@RequestBody VehicleRequestDTO vehicleDTO) {
        try {
            System.out.println("=== VEHICLE CREATION REQUEST ===");
            System.out.println("Vehicle Type: " + vehicleDTO.getVehicleType());
            System.out.println("Brand: " + vehicleDTO.getBrand());
            System.out.println("Model: " + vehicleDTO.getModel());
            System.out.println("License Plate: " + vehicleDTO.getLicensePlate());
            System.out.println("Year: " + vehicleDTO.getYear());
            System.out.println("Price: " + vehicleDTO.getBasePricePerDay());
            System.out.println("Color: " + vehicleDTO.getColor());
            System.out.println("Status: " + vehicleDTO.getStatus());
            
            Vehicle vehicle;
            
            // Validate required fields with better error messages
            if (vehicleDTO.getBrand() == null || vehicleDTO.getBrand().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Brand is required");
            }
            if (vehicleDTO.getModel() == null || vehicleDTO.getModel().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Model is required");
            }
            if (vehicleDTO.getLicensePlate() == null || vehicleDTO.getLicensePlate().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("License plate is required");
            }
            if (vehicleDTO.getVehicleType() == null) {
                return ResponseEntity.badRequest().body("Vehicle type is required (CAR, BIKE, or TRUCK)");
            }
            
            // Create the appropriate vehicle type based on DTO
            String vehicleType = vehicleDTO.getVehicleType().toUpperCase();
            switch (vehicleType) {
                case "CAR":
                    vehicle = createCarFromDTO(vehicleDTO);
                    System.out.println("Creating CAR vehicle");
                    break;
                    
                case "BIKE":
                    vehicle = createBikeFromDTO(vehicleDTO);
                    System.out.println("Creating BIKE vehicle");
                    break;
                    
                case "TRUCK":
                    vehicle = createTruckFromDTO(vehicleDTO);
                    System.out.println("Creating TRUCK vehicle");
                    break;
                    
                default:
                    System.out.println("Invalid vehicle type: " + vehicleType);
                    return ResponseEntity.badRequest().body("Invalid vehicle type: " + vehicleType + ". Must be CAR, BIKE, or TRUCK");
            }
            
            // Set status if provided, default to AVAILABLE
            if (vehicleDTO.getStatus() != null) {
                try {
                    vehicle.setStatus(VehicleStatus.valueOf(vehicleDTO.getStatus().toUpperCase()));
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid status: " + vehicleDTO.getStatus() + ", defaulting to AVAILABLE");
                    vehicle.setStatus(VehicleStatus.AVAILABLE);
                }
            } else {
                vehicle.setStatus(VehicleStatus.AVAILABLE);
            }
            
            Vehicle savedVehicle = vehicleService.saveVehicle(vehicle);
            System.out.println("✅ Vehicle created successfully with ID: " + savedVehicle.getId());
            System.out.println("==========================================");
            
            return ResponseEntity.status(HttpStatus.CREATED).body(savedVehicle);
            
        } catch (IllegalArgumentException e) {
            System.out.println("❌ Validation error: " + e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            System.out.println("❌ Unexpected error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to create vehicle: " + e.getMessage());
        }
    }
    
    private Car createCarFromDTO(VehicleRequestDTO dto) {
        Car car = new Car(
            dto.getBrand(),
            dto.getModel(),
            dto.getLicensePlate(),
            dto.getYear() != null ? dto.getYear() : 2023,
            dto.getBasePricePerDay() != null ? dto.getBasePricePerDay() : new java.math.BigDecimal("50.00"),
            dto.getColor() != null ? dto.getColor() : "Black",
            dto.getNumberOfDoors() != null ? dto.getNumberOfDoors() : 4,
            dto.getFuelType() != null ? dto.getFuelType() : "PETROL",
            dto.getHasAirConditioning() != null ? dto.getHasAirConditioning() : true,
            dto.getHasGPS() != null ? dto.getHasGPS() : true,
            dto.getTransmissionType() != null ? dto.getTransmissionType() : "AUTOMATIC",
            dto.getSeatingCapacity() != null ? dto.getSeatingCapacity() : 5
        );
        return car;
    }
    
    private Bike createBikeFromDTO(VehicleRequestDTO dto) {
        Bike bike = new Bike(
            dto.getBrand(),
            dto.getModel(),
            dto.getLicensePlate(),
            dto.getYear() != null ? dto.getYear() : 2023,
            dto.getBasePricePerDay() != null ? dto.getBasePricePerDay() : new java.math.BigDecimal("25.00"),
            dto.getColor() != null ? dto.getColor() : "Black",
            dto.getEngineCapacity() != null ? dto.getEngineCapacity() : 150,
            dto.getBikeType() != null ? dto.getBikeType() : "STANDARD",
            dto.getHasHelmet() != null ? dto.getHasHelmet() : true,
            dto.getHasStorageBox() != null ? dto.getHasStorageBox() : false,
            dto.getBikeFuelType() != null ? dto.getBikeFuelType() : "PETROL",
            dto.getIsGearBike() != null ? dto.getIsGearBike() : true
        );
        return bike;
    }
    
    private Truck createTruckFromDTO(VehicleRequestDTO dto) {
        Truck truck = new Truck(
            dto.getBrand(),
            dto.getModel(),
            dto.getLicensePlate(),
            dto.getYear() != null ? dto.getYear() : 2023,
            dto.getBasePricePerDay() != null ? dto.getBasePricePerDay() : new java.math.BigDecimal("80.00"),
            dto.getColor() != null ? dto.getColor() : "Black",
            dto.getLoadCapacity() != null ? dto.getLoadCapacity() : 2.5,
            dto.getTruckType() != null ? dto.getTruckType() : "PICKUP",
            dto.getHasLiftGate() != null ? dto.getHasLiftGate() : false,
            dto.getTruckHasGPS() != null ? dto.getTruckHasGPS() : true,
            dto.getTruckFuelType() != null ? dto.getTruckFuelType() : "DIESEL",
            dto.getNumberOfAxles() != null ? dto.getNumberOfAxles() : 2,
            dto.getRequiresCommercialLicense() != null ? dto.getRequiresCommercialLicense() : true,
            dto.getTruckLength() != null ? dto.getTruckLength() : 5.0
        );
        return truck;
    }
    
    // KEEP ALL OTHER METHODS THE SAME (they should work fine)
    @PutMapping("/{id}")
    public ResponseEntity<?> updateVehicle(@PathVariable Long id, @RequestBody Vehicle vehicle) {
        try {
            vehicle.setId(id);
            Vehicle updatedVehicle = vehicleService.saveVehicle(vehicle);
            return ResponseEntity.ok(updatedVehicle);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to update vehicle");
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteVehicle(@PathVariable Long id) {
        try {
            vehicleService.deleteVehicle(id);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to delete vehicle");
        }
    }
    
    // BUSINESS LOGIC ENDPOINTS
    @GetMapping("/available")
    public ResponseEntity<List<Vehicle>> getAvailableVehicles() {
        try {
            List<Vehicle> vehicles = vehicleService.getAvailableVehicles();
            return ResponseEntity.ok(vehicles);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/type/{vehicleType}")
    public ResponseEntity<List<Vehicle>> getVehiclesByType(@PathVariable String vehicleType) {
        try {
            List<Vehicle> vehicles = vehicleService.getVehiclesByType(vehicleType);
            return ResponseEntity.ok(vehicles);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<Vehicle>> searchVehicles(
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String model,
            @RequestParam(required = false) java.math.BigDecimal maxPrice,
            @RequestParam(required = false) Integer minYear) {
        try {
            List<Vehicle> vehicles = vehicleService.searchVehicles(brand, model, maxPrice, minYear);
            return ResponseEntity.ok(vehicles);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/price-range")
    public ResponseEntity<List<Vehicle>> getVehiclesByPriceRange(
            @RequestParam java.math.BigDecimal minPrice,
            @RequestParam java.math.BigDecimal maxPrice) {
        try {
            List<Vehicle> vehicles = vehicleService.getVehiclesByPriceRange(minPrice, maxPrice);
            return ResponseEntity.ok(vehicles);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/newest")
    public ResponseEntity<List<Vehicle>> getNewestVehicles(@RequestParam(defaultValue = "10") int limit) {
        try {
            List<Vehicle> vehicles = vehicleService.getNewestVehicles(limit);
            return ResponseEntity.ok(vehicles);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/cheapest")
    public ResponseEntity<List<Vehicle>> getCheapestVehicles(@RequestParam(defaultValue = "10") int limit) {
        try {
            List<Vehicle> vehicles = vehicleService.getCheapestVehicles(limit);
            return ResponseEntity.ok(vehicles);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/{id}/price")
    public ResponseEntity<?> calculateRentalPrice(@PathVariable Long id, @RequestParam int days) {
        try {
            if (days <= 0) {
                return ResponseEntity.badRequest().body("Days must be greater than 0");
            }
            
            java.math.BigDecimal price = vehicleService.calculateRentalPrice(id, days);
            PriceResponse response = new PriceResponse(price, days);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to calculate price");
        }
    }
    
    @GetMapping("/stats")
    public ResponseEntity<?> getVehicleStatistics() {
        try {
            VehicleService.VehicleStats stats = vehicleService.getVehicleStatistics();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to get statistics");
        }
    }
    
    // RESPONSE CLASSES
    public static class PriceResponse {
        private java.math.BigDecimal price;
        private int days;
        private java.math.BigDecimal pricePerDay;
        
        public PriceResponse(java.math.BigDecimal totalPrice, int days) {
            this.price = totalPrice;
            this.days = days;
            this.pricePerDay = totalPrice.divide(java.math.BigDecimal.valueOf(days), 2, java.math.RoundingMode.HALF_UP);
        }
        
        public java.math.BigDecimal getPrice() { return price; }
        public int getDays() { return days; }
        public java.math.BigDecimal getPricePerDay() { return pricePerDay; }
    }
}