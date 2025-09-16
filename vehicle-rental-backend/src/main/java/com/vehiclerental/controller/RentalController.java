package com.vehiclerental.controller;

import com.vehiclerental.dto.ErrorResponseDTO;
import com.vehiclerental.dto.RentalRequestDTO;
import com.vehiclerental.model.Rental;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.service.RentalService;
import com.vehiclerental.service.VehicleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/rentals")
@CrossOrigin(origins = "http://localhost:3000")
public class RentalController {
    
    private final RentalService rentalService;
    private final VehicleService vehicleService;
    
    @Autowired
    public RentalController(RentalService rentalService, VehicleService vehicleService) {
        this.rentalService = rentalService;
        this.vehicleService = vehicleService;
    }
    
    // BASIC CRUD ENDPOINTS
    @GetMapping
    public ResponseEntity<List<Rental>> getAllRentals() {
        try {
            List<Rental> rentals = rentalService.getAllRentals();
            return ResponseEntity.ok(rentals);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Rental> getRentalById(@PathVariable Long id) {
        try {
            Optional<Rental> rental = rentalService.getRentalById(id);
            return rental.map(ResponseEntity::ok)
                       .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Rental>> getCustomerRentals(@PathVariable Long customerId) {
        try {
            List<Rental> rentals = rentalService.getCustomerRentals(customerId);
            return ResponseEntity.ok(rentals);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/vehicle/{vehicleId}")
    public ResponseEntity<List<Rental>> getVehicleRentals(@PathVariable Long vehicleId) {
        try {
            List<Rental> rentals = rentalService.getVehicleRentals(vehicleId);
            return ResponseEntity.ok(rentals);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // CORE RENTAL BUSINESS LOGIC ENDPOINTS
    @PostMapping("/create")
    public ResponseEntity<?> createRentalRequest(@RequestBody RentalRequestDTO request) {
        try {
            System.out.println("Received rental request:");
            System.out.println("Customer ID: " + request.getCustomerId());
            System.out.println("Vehicle ID: " + request.getVehicleId());
            System.out.println("Start Date: " + request.getStartDate());
            System.out.println("End Date: " + request.getEndDate());
            
            Rental rental = rentalService.createRentalRequest(
                request.getCustomerId(),
                request.getVehicleId(),
                request.getStartDate(),
                request.getEndDate(),
                request.getPickupLocation(),
                request.getReturnLocation(),
                request.getSpecialRequests()
            );
            
            return ResponseEntity.status(HttpStatus.CREATED).body(rental);
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO("Invalid date format. Please use YYYY-MM-DD format."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponseDTO("Failed to create rental request: " + e.getMessage()));
        }
    }
    
    @PutMapping("/{id}/confirm")
    public ResponseEntity<?> confirmRental(@PathVariable Long id) {
        try {
            Rental rental = rentalService.confirmRental(id);
            return ResponseEntity.ok(rental);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponseDTO("Failed to confirm rental"));
        }
    }
    
    @PutMapping("/{id}/start")
    public ResponseEntity<?> startRental(@PathVariable Long id) {
        try {
            Rental rental = rentalService.startRental(id);
            return ResponseEntity.ok(rental);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponseDTO("Failed to start rental"));
        }
    }
    
    @PutMapping("/{id}/complete")
    public ResponseEntity<?> completeRental(@PathVariable Long id) {
        try {
            Rental rental = rentalService.completeRental(id);
            return ResponseEntity.ok(rental);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponseDTO("Failed to complete rental"));
        }
    }
    
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelRental(@PathVariable Long id, @RequestBody CancelRequest request) {
        try {
            Rental rental = rentalService.cancelRental(id, request.getReason());
            return ResponseEntity.ok(rental);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponseDTO("Failed to cancel rental"));
        }
    }
    
    // AVAILABILITY AND PRICING ENDPOINTS
    
    @GetMapping("/available-vehicles")
    public ResponseEntity<?> getAvailableVehicles(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        try {
            List<Vehicle> vehicles = rentalService.getAvailableVehiclesForDateRange(startDate, endDate);
            return ResponseEntity.ok(vehicles);
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO("Invalid date format. Use YYYY-MM-DD"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponseDTO("Failed to get available vehicles"));
        }
    }
    
    @GetMapping("/calculate-price")
    public ResponseEntity<?> calculateRentalPrice(
            @RequestParam Long customerId,
            @RequestParam Long vehicleId,
            @RequestParam int days) {
        try {
            if (days <= 0) {
                return ResponseEntity.badRequest().body(new ErrorResponseDTO("Days must be greater than 0"));
            }
            
            BigDecimal price = vehicleService.calculateRentalPrice(vehicleId, days);
            PriceResponse response = new PriceResponse(price, days, customerId, vehicleId);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponseDTO("Failed to calculate price"));
        }
    }
    
    // ANALYTICS AND REPORTING ENDPOINTS
    
    @GetMapping("/stats")
    public ResponseEntity<?> getRentalStatistics() {
        try {
            RentalService.RentalStats stats = rentalService.getRentalStatistics();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponseDTO("Failed to get statistics"));
        }
    }
    
    @GetMapping("/revenue")
    public ResponseEntity<?> calculateRevenue(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        try {
            BigDecimal revenue = rentalService.calculateRevenue(startDate, endDate);
            RevenueResponse response = new RevenueResponse(revenue, startDate, endDate);
            return ResponseEntity.ok(response);
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().body(new ErrorResponseDTO("Invalid date format. Use YYYY-MM-DD"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponseDTO("Failed to calculate revenue"));
        }
    }
    
    @GetMapping("/overdue")
    public ResponseEntity<List<Rental>> getOverdueRentals() {
        try {
            List<Rental> rentals = rentalService.getOverdueRentals();
            return ResponseEntity.ok(rentals);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/ending-today")
    public ResponseEntity<List<Rental>> getRentalsEndingToday() {
        try {
            List<Rental> rentals = rentalService.getRentalsEndingToday();
            return ResponseEntity.ok(rentals);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/upcoming-returns")
    public ResponseEntity<List<Rental>> getUpcomingReturnRentals(@RequestParam(defaultValue = "3") int days) {
        try {
            List<Rental> rentals = rentalService.getUpcomingReturnRentals(days);
            return ResponseEntity.ok(rentals);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // REQUEST/RESPONSE CLASSES
    
    public static class CancelRequest {
        private String reason;
        
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }
    
    public static class PriceResponse {
        private BigDecimal totalPrice;
        private int days;
        private BigDecimal pricePerDay;
        private Long customerId;
        private Long vehicleId;
        
        public PriceResponse(BigDecimal totalPrice, int days, Long customerId, Long vehicleId) {
            this.totalPrice = totalPrice;
            this.days = days;
            this.pricePerDay = totalPrice.divide(BigDecimal.valueOf(days), 2, RoundingMode.HALF_UP);
            this.customerId = customerId;
            this.vehicleId = vehicleId;
        }
        
        public BigDecimal getTotalPrice() { return totalPrice; }
        public int getDays() { return days; }
        public BigDecimal getPricePerDay() { return pricePerDay; }
        public Long getCustomerId() { return customerId; }
        public Long getVehicleId() { return vehicleId; }
    }
    
    public static class RevenueResponse {
        private BigDecimal revenue;
        private String startDate;
        private String endDate;
        
        public RevenueResponse(BigDecimal revenue, String startDate, String endDate) {
            this.revenue = revenue;
            this.startDate = startDate;
            this.endDate = endDate;
        }
        
        public BigDecimal getRevenue() { return revenue; }
        public String getStartDate() { return startDate; }
        public String getEndDate() { return endDate; }
    }
}