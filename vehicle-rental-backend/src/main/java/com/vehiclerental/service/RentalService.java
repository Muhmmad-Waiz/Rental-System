package com.vehiclerental.service;

import com.vehiclerental.model.*;
import com.vehiclerental.repository.RentalRepository;
import com.vehiclerental.repository.CustomerRepository;
import com.vehiclerental.repository.VehicleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class RentalService {
    
    private final RentalRepository rentalRepository;
    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;
    private final CustomerService customerService;
    private final VehicleService vehicleService;
    
    // DateTime formatter for parsing
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    
    @Autowired
    public RentalService(RentalRepository rentalRepository, 
                        CustomerRepository customerRepository,
                        VehicleRepository vehicleRepository,
                        CustomerService customerService,
                        VehicleService vehicleService) {
        this.rentalRepository = rentalRepository;
        this.customerRepository = customerRepository;
        this.vehicleRepository = vehicleRepository;
        this.customerService = customerService;
        this.vehicleService = vehicleService;
    }
    
    // BASIC CRUD OPERATIONS
    public List<Rental> getAllRentals() {
        return rentalRepository.findAll();
    }
    
    public Optional<Rental> getRentalById(Long id) {
        return rentalRepository.findById(id);
    }
    
    public List<Rental> getCustomerRentals(Long customerId) {
        return rentalRepository.findByCustomerId(customerId);
    }
    
    public List<Rental> getVehicleRentals(Long vehicleId) {
        return rentalRepository.findByVehicleId(vehicleId);
    }
    
    // CORE RENTAL BUSINESS LOGIC - UPDATED for date handling
    @Transactional
    public Rental createRentalRequest(Long customerId, Long vehicleId, 
                                     Object startDate, Object endDate, // Accept both String and LocalDateTime
                                     String pickupLocation, String returnLocation,
                                     String specialRequests) {
        
        // Convert input dates to LocalDateTime
        LocalDateTime startDateTime = convertToLocalDateTime(startDate);
        LocalDateTime endDateTime = convertToLocalDateTime(endDate);
        
        validateRentalRequest(customerId, vehicleId, startDateTime, endDateTime);
        
        Customer customer = customerRepository.findById(customerId)
            .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
            .orElseThrow(() -> new IllegalArgumentException("Vehicle not found"));
        
        validateCustomerEligibility(customer, vehicle);
        validateVehicleAvailability(vehicle, startDateTime, endDateTime);
        
        Rental rental = new Rental(customer, vehicle, startDateTime, endDateTime, pickupLocation, returnLocation);
        rental.setSpecialRequests(specialRequests);
        
        applyDiscounts(rental);
        
        return rentalRepository.save(rental);
    }
    
    // Helper method to convert various date formats to LocalDateTime
    private LocalDateTime convertToLocalDateTime(Object dateObj) {
        if (dateObj == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }
        
        if (dateObj instanceof LocalDateTime) {
            return (LocalDateTime) dateObj;
        }
        
        if (dateObj instanceof String) {
            String dateStr = (String) dateObj;
            try {
                // Try parsing as ISO date time first
                return LocalDateTime.parse(dateStr, DATE_TIME_FORMATTER);
            } catch (Exception e1) {
                try {
                    // Try parsing as ISO date (add default time)
                    LocalDate localDate = LocalDate.parse(dateStr, DATE_FORMATTER);
                    return localDate.atTime(10, 0); // Default to 10:00 AM
                } catch (Exception e2) {
                    throw new IllegalArgumentException("Invalid date format: " + dateStr + ". Use YYYY-MM-DD or YYYY-MM-DDTHH:MM:SS");
                }
            }
        }
        
        throw new IllegalArgumentException("Unsupported date type: " + dateObj.getClass().getName());
    }
    
    @Transactional
    public Rental confirmRental(Long rentalId) {
        Rental rental = rentalRepository.findById(rentalId)
            .orElseThrow(() -> new IllegalArgumentException("Rental not found"));
        
        if (rental.getStatus() != RentalStatus.PENDING) {
            throw new IllegalStateException("Only pending rentals can be confirmed");
        }
        
        if (!isVehicleAvailable(rental.getVehicle(), rental.getRentalStartDate(), rental.getRentalEndDate())) {
            throw new IllegalStateException("Vehicle is no longer available for the selected dates");
        }
        
        rental.confirmRental();
        return rentalRepository.save(rental);
    }
    
    @Transactional
    public Rental startRental(Long rentalId) {
        Rental rental = rentalRepository.findById(rentalId)
            .orElseThrow(() -> new IllegalArgumentException("Rental not found"));
        
        if (rental.getStatus() != RentalStatus.CONFIRMED) {
            throw new IllegalStateException("Only confirmed rentals can be started");
        }
        
        rental.startRental();
        return rentalRepository.save(rental);
    }
    
    @Transactional
    public Rental completeRental(Long rentalId) {
        Rental rental = rentalRepository.findById(rentalId)
            .orElseThrow(() -> new IllegalArgumentException("Rental not found"));
        
        if (rental.getStatus() != RentalStatus.ACTIVE) {
            throw new IllegalStateException("Only active rentals can be completed");
        }
        
        rental.completeRental();
        return rentalRepository.save(rental);
    }
    
    // NEW: Overloaded method for completion with fees
    @Transactional
    public RentalCompletionResult completeRentalWithFees(Long rentalId, String damageNotes, 
                                                        BigDecimal damageFee, BigDecimal cleaningFee) {
        Rental rental = rentalRepository.findById(rentalId)
            .orElseThrow(() -> new IllegalArgumentException("Rental not found"));
        
        if (rental.getStatus() != RentalStatus.ACTIVE) {
            throw new IllegalStateException("Only active rentals can be completed");
        }
        
        if (damageFee != null && damageFee.compareTo(BigDecimal.ZERO) > 0) {
            rental.addDamageFee(damageFee, damageNotes);
        }
        
        if (cleaningFee != null && cleaningFee.compareTo(BigDecimal.ZERO) > 0) {
            rental.addCleaningFee(cleaningFee);
        }
        
        BigDecimal finalAmount = rental.completeRental();
        Rental rentalSaved = rentalRepository.save(rental);
        
        RentalCompletionResult result = new RentalCompletionResult();
        result.setRental(rentalSaved);
        result.setFinalAmount(finalAmount);
        result.setLoyaltyPointsEarned(rentalSaved.getRentalDays() * 10);
        result.setIsLateReturn(rentalSaved.isLateReturn());
        
        return result;
    }
    
    @Transactional
    public Rental cancelRental(Long rentalId, String reason) {
        Rental rental = rentalRepository.findById(rentalId)
            .orElseThrow(() -> new IllegalArgumentException("Rental not found"));
        
        if (!rental.canBeCancelled()) {
            throw new IllegalStateException("Rental cannot be cancelled in current status: " + rental.getStatus());
        }
        
        rental.cancelRental();
        return rentalRepository.save(rental);
    }
    
    @Transactional
    public Rental rateRental(Long rentalId, int rating, String feedback) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        
        Rental rental = rentalRepository.findById(rentalId)
            .orElseThrow(() -> new IllegalArgumentException("Rental not found"));
        
        if (!rental.isCompleted()) {
            throw new IllegalStateException("Only completed rentals can be rated");
        }
        
        rental.rateRental(rating, feedback);
        return rentalRepository.save(rental);
    }
    
    // AVAILABILITY AND VALIDATION METHODS
    public boolean isVehicleAvailable(Vehicle vehicle, LocalDateTime startDate, LocalDateTime endDate) {
        return rentalRepository.isVehicleAvailable(vehicle, startDate, endDate);
    }
    
    public List<Vehicle> getAvailableVehiclesForDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        List<Vehicle> allAvailableVehicles = vehicleService.getAvailableVehicles();
        
        return allAvailableVehicles.stream()
            .filter(vehicle -> isVehicleAvailable(vehicle, startDate, endDate))
            .collect(java.util.stream.Collectors.toList());
    }
    
    // NEW: Overloaded method for String dates (for controller)
    public List<Vehicle> getAvailableVehiclesForDateRange(String startDateStr, String endDateStr) {
        LocalDateTime startDate = convertToLocalDateTime(startDateStr);
        LocalDateTime endDate = convertToLocalDateTime(endDateStr);
        return getAvailableVehiclesForDateRange(startDate, endDate);
    }
    
    public RentalStats getRentalStatistics() {
        List<Object[]> statusStats = rentalRepository.countRentalsByStatus();
        Double avgDuration = rentalRepository.calculateAverageRentalDuration();
        
        RentalStats stats = new RentalStats();
        stats.setAverageRentalDuration(avgDuration != null ? avgDuration : 0.0);
        
        for (Object[] stat : statusStats) {
            RentalStatus status = (RentalStatus) stat[0];
            Long count = (Long) stat[1];
            
            switch (status) {
                case PENDING -> stats.setPendingCount(count.intValue());
                case CONFIRMED -> stats.setConfirmedCount(count.intValue());
                case ACTIVE -> stats.setActiveCount(count.intValue());
                case COMPLETED -> stats.setCompletedCount(count.intValue());
                case CANCELLED -> stats.setCancelledCount(count.intValue());
                default -> { /* Ignore other statuses */ }
            }
        }
        
        return stats;
    }
    
    public BigDecimal calculateRevenue(LocalDateTime startDate, LocalDateTime endDate) {
        BigDecimal revenue = rentalRepository.calculateRevenueForPeriod(startDate, endDate);
        return revenue != null ? revenue : BigDecimal.ZERO;
    }
    
    // NEW: Overloaded method for String dates (for controller)
    public BigDecimal calculateRevenue(String startDateStr, String endDateStr) {
        LocalDateTime startDate = convertToLocalDateTime(startDateStr);
        LocalDateTime endDate = convertToLocalDateTime(endDateStr);
        return calculateRevenue(startDate, endDate);
    }
    
    public List<Rental> getOverdueRentals() {
        return rentalRepository.findOverdueRentals(LocalDateTime.now());
    }
    
    public List<Rental> getRentalsEndingToday() {
        return rentalRepository.findRentalsEndingToday(LocalDateTime.now());
    }
    
    public List<Rental> getUpcomingReturnRentals(int days) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime futureDate = now.plusDays(days);
        return rentalRepository.findRentalsEndingWithinDays(now, futureDate);
    }
    
    // PRIVATE HELPER METHODS
    private void validateRentalRequest(Long customerId, Long vehicleId, 
                                     LocalDateTime startDate, LocalDateTime endDate) {
        if (customerId == null) throw new IllegalArgumentException("Customer ID is required");
        if (vehicleId == null) throw new IllegalArgumentException("Vehicle ID is required");
        if (startDate == null || endDate == null) throw new IllegalArgumentException("Start date and end date are required");
        if (startDate.isAfter(endDate)) throw new IllegalArgumentException("Start date cannot be after end date");
        if (startDate.isBefore(LocalDateTime.now().minusHours(1))) throw new IllegalArgumentException("Cannot create rental for past dates");
        
        long daysBetween = ChronoUnit.DAYS.between(startDate.toLocalDate(), endDate.toLocalDate());
        if (daysBetween < 1) throw new IllegalArgumentException("Rental must be for at least 1 day");
        if (daysBetween > 365) throw new IllegalArgumentException("Rental cannot exceed 365 days");
    }
    
    private void validateCustomerEligibility(Customer customer, Vehicle vehicle) {
        if (!customer.getIsActive()) throw new IllegalStateException("Customer account is inactive");
        if (!customer.isLicenseValid()) throw new IllegalStateException("Driver's license is expired");
        
        String vehicleType = getVehicleType(vehicle);
        if (!customer.canRentVehicleType(vehicleType)) {
            throw new IllegalStateException("Customer's license type does not allow renting " + vehicleType);
        }
        
        if (vehicle instanceof Bike && ((Bike) vehicle).isSportBike() && customer.getAge() < 21) {
            throw new IllegalStateException("Must be at least 21 years old to rent sport bikes");
        }
        
        if (vehicle instanceof Truck && customer.getAge() < 25) {
            throw new IllegalStateException("Must be at least 25 years old to rent trucks");
        }
    }
    
    private void validateVehicleAvailability(Vehicle vehicle, LocalDateTime startDate, LocalDateTime endDate) {
        if (!vehicle.isAvailable()) throw new IllegalStateException("Vehicle is not available for rental");
        if (!isVehicleAvailable(vehicle, startDate, endDate)) throw new IllegalStateException("Vehicle is already booked for the selected dates");
    }
    
    private void applyDiscounts(Rental rental) {
        Customer customer = rental.getCustomer();
        double discountPercentage = customerService.calculateDiscountPercentage(customer.getId());
        
        if (discountPercentage > 0) {
            BigDecimal originalPrice = rental.getTotalPrice();
            BigDecimal discount = originalPrice.multiply(BigDecimal.valueOf(discountPercentage));
            BigDecimal discountedPrice = originalPrice.subtract(discount);
            rental.setTotalPrice(discountedPrice);
        }
    }
    
    private String getVehicleType(Vehicle vehicle) {
        if (vehicle instanceof Car) return "CAR";
        if (vehicle instanceof Bike) return "BIKE";
        if (vehicle instanceof Truck) return "TRUCK";
        return "UNKNOWN";
    }
    
    // INNER CLASSES
    public static class RentalCompletionResult {
        private Rental rental;
        private BigDecimal finalAmount;
        private int loyaltyPointsEarned;
        private boolean isLateReturn;
        
        public Rental getRental() { return rental; }
        public void setRental(Rental rental) { this.rental = rental; }
        public BigDecimal getFinalAmount() { return finalAmount; }
        public void setFinalAmount(BigDecimal finalAmount) { this.finalAmount = finalAmount; }
        public int getLoyaltyPointsEarned() { return loyaltyPointsEarned; }
        public void setLoyaltyPointsEarned(int loyaltyPointsEarned) { this.loyaltyPointsEarned = loyaltyPointsEarned; }
        public boolean isLateReturn() { return isLateReturn; }
        public void setIsLateReturn(boolean lateReturn) { isLateReturn = lateReturn; }
    }
    
    public static class RentalStats {
        private int pendingCount;
        private int confirmedCount;
        private int activeCount;
        private int completedCount;
        private int cancelledCount;
        private double averageRentalDuration;
        
        public int getPendingCount() { return pendingCount; }
        public void setPendingCount(int pendingCount) { this.pendingCount = pendingCount; }
        public int getConfirmedCount() { return confirmedCount; }
        public void setConfirmedCount(int confirmedCount) { this.confirmedCount = confirmedCount; }
        public int getActiveCount() { return activeCount; }
        public void setActiveCount(int activeCount) { this.activeCount = activeCount; }
        public int getCompletedCount() { return completedCount; }
        public void setCompletedCount(int completedCount) { this.completedCount = completedCount; }
        public int getCancelledCount() { return cancelledCount; }
        public void setCancelledCount(int cancelledCount) { this.cancelledCount = cancelledCount; }
        public double getAverageRentalDuration() { return averageRentalDuration; }
        public void setAverageRentalDuration(double averageRentalDuration) { this.averageRentalDuration = averageRentalDuration; }
        public int getTotalRentals() { return pendingCount + confirmedCount + activeCount + completedCount + cancelledCount; }
    }
}