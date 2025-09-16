package com.vehiclerental.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * ABSTRACTION: Abstract base class - cannot be instantiated directly
 * This represents the concept of a "Vehicle" without being a specific type
 */
@Entity
@Table(name = "vehicles")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "vehicle_type", discriminatorType = DiscriminatorType.STRING)
public abstract class Vehicle {
    
    // ENCAPSULATION: Private fields with controlled access
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String brand;
    
    @Column(nullable = false)
    private String model;
    
    @Column(nullable = false)
    private String licensePlate;
    
    @Column(nullable = false, name = "manufacture_year")
    private Integer year;
    
    @Column(nullable = false)
    private BigDecimal basePricePerDay;
    
    @Enumerated(EnumType.STRING)
    private VehicleStatus status;
    
    private String color;
    private Integer mileage;
    
    // Default constructor (required by JPA)
    public Vehicle() {}
    
    // Constructor with essential fields
    public Vehicle(String brand, String model, String licensePlate, 
                   Integer year, BigDecimal basePricePerDay, String color) {
        this.brand = brand;
        this.model = model;
        this.licensePlate = licensePlate;
        this.year = year;
        this.basePricePerDay = basePricePerDay;
        this.color = color;
        this.status = VehicleStatus.AVAILABLE;
        this.mileage = 0;
    }
    
    // ABSTRACTION: Abstract method - each vehicle type must implement its own calculation
    // POLYMORPHISM: Different vehicle types will have different implementations
    public abstract BigDecimal calculateRentalPrice(int days);
    
    // ABSTRACTION: Abstract method for vehicle-specific features
    public abstract String getVehicleFeatures();
    
    // NEW: Method to get vehicle type for frontend
    @Transient // This field won't be persisted in database
    public String getType() {
        if (this instanceof Car) return "CAR";
        if (this instanceof Bike) return "BIKE";
        if (this instanceof Truck) return "TRUCK";
        return "UNKNOWN";
    }
    
    // ENCAPSULATION: Controlled access to private fields through getters/setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getBrand() {
        return brand;
    }
    
    public void setBrand(String brand) {
        this.brand = brand;
    }
    
    public String getModel() {
        return model;
    }
    
    public void setModel(String model) {
        this.model = model;
    }
    
    public String getLicensePlate() {
        return licensePlate;
    }
    
    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }
    
    // FIXED: Correct getter and setter names
    public Integer getYear() {
        return year;
    }
    
    public void setYear(Integer year) {
        this.year = year;
    }
    
    public BigDecimal getBasePricePerDay() {
        return basePricePerDay;
    }
    
    public void setBasePricePerDay(BigDecimal basePricePerDay) {
        this.basePricePerDay = basePricePerDay;
    }
    
    public VehicleStatus getStatus() {
        return status;
    }
    
    public void setStatus(VehicleStatus status) {
        this.status = status;
    }
    
    public String getColor() {
        return color;
    }
    
    public void setColor(String color) {
        this.color = color;
    }
    
    public Integer getMileage() {
        return mileage;
    }
    
    public void setMileage(Integer mileage) {
        this.mileage = mileage;
    }
    
    // Business logic method
    public boolean isAvailable() {
        return this.status == VehicleStatus.AVAILABLE;
    }
    
    public void rentOut() {
        this.status = VehicleStatus.RENTED;
    }
    
    public void returnVehicle() {
        this.status = VehicleStatus.AVAILABLE;
    }
    
    // Common method that can be overridden (POLYMORPHISM)
    public String getDisplayInfo() {
        return String.format("%s %s %s (%d) - $%.2f/day", 
            brand, model, color, year, basePricePerDay);
    }
    
    @Override
    public String toString() {
        return String.format("Vehicle{id=%d, brand='%s', model='%s', licensePlate='%s', type='%s'}", 
            id, brand, model, licensePlate, getType());
    }
}