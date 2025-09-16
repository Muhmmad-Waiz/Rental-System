package com.vehiclerental.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * INHERITANCE: Car extends Vehicle - inherits all properties and methods
 * POLYMORPHISM: Overrides abstract methods with car-specific implementations
 */
@Entity
@DiscriminatorValue("CAR")
public class Car extends Vehicle {
    
    // Car-specific properties (ENCAPSULATION)
    private Integer numberOfDoors;
    private String fuelType; // PETROL, DIESEL, ELECTRIC, HYBRID
    private Boolean hasAirConditioning;
    private Boolean hasGPS;
    private String transmissionType; // MANUAL, AUTOMATIC
    private Integer seatingCapacity;
    
    // Default constructor
    public Car() {
        super();
    }
    
    // Constructor with all car-specific properties
    public Car(String brand, String model, String licensePlate, Integer year, 
               BigDecimal basePricePerDay, String color, Integer numberOfDoors, 
               String fuelType, Boolean hasAirConditioning, Boolean hasGPS, 
               String transmissionType, Integer seatingCapacity) {
        
        // Call parent constructor (INHERITANCE)
        super(brand, model, licensePlate, year, basePricePerDay, color);
        
        // Set car-specific properties
        this.numberOfDoors = numberOfDoors;
        this.fuelType = fuelType;
        this.hasAirConditioning = hasAirConditioning;
        this.hasGPS = hasGPS;
        this.transmissionType = transmissionType;
        this.seatingCapacity = seatingCapacity;
    }
    
    /**
     * POLYMORPHISM: Car-specific rental price calculation
     * Different logic than Bike or Truck
     */
    @Override
    public BigDecimal calculateRentalPrice(int days) {
        BigDecimal basePrice = getBasePricePerDay().multiply(BigDecimal.valueOf(days));
        BigDecimal finalPrice = basePrice;
        
        // Add premium for luxury features
        if (hasAirConditioning) {
            finalPrice = finalPrice.add(BigDecimal.valueOf(5.0 * days)); // $5/day extra
        }
        
        if (hasGPS) {
            finalPrice = finalPrice.add(BigDecimal.valueOf(3.0 * days)); // $3/day extra
        }
        
        if ("AUTOMATIC".equals(transmissionType)) {
            finalPrice = finalPrice.add(BigDecimal.valueOf(7.0 * days)); // $7/day extra
        }
        
        // Discount for longer rentals
        if (days >= 7) {
            finalPrice = finalPrice.multiply(BigDecimal.valueOf(0.9)); // 10% discount
        }
        
        return finalPrice;
    }
    
    /**
     * POLYMORPHISM: Car-specific features description
     */
    @Override
    public String getVehicleFeatures() {
        StringBuilder features = new StringBuilder();
        features.append("🚗 Car Features: ");
        features.append(numberOfDoors).append(" doors, ");
        features.append(seatingCapacity).append(" seats, ");
        features.append(transmissionType).append(" transmission, ");
        features.append(fuelType).append(" fuel");
        
        if (hasAirConditioning) {
            features.append(", Air Conditioning");
        }
        
        if (hasGPS) {
            features.append(", GPS Navigation");
        }
        
        return features.toString();
    }
    
    /**
     * POLYMORPHISM: Override parent's display method with car-specific info
     */
    @Override
    public String getDisplayInfo() {
        return super.getDisplayInfo() + String.format(" | %d-door %s %s", 
            numberOfDoors, transmissionType, fuelType);
    }
    
    // Car-specific business methods
    public boolean isFuelEfficient() {
        return "ELECTRIC".equals(fuelType) || "HYBRID".equals(fuelType);
    }
    
    public boolean isLuxury() {
        return hasAirConditioning && hasGPS && "AUTOMATIC".equals(transmissionType);
    }
    
    // ENCAPSULATION: Getters and setters for car-specific properties
    public Integer getNumberOfDoors() {
        return numberOfDoors;
    }
    
    public void setNumberOfDoors(Integer numberOfDoors) {
        this.numberOfDoors = numberOfDoors;
    }
    
    public String getFuelType() {
        return fuelType;
    }
    
    public void setFuelType(String fuelType) {
        this.fuelType = fuelType;
    }
    
    public Boolean getHasAirConditioning() {
        return hasAirConditioning;
    }
    
    public void setHasAirConditioning(Boolean hasAirConditioning) {
        this.hasAirConditioning = hasAirConditioning;
    }
    
    public Boolean getHasGPS() {
        return hasGPS;
    }
    
    public void setHasGPS(Boolean hasGPS) {
        this.hasGPS = hasGPS;
    }
    
    public String getTransmissionType() {
        return transmissionType;
    }
    
    public void setTransmissionType(String transmissionType) {
        this.transmissionType = transmissionType;
    }
    
    public Integer getSeatingCapacity() {
        return seatingCapacity;
    }
    
    public void setSeatingCapacity(Integer seatingCapacity) {
        this.seatingCapacity = seatingCapacity;
    }
    
    @Override
    public String toString() {
        return String.format("Car{%s, doors=%d, fuel=%s, transmission=%s}", 
            super.toString(), numberOfDoors, fuelType, transmissionType);
    }
}