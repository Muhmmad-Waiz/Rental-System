package com.vehiclerental.model;

/**
 * Enum representing different states a rental can be in
 * This tracks the lifecycle of a rental transaction
 */
public enum RentalStatus {
    PENDING,      // Customer requested rental, waiting for confirmation
    CONFIRMED,    // Rental is confirmed, waiting for pickup
    ACTIVE,       // Vehicle is currently rented out
    COMPLETED,    // Rental completed successfully
    CANCELLED,    // Rental was cancelled
    OVERDUE       // Vehicle return is overdue
}