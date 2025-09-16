package com.vehiclerental.model;

/**
 * Enum representing different types of driving licenses
 * Used to determine what vehicles a customer can rent
 */
public enum LicenseType {
    MOTORCYCLE,     // Can rent bikes only
    REGULAR,        // Can rent cars and bikes
    COMMERCIAL      // Can rent all vehicles including trucks
}