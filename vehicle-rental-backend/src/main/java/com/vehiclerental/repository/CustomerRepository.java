package com.vehiclerental.repository;

import com.vehiclerental.model.Customer;
import com.vehiclerental.model.LicenseType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    // EXISTING METHODS...
    Optional<Customer> findByEmail(String email);
    Optional<Customer> findByLicenseNumber(String licenseNumber);
    List<Customer> findByLicenseType(LicenseType licenseType);
    List<Customer> findByIsActiveTrue();
    List<Customer> findByIsActiveFalse();
    List<Customer> findByCity(String city);
    List<Customer> findByState(String state);
    List<Customer> findByRegistrationDateAfter(LocalDate date);
    List<Customer> findByLoyaltyPointsGreaterThan(Integer points);
    
    @Query("SELECT c FROM Customer c WHERE " +
           "LOWER(c.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR " +
           "LOWER(c.lastName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Customer> findByNameContaining(@Param("name") String name);
    
    @Query("SELECT c FROM Customer c WHERE c.licenseExpiryDate BETWEEN :startDate AND :endDate")
    List<Customer> findByLicenseExpiringBetween(
        @Param("startDate") LocalDate startDate, 
        @Param("endDate") LocalDate endDate
    );
    
    List<Customer> findByLicenseExpiryDateBefore(LocalDate currentDate);
    
    @Query("SELECT c FROM Customer c WHERE " +
           "YEAR(CURRENT_DATE) - YEAR(c.dateOfBirth) BETWEEN :minAge AND :maxAge")
    List<Customer> findByAgeBetween(@Param("minAge") Integer minAge, @Param("maxAge") Integer maxAge);
    
    boolean existsByEmail(String email);
    boolean existsByLicenseNumber(String licenseNumber);
    boolean existsByPhoneNumber(String phoneNumber);
    
    @Query("SELECT c FROM Customer c WHERE c.isActive = true ORDER BY c.loyaltyPoints DESC")
    List<Customer> findTopCustomersByLoyaltyPoints();
    
    @Query("SELECT c.licenseType, COUNT(c) FROM Customer c GROUP BY c.licenseType")
    List<Object[]> countCustomersByLicenseType();
    
    @Query("SELECT YEAR(c.registrationDate), MONTH(c.registrationDate), COUNT(c) " +
           "FROM Customer c GROUP BY YEAR(c.registrationDate), MONTH(c.registrationDate) " +
           "ORDER BY YEAR(c.registrationDate) DESC, MONTH(c.registrationDate) DESC")
    List<Object[]> getCustomerRegistrationStats();
    
    @Query("SELECT c FROM Customer c WHERE c.city = :city AND c.state = :state")
    List<Customer> findByLocation(@Param("city") String city, @Param("state") String state);
    
    @Query("SELECT c FROM Customer c WHERE c.loyaltyPoints > 100 OR c.registrationDate < :oneYearAgo")
    List<Customer> findCustomersEligibleForDiscount(@Param("oneYearAgo") LocalDate oneYearAgo);
    
    // NEW ADMIN METHODS - ADD THESE:
    
    /**
     * Find all admin customers
     * Useful for admin management and permissions
     */
    List<Customer> findByIsAdminTrue();
    
    /**
     * Find customers by admin status
     * Useful for filtering admin/non-admin users
     */
    List<Customer> findByIsAdmin(Boolean isAdmin);
    
    /**
     * Find active admin customers
     * Useful for finding currently active administrators
     */
    List<Customer> findByIsAdminTrueAndIsActiveTrue();
    
    /**
     * Find customers by admin status and active status
     * Useful for advanced user filtering
     */
    List<Customer> findByIsAdminAndIsActive(Boolean isAdmin, Boolean isActive);
    
    /**
     * Find admin customer by email
     * Useful for admin authentication and lookup
     */
    Optional<Customer> findByIsAdminTrueAndEmail(String email);
    
    /**
     * Count admin customers
     * Useful for admin statistics and reporting
     */
    Long countByIsAdminTrue();
    
    /**
     * Count active admin customers
     * Useful for monitoring active administrators
     */
    Long countByIsAdminTrueAndIsActiveTrue();
    
    /**
     * CUSTOM QUERY: Find admins with expiring licenses
     * Useful for sending renewal reminders to admins
     */
    @Query("SELECT c FROM Customer c WHERE c.isAdmin = true AND c.licenseExpiryDate BETWEEN :startDate AND :endDate")
    List<Customer> findAdminsWithExpiringLicenses(
        @Param("startDate") LocalDate startDate, 
        @Param("endDate") LocalDate endDate
    );
    
    /**
     * CUSTOM QUERY: Find top loyal admin customers
     * Useful for rewarding admin users
     */
    @Query("SELECT c FROM Customer c WHERE c.isAdmin = true ORDER BY c.loyaltyPoints DESC")
    List<Customer> findTopAdminCustomersByLoyaltyPoints();
    
    
}