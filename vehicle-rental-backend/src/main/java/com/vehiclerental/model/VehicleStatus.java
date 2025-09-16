package com.vehiclerental.model;

/**
 * Enum representing different states a vehicle can be in
 * This is used by the Vehicle class
 */
public enum VehicleStatus {
    AVAILABLE,      // Vehicle is ready to be rented
    RENTED,         // Vehicle is currently rented out
    MAINTENANCE,    // Vehicle is under maintenance
    OUT_OF_SERVICE  // Vehicle is not available for rent
}