package com.vehiclerental.dto;

import java.math.BigDecimal;

public class VehicleRequestDTO {
    private String brand;
    private String model;
    private String licensePlate;
    private Integer year;
    private BigDecimal basePricePerDay;
    private String color;
    private String vehicleType; // CAR, BIKE, TRUCK
    private String status;
    
    // Car-specific fields
    private Integer numberOfDoors;
    private String fuelType;
    private Boolean hasAirConditioning;
    private Boolean hasGPS;
    private String transmissionType;
    private Integer seatingCapacity;
    
    // Bike-specific fields
    private Integer engineCapacity;
    private String bikeType;
    private Boolean hasHelmet;
    private Boolean hasStorageBox;
    private String bikeFuelType;
    private Boolean isGearBike;
    
    // Truck-specific fields
    private Double loadCapacity;
    private String truckType;
    private Boolean hasLiftGate;
    private Boolean truckHasGPS;
    private String truckFuelType;
    private Integer numberOfAxles;
    private Boolean requiresCommercialLicense;
    private Double truckLength;

    // Getters and setters for all fields
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getLicensePlate() { return licensePlate; }
    public void setLicensePlate(String licensePlate) { this.licensePlate = licensePlate; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public BigDecimal getBasePricePerDay() { return basePricePerDay; }
    public void setBasePricePerDay(BigDecimal basePricePerDay) { this.basePricePerDay = basePricePerDay; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // Car getters/setters
    public Integer getNumberOfDoors() { return numberOfDoors; }
    public void setNumberOfDoors(Integer numberOfDoors) { this.numberOfDoors = numberOfDoors; }

    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }

    public Boolean getHasAirConditioning() { return hasAirConditioning; }
    public void setHasAirConditioning(Boolean hasAirConditioning) { this.hasAirConditioning = hasAirConditioning; }

    public Boolean getHasGPS() { return hasGPS; }
    public void setHasGPS(Boolean hasGPS) { this.hasGPS = hasGPS; }

    public String getTransmissionType() { return transmissionType; }
    public void setTransmissionType(String transmissionType) { this.transmissionType = transmissionType; }

    public Integer getSeatingCapacity() { return seatingCapacity; }
    public void setSeatingCapacity(Integer seatingCapacity) { this.seatingCapacity = seatingCapacity; }

    // Bike getters/setters
    public Integer getEngineCapacity() { return engineCapacity; }
    public void setEngineCapacity(Integer engineCapacity) { this.engineCapacity = engineCapacity; }

    public String getBikeType() { return bikeType; }
    public void setBikeType(String bikeType) { this.bikeType = bikeType; }

    public Boolean getHasHelmet() { return hasHelmet; }
    public void setHasHelmet(Boolean hasHelmet) { this.hasHelmet = hasHelmet; }

    public Boolean getHasStorageBox() { return hasStorageBox; }
    public void setHasStorageBox(Boolean hasStorageBox) { this.hasStorageBox = hasStorageBox; }

    public String getBikeFuelType() { return bikeFuelType; }
    public void setBikeFuelType(String bikeFuelType) { this.bikeFuelType = bikeFuelType; }

    public Boolean getIsGearBike() { return isGearBike; }
    public void setIsGearBike(Boolean isGearBike) { this.isGearBike = isGearBike; }

    // Truck getters/setters
    public Double getLoadCapacity() { return loadCapacity; }
    public void setLoadCapacity(Double loadCapacity) { this.loadCapacity = loadCapacity; }

    public String getTruckType() { return truckType; }
    public void setTruckType(String truckType) { this.truckType = truckType; }

    public Boolean getHasLiftGate() { return hasLiftGate; }
    public void setHasLiftGate(Boolean hasLiftGate) { this.hasLiftGate = hasLiftGate; }

    public Boolean getTruckHasGPS() { return truckHasGPS; }
    public void setTruckHasGPS(Boolean truckHasGPS) { this.truckHasGPS = truckHasGPS; }

    public String getTruckFuelType() { return truckFuelType; }
    public void setTruckFuelType(String truckFuelType) { this.truckFuelType = truckFuelType; }

    public Integer getNumberOfAxles() { return numberOfAxles; }
    public void setNumberOfAxles(Integer numberOfAxles) { this.numberOfAxles = numberOfAxles; }

    public Boolean getRequiresCommercialLicense() { return requiresCommercialLicense; }
    public void setRequiresCommercialLicense(Boolean requiresCommercialLicense) { this.requiresCommercialLicense = requiresCommercialLicense; }

    public Double getTruckLength() { return truckLength; }
    public void setTruckLength(Double truckLength) { this.truckLength = truckLength; }
}