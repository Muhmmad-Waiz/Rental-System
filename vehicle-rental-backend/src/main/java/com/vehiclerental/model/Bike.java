package com.vehiclerental.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * INHERITANCE: Bike extends Vehicle - inherits all properties and methods
 * POLYMORPHISM: Different rental calculation than Car or Truck
 */
@Entity
@DiscriminatorValue("BIKE")
public class Bike extends Vehicle {
    
    // Bike-specific properties (ENCAPSULATION)
    private Integer engineCapacity; // in CC (e.g., 150, 250, 1000)
    private String bikeType; // SPORT, CRUISER, TOURING, SCOOTER
    private Boolean hasHelmet;
    private Boolean hasStorageBox;
    private String fuelType; // PETROL, ELECTRIC
    private Boolean isGearBike; // Manual gear or automatic
    
    // Default constructor
    public Bike() {
        super();
    }
    
    // Constructor with bike-specific properties
    public Bike(String brand, String model, String licensePlate, Integer year,
                BigDecimal basePricePerDay, String color, Integer engineCapacity,
                String bikeType, Boolean hasHelmet, Boolean hasStorageBox,
                String fuelType, Boolean isGearBike) {
        
        // Call parent constructor (INHERITANCE)
        super(brand, model, licensePlate, year, basePricePerDay, color);
        
        // Set bike-specific properties
        this.engineCapacity = engineCapacity;
        this.bikeType = bikeType;
        this.hasHelmet = hasHelmet;
        this.hasStorageBox = hasStorageBox;
        this.fuelType = fuelType;
        this.isGearBike = isGearBike;
    }
    
    /**
     * POLYMORPHISM: Bike-specific rental price calculation
     * Bikes are generally cheaper than cars but have different pricing logic
     */
    @Override
    public BigDecimal calculateRentalPrice(int days) {
        BigDecimal basePrice = getBasePricePerDay().multiply(BigDecimal.valueOf(days));
        BigDecimal finalPrice = basePrice;
        
        // Premium for higher engine capacity
        if (engineCapacity > 500) {
            finalPrice = finalPrice.add(BigDecimal.valueOf(10.0 * days)); // $10/day extra for high-end bikes
        } else if (engineCapacity > 250) {
            finalPrice = finalPrice.add(BigDecimal.valueOf(5.0 * days)); // $5/day extra for mid-range bikes
        }
        
        // Premium for sport bikes
        if ("SPORT".equals(bikeType)) {
            finalPrice = finalPrice.add(BigDecimal.valueOf(8.0 * days)); // $8/day extra for sport bikes
        }
        
        // Include helmet rental if not provided
        if (!hasHelmet) {
            finalPrice = finalPrice.add(BigDecimal.valueOf(2.0 * days)); // $2/day helmet rental
        }
        
        // Discount for electric bikes (eco-friendly)
        if ("ELECTRIC".equals(fuelType)) {
            finalPrice = finalPrice.multiply(BigDecimal.valueOf(0.95)); // 5% discount
        }
        
        // Long rental discount
        if (days >= 5) {
            finalPrice = finalPrice.multiply(BigDecimal.valueOf(0.85)); // 15% discount
        }
        
        return finalPrice;
    }
    
    /**
     * POLYMORPHISM: Bike-specific features description
     */
    @Override
    public String getVehicleFeatures() {
        StringBuilder features = new StringBuilder();
        features.append("🏍️ Bike Features: ");
        features.append(engineCapacity).append("CC ");
        features.append(bikeType).append(" bike, ");
        features.append(fuelType).append(" engine");
        
        if (isGearBike) {
            features.append(", Manual gear");
        } else {
            features.append(", Automatic");
        }
        
        if (hasHelmet) {
            features.append(", Helmet included");
        }
        
        if (hasStorageBox) {
            features.append(", Storage box");
        }
        
        return features.toString();
    }
    
    /**
     * POLYMORPHISM: Override parent's display method with bike-specific info
     */
    @Override
    public String getDisplayInfo() {
        return super.getDisplayInfo() + String.format(" | %dCC %s bike", 
            engineCapacity, bikeType);
    }
    
    // Bike-specific business methods
    public boolean isSportBike() {
        return "SPORT".equals(bikeType) && engineCapacity > 300;
    }
    
    public boolean isEcoFriendly() {
        return "ELECTRIC".equals(fuelType) || engineCapacity < 150;
    }
    
    public boolean isSuitableForBeginners() {
        return engineCapacity <= 250 && !"SPORT".equals(bikeType);
    }
    
    // ENCAPSULATION: Getters and setters for bike-specific properties
    public Integer getEngineCapacity() {
        return engineCapacity;
    }
    
    public void setEngineCapacity(Integer engineCapacity) {
        this.engineCapacity = engineCapacity;
    }
    
    public String getBikeType() {
        return bikeType;
    }
    
    public void setBikeType(String bikeType) {
        this.bikeType = bikeType;
    }
    
    public Boolean getHasHelmet() {
        return hasHelmet;
    }
    
    public void setHasHelmet(Boolean hasHelmet) {
        this.hasHelmet = hasHelmet;
    }
    
    public Boolean getHasStorageBox() {
        return hasStorageBox;
    }
    
    public void setHasStorageBox(Boolean hasStorageBox) {
        this.hasStorageBox = hasStorageBox;
    }
    
    public String getFuelType() {
        return fuelType;
    }
    
    public void setFuelType(String fuelType) {
        this.fuelType = fuelType;
    }
    
    public Boolean getIsGearBike() {
        return isGearBike;
    }
    
    public void setIsGearBike(Boolean isGearBike) {
        this.isGearBike = isGearBike;
    }
    
    @Override
    public String toString() {
        return String.format("Bike{%s, engineCC=%d, type=%s, fuel=%s}", 
            super.toString(), engineCapacity, bikeType, fuelType);
    }
}