package com.vehiclerental.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * ENCAPSULATION: Rental entity representing a rental transaction
 * RELATIONSHIPS: Links Customer and Vehicle together
 * This is where the business logic of renting happens
 */
@Entity
@Table(name = "rentals")
public class Rental {
    
    // ENCAPSULATION: Private fields with controlled access
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // RELATIONSHIPS: Many rentals belong to one customer
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    // RELATIONSHIPS: Many rentals can use one vehicle (at different times)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;
    
    // Rental details
    @Column(nullable = false)
    private LocalDateTime rentalStartDate;
    
    @Column(nullable = false)
    private LocalDateTime rentalEndDate;
    
    private LocalDateTime actualReturnDate;
    
    @Column(nullable = false)
    private BigDecimal totalPrice;
    
    @Column(nullable = false)
    private Integer rentalDays;
    
    @Enumerated(EnumType.STRING)
    private RentalStatus status;
    
    // Additional charges
    private BigDecimal lateFee;
    private BigDecimal damageFee;
    private BigDecimal cleaningFee;
    
    // Rental location details
    private String pickupLocation;
    private String returnLocation;
    
    // Notes and feedback
    private String specialRequests;
    private String damageNotes;
    private Integer customerRating; // 1-5 stars
    private String customerFeedback;
    
    // System fields
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Default constructor
    public Rental() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.status = RentalStatus.PENDING;
        this.lateFee = BigDecimal.ZERO;
        this.damageFee = BigDecimal.ZERO;
        this.cleaningFee = BigDecimal.ZERO;
    }
    
    // Constructor with essential fields
    public Rental(Customer customer, Vehicle vehicle, LocalDateTime rentalStartDate, 
                  LocalDateTime rentalEndDate, String pickupLocation, String returnLocation) {
        this();
        this.customer = customer;
        this.vehicle = vehicle;
        this.rentalStartDate = rentalStartDate;
        this.rentalEndDate = rentalEndDate;
        this.pickupLocation = pickupLocation;
        this.returnLocation = returnLocation;
        
        // Calculate rental days and total price
        this.rentalDays = calculateRentalDays();
        this.totalPrice = calculateTotalPrice();
    }
    
    // Business methods
    private int calculateRentalDays() {
        return (int) ChronoUnit.DAYS.between(rentalStartDate.toLocalDate(), rentalEndDate.toLocalDate());
    }
    
    private BigDecimal calculateTotalPrice() {
        if (vehicle != null && rentalDays > 0) {
            // POLYMORPHISM: Different vehicle types calculate price differently
            return vehicle.calculateRentalPrice(rentalDays);
        }
        return BigDecimal.ZERO;
    }
    
    public void confirmRental() {
        this.status = RentalStatus.CONFIRMED;
        this.vehicle.rentOut(); // Mark vehicle as rented
        this.updatedAt = LocalDateTime.now();
    }
    
    public void startRental() {
        this.status = RentalStatus.ACTIVE;
        this.updatedAt = LocalDateTime.now();
    }
    
    public BigDecimal completeRental() {
        this.status = RentalStatus.COMPLETED;
        this.actualReturnDate = LocalDateTime.now();
        this.vehicle.returnVehicle(); // Mark vehicle as available
        this.updatedAt = LocalDateTime.now();
        
        // Calculate any late fees
        if (isLateReturn()) {
            calculateLateFee();
        }
        
        // Add loyalty points to customer
        int loyaltyPoints = rentalDays * 10; // 10 points per day
        customer.addLoyaltyPoints(loyaltyPoints);
        
        return getTotalAmountDue();
    }
    
    public void cancelRental() {
        this.status = RentalStatus.CANCELLED;
        this.vehicle.returnVehicle(); // Make vehicle available again
        this.updatedAt = LocalDateTime.now();
    }
    
    public boolean isLateReturn() {
        return actualReturnDate != null && actualReturnDate.isAfter(rentalEndDate);
    }
    
    private void calculateLateFee() {
        if (isLateReturn()) {
            long lateHours = ChronoUnit.HOURS.between(rentalEndDate, actualReturnDate);
            // $10 per hour late fee
            this.lateFee = BigDecimal.valueOf(lateHours * 10.0);
        }
    }
    
    public BigDecimal getTotalAmountDue() {
        return totalPrice.add(lateFee).add(damageFee).add(cleaningFee);
    }
    
    public boolean canBeCancelled() {
        return status == RentalStatus.PENDING || status == RentalStatus.CONFIRMED;
    }
    
    public boolean isActive() {
        return status == RentalStatus.ACTIVE;
    }
    
    public boolean isCompleted() {
        return status == RentalStatus.COMPLETED;
    }
    
    public void addDamageFee(BigDecimal fee, String notes) {
        this.damageFee = this.damageFee.add(fee);
        this.damageNotes = notes;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void addCleaningFee(BigDecimal fee) {
        this.cleaningFee = this.cleaningFee.add(fee);
        this.updatedAt = LocalDateTime.now();
    }
    
    public void rateRental(int rating, String feedback) {
        this.customerRating = rating;
        this.customerFeedback = feedback;
        this.updatedAt = LocalDateTime.now();
    }
    
    // ENCAPSULATION: Getters and setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Customer getCustomer() {
        return customer;
    }
    
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }
    
    public Vehicle getVehicle() {
        return vehicle;
    }
    
    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }
    
    public LocalDateTime getRentalStartDate() {
        return rentalStartDate;
    }
    
    public void setRentalStartDate(LocalDateTime rentalStartDate) {
        this.rentalStartDate = rentalStartDate;
        this.rentalDays = calculateRentalDays();
        this.totalPrice = calculateTotalPrice();
    }
    
    public LocalDateTime getRentalEndDate() {
        return rentalEndDate;
    }
    
    public void setRentalEndDate(LocalDateTime rentalEndDate) {
        this.rentalEndDate = rentalEndDate;
        this.rentalDays = calculateRentalDays();
        this.totalPrice = calculateTotalPrice();
    }
    
    public LocalDateTime getActualReturnDate() {
        return actualReturnDate;
    }
    
    public void setActualReturnDate(LocalDateTime actualReturnDate) {
        this.actualReturnDate = actualReturnDate;
    }
    
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }
    
    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
    
    public Integer getRentalDays() {
        return rentalDays;
    }
    
    public void setRentalDays(Integer rentalDays) {
        this.rentalDays = rentalDays;
    }
    
    public RentalStatus getStatus() {
        return status;
    }
    
    public void setStatus(RentalStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }
    
    public BigDecimal getLateFee() {
        return lateFee;
    }
    
    public void setLateFee(BigDecimal lateFee) {
        this.lateFee = lateFee;
    }
    
    public BigDecimal getDamageFee() {
        return damageFee;
    }
    
    public void setDamageFee(BigDecimal damageFee) {
        this.damageFee = damageFee;
    }
    
    public BigDecimal getCleaningFee() {
        return cleaningFee;
    }
    
    public void setCleaningFee(BigDecimal cleaningFee) {
        this.cleaningFee = cleaningFee;
    }
    
    public String getPickupLocation() {
        return pickupLocation;
    }
    
    public void setPickupLocation(String pickupLocation) {
        this.pickupLocation = pickupLocation;
    }
    
    public String getReturnLocation() {
        return returnLocation;
    }
    
    public void setReturnLocation(String returnLocation) {
        this.returnLocation = returnLocation;
    }
    
    public String getSpecialRequests() {
        return specialRequests;
    }
    
    public void setSpecialRequests(String specialRequests) {
        this.specialRequests = specialRequests;
    }
    
    public String getDamageNotes() {
        return damageNotes;
    }
    
    public void setDamageNotes(String damageNotes) {
        this.damageNotes = damageNotes;
    }
    
    public Integer getCustomerRating() {
        return customerRating;
    }
    
    public void setCustomerRating(Integer customerRating) {
        this.customerRating = customerRating;
    }
    
    public String getCustomerFeedback() {
        return customerFeedback;
    }
    
    public void setCustomerFeedback(String customerFeedback) {
        this.customerFeedback = customerFeedback;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    @Override
    public String toString() {
        return String.format("Rental{id=%d, customer=%s, vehicle=%s, days=%d, status=%s}", 
            id, customer != null ? customer.getFullName() : "null", 
            vehicle != null ? vehicle.getDisplayInfo() : "null", rentalDays, status);
    }
}