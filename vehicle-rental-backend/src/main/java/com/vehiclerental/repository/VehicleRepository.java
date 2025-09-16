package com.vehiclerental.repository;

import com.vehiclerental.model.Vehicle;
import com.vehiclerental.model.VehicleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * REPOSITORY PATTERN: Interface for Vehicle database operations
 * Spring Data JPA automatically implements all these methods!
 * 
 * WHY THIS IS PROFESSIONAL:
 * - Separation of concerns (data access logic separate from business logic)
 * - Spring provides automatic implementations
 * - Custom query methods using method naming conventions
 * - Type-safe database operations
 */
@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    
    // SPRING MAGIC: These methods are automatically implemented based on method names!
    
    /**
     * Find vehicles by status (available, rented, etc.)
     * Method name convention: findBy + FieldName
     */
    List<Vehicle> findByStatus(VehicleStatus status);
    
    /**
     * Find available vehicles only
     * This is what customers will see when browsing
     */
    default List<Vehicle> findAvailableVehicles() {
        return findByStatus(VehicleStatus.AVAILABLE);
    }
    
    /**
     * Find vehicles by brand
     * Example: findByBrand("Toyota") returns all Toyota vehicles
     */
    List<Vehicle> findByBrand(String brand);
    
    /**
     * Find vehicles by brand and model
     * Example: findByBrandAndModel("Toyota", "Camry")
     */
    List<Vehicle> findByBrandAndModel(String brand, String model);
    
    /**
     * Find vehicle by license plate (unique identifier)
     * Returns Optional because license plate should be unique
     */
    Optional<Vehicle> findByLicensePlate(String licensePlate);
    
    /**
     * Find vehicles by year range
     * Example: findByYearBetween(2020, 2023) returns cars from 2020-2023
     */
    List<Vehicle> findByYearBetween(Integer startYear, Integer endYear);
    
    /**
     * Find vehicles by price range
     * Example: findByBasePricePerDayBetween(50.0, 100.0) returns cars $50-100/day
     */
    List<Vehicle> findByBasePricePerDayBetween(BigDecimal minPrice, BigDecimal maxPrice);
    
    /**
     * Find vehicles by color
     * Example: findByColor("Red") returns all red vehicles
     */
    List<Vehicle> findByColor(String color);
    
    /**
     * CUSTOM QUERY: Find vehicles with mileage less than specified
     * Useful for finding newer/low-mileage vehicles
     */
    List<Vehicle> findByMileageLessThan(Integer maxMileage);
    
    /**
     * COMPLEX QUERY: Find available vehicles by type with price filter
     * Uses @Query annotation for custom SQL-like queries (JPQL)
     */
    @Query("SELECT v FROM Vehicle v WHERE v.status = :status AND TYPE(v) = :vehicleType AND v.basePricePerDay <= :maxPrice")
    List<Vehicle> findAvailableVehiclesByTypeAndMaxPrice(
        @Param("status") VehicleStatus status,
        @Param("vehicleType") Class<? extends Vehicle> vehicleType,
        @Param("maxPrice") BigDecimal maxPrice
    );
    
    /**
     * CUSTOM QUERY: Find vehicles by brand with case-insensitive search
     */
    @Query("SELECT v FROM Vehicle v WHERE LOWER(v.brand) LIKE LOWER(CONCAT('%', :brand, '%'))")
    List<Vehicle> findByBrandContainingIgnoreCase(@Param("brand") String brand);
    
    /**
     * CUSTOM QUERY: Count available vehicles by type
     * Useful for showing availability counts on frontend
     */
    @Query("SELECT COUNT(v) FROM Vehicle v WHERE v.status = 'AVAILABLE' AND TYPE(v) = :vehicleType")
    Long countAvailableVehiclesByType(@Param("vehicleType") Class<? extends Vehicle> vehicleType);
    
    /**
     * CUSTOM QUERY: Find newest vehicles (by year)
     * Useful for "Latest Arrivals" section
     */
    @Query("SELECT v FROM Vehicle v WHERE v.status = 'AVAILABLE' ORDER BY v.year DESC")
List<Vehicle> findNewestAvailableVehicles();

@Query("SELECT v FROM Vehicle v WHERE v.status = 'AVAILABLE' ORDER BY v.basePricePerDay ASC")
List<Vehicle> findCheapestAvailableVehicles();
    /**
     * DERIVED QUERY: Find vehicles by multiple statuses
     * Example: findByStatusIn(Arrays.asList(AVAILABLE, MAINTENANCE))
     */
    List<Vehicle> findByStatusIn(List<VehicleStatus> statuses);
    
    /**
     * DERIVED QUERY: Check if vehicle exists by license plate
     * Useful for validation before creating new vehicles
     */
    boolean existsByLicensePlate(String licensePlate);
    
    /**
     * CUSTOM QUERY: Get vehicle statistics
     * Returns count of vehicles grouped by status
     */
    @Query("SELECT v.status, COUNT(v) FROM Vehicle v GROUP BY v.status")
    List<Object[]> getVehicleStatsByStatus();
}