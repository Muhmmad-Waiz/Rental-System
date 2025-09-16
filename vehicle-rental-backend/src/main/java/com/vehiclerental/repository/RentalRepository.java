package com.vehiclerental.repository;

import com.vehiclerental.model.Rental;
import com.vehiclerental.model.RentalStatus;
import com.vehiclerental.model.Customer;
import com.vehiclerental.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * REPOSITORY PATTERN: Interface for Rental database operations
 * 
 * WHY THIS IS COMPLEX:
 * - Rentals connect customers and vehicles (relationship management)
 * - Time-based queries (date ranges, overdue rentals)
 * - Business analytics (revenue, popular vehicles, etc.)
 * - Status tracking and lifecycle management
 */
@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {
    
    // BASIC QUERIES
    
    /**
     * Find all rentals for a specific customer
     * Useful for customer rental history
     */
    List<Rental> findByCustomer(Customer customer);
    
    /**
     * Find rentals by customer ID (alternative approach)
     */
    List<Rental> findByCustomerId(Long customerId);
    
    /**
     * Find all rentals for a specific vehicle
     * Useful for vehicle rental history
     */
    List<Rental> findByVehicle(Vehicle vehicle);
    
    /**
     * Find rentals by vehicle ID
     */
    List<Rental> findByVehicleId(Long vehicleId);
    
    /**
     * Find rentals by status
     * Example: findByStatus(RentalStatus.ACTIVE) returns all active rentals
     */
    List<Rental> findByStatus(RentalStatus status);
    
    // STATUS-SPECIFIC QUERIES
    
    /**
     * Find active rentals (currently rented out)
     * These vehicles are not available for new rentals
     */
    default List<Rental> findActiveRentals() {
        return findByStatus(RentalStatus.ACTIVE);
    }
    
    /**
     * Find pending rentals (waiting for confirmation)
     * These need admin attention
     */
    default List<Rental> findPendingRentals() {
        return findByStatus(RentalStatus.PENDING);
    }
    
    /**
     * Find completed rentals
     * Useful for revenue calculations
     */
    default List<Rental> findCompletedRentals() {
        return findByStatus(RentalStatus.COMPLETED);
    }
    
    // TIME-BASED QUERIES
    
    /**
     * Find rentals starting on a specific date
     */
    List<Rental> findByRentalStartDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * Find rentals ending on a specific date
     */
    List<Rental> findByRentalEndDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    /**
     * CUSTOM QUERY: Find overdue rentals
     * These rentals should have been returned but haven't been
     */
    @Query("SELECT r FROM Rental r WHERE r.status = 'ACTIVE' AND r.rentalEndDate < :currentTime")
    List<Rental> findOverdueRentals(@Param("currentTime") LocalDateTime currentTime);
    
    /**
     * CUSTOM QUERY: Find rentals ending today
     * Useful for sending return reminders
     */
    @Query("SELECT r FROM Rental r WHERE r.status = 'ACTIVE' AND DATE(r.rentalEndDate) = DATE(:today)")
    List<Rental> findRentalsEndingToday(@Param("today") LocalDateTime today);
    
    /**
     * CUSTOM QUERY: Find rentals ending within next X days
     * Useful for advance notifications
     */
    @Query("SELECT r FROM Rental r WHERE r.status = 'ACTIVE' AND r.rentalEndDate BETWEEN :now AND :futureDate")
    List<Rental> findRentalsEndingWithinDays(@Param("now") LocalDateTime now, @Param("futureDate") LocalDateTime futureDate);
    
    // BUSINESS ANALYTICS QUERIES
    
    /**
     * CUSTOM QUERY: Calculate total revenue for a date range
     */
    @Query("SELECT SUM(r.totalPrice + r.lateFee + r.damageFee + r.cleaningFee) " +
           "FROM Rental r WHERE r.status = 'COMPLETED' AND r.actualReturnDate BETWEEN :startDate AND :endDate")
    BigDecimal calculateRevenueForPeriod(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    /**
     * CUSTOM QUERY: Count rentals by status
     */
    @Query("SELECT r.status, COUNT(r) FROM Rental r GROUP BY r.status")
    List<Object[]> countRentalsByStatus();
    
    /**
     * CUSTOM QUERY: Find most popular vehicles (by rental count)
     */
    @Query("SELECT r.vehicle, COUNT(r) as rentalCount FROM Rental r " +
           "WHERE r.status = 'COMPLETED' GROUP BY r.vehicle ORDER BY rentalCount DESC")
    List<Object[]> findMostPopularVehicles();
    
    /**
     * CUSTOM QUERY: Find most valuable customers (by total spending)
     */
    @Query("SELECT r.customer, SUM(r.totalPrice + r.lateFee + r.damageFee + r.cleaningFee) as totalSpent " +
           "FROM Rental r WHERE r.status = 'COMPLETED' GROUP BY r.customer ORDER BY totalSpent DESC")
    List<Object[]> findMostValuableCustomers();
    
    /**
     * CUSTOM QUERY: Get monthly rental statistics
     */
    @Query("SELECT YEAR(r.createdAt), MONTH(r.createdAt), COUNT(r), AVG(r.totalPrice) " +
           "FROM Rental r GROUP BY YEAR(r.createdAt), MONTH(r.createdAt) " +
           "ORDER BY YEAR(r.createdAt) DESC, MONTH(r.createdAt) DESC")
    List<Object[]> getMonthlyRentalStats();
    
    // VALIDATION QUERIES
    
    /**
     * CUSTOM QUERY: Check if vehicle is available for rental in date range
     * Prevents double-booking
     */
    @Query("SELECT COUNT(r) FROM Rental r WHERE r.vehicle = :vehicle AND r.status IN ('CONFIRMED', 'ACTIVE') " +
           "AND ((r.rentalStartDate <= :endDate AND r.rentalEndDate >= :startDate))")
    Long countConflictingRentals(@Param("vehicle") Vehicle vehicle, 
                                @Param("startDate") LocalDateTime startDate, 
                                @Param("endDate") LocalDateTime endDate);
    
    /**
     * Helper method to check vehicle availability
     */
    default boolean isVehicleAvailable(Vehicle vehicle, LocalDateTime startDate, LocalDateTime endDate) {
        return countConflictingRentals(vehicle, startDate, endDate) == 0;
    }
    
    /**
     * Find customer's active rental (customer can only have one active rental)
     */
    Optional<Rental> findByCustomerAndStatus(Customer customer, RentalStatus status);
    
    /**
     * CUSTOM QUERY: Find rentals with additional fees
     * Useful for damage/cleaning fee reports
     */
    @Query("SELECT r FROM Rental r WHERE r.lateFee > 0 OR r.damageFee > 0 OR r.cleaningFee > 0")
    List<Rental> findRentalsWithAdditionalFees();
    
    /**
     * CUSTOM QUERY: Find highly rated rentals
     * Useful for testimonials and service quality analysis
     */
    @Query("SELECT r FROM Rental r WHERE r.customerRating >= :minRating AND r.customerFeedback IS NOT NULL")
    List<Rental> findHighlyRatedRentals(@Param("minRating") Integer minRating);
    
    /**
     * CUSTOM QUERY: Calculate average rental duration
     */
    @Query("SELECT AVG(r.rentalDays) FROM Rental r WHERE r.status = 'COMPLETED'")
    Double calculateAverageRentalDuration();
    
    /**
     * CUSTOM QUERY: Find rentals by pickup location
     * Useful for location-based analytics
     */
    List<Rental> findByPickupLocation(String pickupLocation);
    
    /**
     * CUSTOM QUERY: Find long-term rentals (more than X days)
     */
    List<Rental> findByRentalDaysGreaterThan(Integer days);
}