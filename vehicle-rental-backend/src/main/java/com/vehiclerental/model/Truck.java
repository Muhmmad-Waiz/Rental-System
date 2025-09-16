package com.vehiclerental.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * INHERITANCE: Truck extends Vehicle - inherits all properties and methods
 * POLYMORPHISM: Most expensive rental calculation due to size and commercial use
 */
@Entity
@DiscriminatorValue("TRUCK")
public class Truck extends Vehicle {
    
    // Truck-specific properties (ENCAPSULATION)
    private Double loadCapacity; // in tons (e.g., 2.5, 5.0, 10.0)
    private String truckType; // PICKUP, DELIVERY, CARGO, MOVING
    private Boolean hasLiftGate; // For loading heavy items
    private Boolean hasGPS;
    private String fuelType; // DIESEL, PETROL
    private Integer numberOfAxles;
    private Boolean requiresCommercialLicense;
    private Double truckLength; // in meters
    
    // Default constructor
    public Truck() {
        super();
    }
    
    // Constructor with truck-specific properties
    public Truck(String brand, String model, String licensePlate, Integer year,
                 BigDecimal basePricePerDay, String color, Double loadCapacity,
                 String truckType, Boolean hasLiftGate, Boolean hasGPS,
                 String fuelType, Integer numberOfAxles, Boolean requiresCommercialLicense,
                 Double truckLength) {
        
        // Call parent constructor (INHERITANCE)
        super(brand, model, licensePlate, year, basePricePerDay, color);
        
        // Set truck-specific properties
        this.loadCapacity = loadCapacity;
        this.truckType = truckType;
        this.hasLiftGate = hasLiftGate;
        this.hasGPS = hasGPS;
        this.fuelType = fuelType;
        this.numberOfAxles = numberOfAxles;
        this.requiresCommercialLicense = requiresCommercialLicense;
        this.truckLength = truckLength;
    }
    
    /**
     * POLYMORPHISM: Truck-specific rental price calculation
     * Most expensive due to commercial use and size
     */
    @Override
    public BigDecimal calculateRentalPrice(int days) {
        BigDecimal basePrice = getBasePricePerDay().multiply(BigDecimal.valueOf(days));
        BigDecimal finalPrice = basePrice;
        
        // Premium based on load capacity
        if (loadCapacity > 10.0) {
            finalPrice = finalPrice.add(BigDecimal.valueOf(50.0 * days)); // $50/day for heavy trucks
        } else if (loadCapacity > 5.0) {
            finalPrice = finalPrice.add(BigDecimal.valueOf(25.0 * days)); // $25/day for medium trucks
        } else if (loadCapacity > 2.0) {
            finalPrice = finalPrice.add(BigDecimal.valueOf(15.0 * days)); // $15/day for small trucks
        }
        
        // Premium for special features
        if (hasLiftGate) {
            finalPrice = finalPrice.add(BigDecimal.valueOf(20.0 * days)); // $20/day for lift gate
        }
        
        if (hasGPS) {
            finalPrice = finalPrice.add(BigDecimal.valueOf(5.0 * days)); // $5/day for GPS
        }
        
        // Commercial license requirement increases price
        if (requiresCommercialLicense) {
            finalPrice = finalPrice.add(BigDecimal.valueOf(30.0 * days)); // $30/day premium
        }
        
        // Moving truck premium (high demand)
        if ("MOVING".equals(truckType)) {
            finalPrice = finalPrice.add(BigDecimal.valueOf(40.0 * days)); // $40/day extra
        }
        
        // Long rental discount (but smaller than cars/bikes due to commercial use)
        if (days >= 7) {
            finalPrice = finalPrice.multiply(BigDecimal.valueOf(0.95)); // Only 5% discount
        }
        
        return finalPrice;
    }
    
    /**
     * POLYMORPHISM: Truck-specific features description
     */
    @Override
    public String getVehicleFeatures() {
        StringBuilder features = new StringBuilder();
        features.append("🚛 Truck Features: ");
        features.append(loadCapacity).append(" tons capacity, ");
        features.append(truckType).append(" truck, ");
        features.append(truckLength).append("m long, ");
        features.append(fuelType).append(" engine");
        
        if (hasLiftGate) {
            features.append(", Hydraulic lift gate");
        }
        
        if (hasGPS) {
            features.append(", GPS tracking");
        }
        
        if (requiresCommercialLicense) {
            features.append(", Requires commercial license");
        }
        
        features.append(", ").append(numberOfAxles).append(" axles");
        
        return features.toString();
    }
    
    /**
     * POLYMORPHISM: Override parent's display method with truck-specific info
     */
    @Override
    public String getDisplayInfo() {
        return super.getDisplayInfo() + String.format(" | %.1f tons %s truck", 
            loadCapacity, truckType);
    }
    
    // Truck-specific business methods
    public boolean isHeavyDuty() {
        return loadCapacity > 5.0 && requiresCommercialLicense;
    }
    
    public boolean isSuitableForMoving() {
        return "MOVING".equals(truckType) || loadCapacity >= 2.0;
    }
    
    public boolean canCarryLoad(double requiredCapacity) {
        return this.loadCapacity >= requiredCapacity;
    }
    
    public double calculateFuelCostEstimate(int days, double fuelPricePerLiter) {
        // Rough estimate: trucks consume more fuel
        double dailyFuelConsumption = loadCapacity * 15; // liters per day (rough estimate)
        return days * dailyFuelConsumption * fuelPricePerLiter;
    }
    
    // ENCAPSULATION: Getters and setters for truck-specific properties
    public Double getLoadCapacity() {
        return loadCapacity;
    }
    
    public void setLoadCapacity(Double loadCapacity) {
        this.loadCapacity = loadCapacity;
    }
    
    public String getTruckType() {
        return truckType;
    }
    
    public void setTruckType(String truckType) {
        this.truckType = truckType;
    }
    
    public Boolean getHasLiftGate() {
        return hasLiftGate;
    }
    
    public void setHasLiftGate(Boolean hasLiftGate) {
        this.hasLiftGate = hasLiftGate;
    }
    
    public Boolean getHasGPS() {
        return hasGPS;
    }
    
    public void setHasGPS(Boolean hasGPS) {
        this.hasGPS = hasGPS;
    }
    
    public String getFuelType() {
        return fuelType;
    }
    
    public void setFuelType(String fuelType) {
        this.fuelType = fuelType;
    }
    
    public Integer getNumberOfAxles() {
        return numberOfAxles;
    }
    
    public void setNumberOfAxles(Integer numberOfAxles) {
        this.numberOfAxles = numberOfAxles;
    }
    
    public Boolean getRequiresCommercialLicense() {
        return requiresCommercialLicense;
    }
    
    public void setRequiresCommercialLicense(Boolean requiresCommercialLicense) {
        this.requiresCommercialLicense = requiresCommercialLicense;
    }
    
    public Double getTruckLength() {
        return truckLength;
    }
    
    public void setTruckLength(Double truckLength) {
        this.truckLength = truckLength;
    }
    
    @Override
    public String toString() {
        return String.format("Truck{%s, capacity=%.1f tons, type=%s, fuel=%s}", 
            super.toString(), loadCapacity, truckType, fuelType);
    }
}