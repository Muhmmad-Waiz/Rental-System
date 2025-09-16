package com.vehiclerental.service;

import com.vehiclerental.model.Customer;
import com.vehiclerental.model.LicenseType;
import com.vehiclerental.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * SERVICE LAYER: Business logic for customer management
 * 
 * WHY THIS IS IMPORTANT:
 * - Handles customer registration and validation
 * - Manages customer authentication logic
 * - Implements loyalty program rules
 * - Validates driver's license and eligibility
 * - Customer search and management
 */
@Service
public class CustomerService {
    
    // DEPENDENCY INJECTION
    private final CustomerRepository customerRepository;
    
    // Email validation pattern
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    
    // Phone number validation pattern (basic)
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("^[\\d\\-\\+\\(\\)\\s]+$");
    
    @Autowired
    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    
    // BASIC CRUD OPERATIONS
    
    /**
     * Get all customers
     */
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }
    
    /**
     * Get customer by ID
     */
    public Optional<Customer> getCustomerById(Long id) {
        return customerRepository.findById(id);
    }
    
    /**
     * Register new customer
     * BUSINESS RULES: Validate all data, check for duplicates
     */
    public Customer registerCustomer(Customer customer) {
        // Validate customer data
        validateCustomerRegistration(customer);
        
        // Check for duplicate email
        if (customerRepository.existsByEmail(customer.getEmail())) {
            throw new IllegalArgumentException("Customer with email " + customer.getEmail() + " already exists");
        }
        
        // Check for duplicate license number
        if (customerRepository.existsByLicenseNumber(customer.getLicenseNumber())) {
            throw new IllegalArgumentException("Customer with license number " + customer.getLicenseNumber() + " already exists");
        }
        
        // Set default values
        customer.setRegistrationDate(LocalDate.now());
        customer.setIsActive(true);
        customer.setLoyaltyPoints(0);
        
        return customerRepository.save(customer);
    }
    
    /**
     * Update customer information
     * BUSINESS RULE: Cannot change email or license number if already exists for another customer
     */
    public Customer updateCustomer(Customer customer) {
        if (customer.getId() == null) {
            throw new IllegalArgumentException("Customer ID is required for update");
        }
        
        // Check if customer exists
        Optional<Customer> existingCustomer = customerRepository.findById(customer.getId());
        if (!existingCustomer.isPresent()) {
            throw new IllegalArgumentException("Customer not found");
        }
        
        // Validate updated data
        validateCustomerUpdate(customer);
        
        // Check for duplicate email (excluding current customer)
        Optional<Customer> customerWithEmail = customerRepository.findByEmail(customer.getEmail());
        if (customerWithEmail.isPresent() && !customerWithEmail.get().getId().equals(customer.getId())) {
            throw new IllegalArgumentException("Email already exists for another customer");
        }
        
        // Check for duplicate license number (excluding current customer)
        Optional<Customer> customerWithLicense = customerRepository.findByLicenseNumber(customer.getLicenseNumber());
        if (customerWithLicense.isPresent() && !customerWithLicense.get().getId().equals(customer.getId())) {
            throw new IllegalArgumentException("License number already exists for another customer");
        }
        
        return customerRepository.save(customer);
    }
    
    /**
     * Delete customer
     * BUSINESS RULE: Cannot delete customer with active rentals
     */
    public void deleteCustomer(Long id) {
        Optional<Customer> customer = customerRepository.findById(id);
        if (customer.isPresent()) {
            // In a real system, check for active rentals first
            customerRepository.deleteById(id);
        } else {
            throw new IllegalArgumentException("Customer with ID " + id + " not found");
        }
    }
    
    // AUTHENTICATION AND LOGIN
    
    /**
     * Find customer by email (for login)
     */
    public Optional<Customer> findCustomerByEmail(String email) {
        return customerRepository.findByEmail(email);
    }
    
    /**
     * Customer login simulation
     * BUSINESS LOGIC: Check if customer exists and is active
     */
    public Customer authenticateCustomer(String email) {
        Optional<Customer> customer = customerRepository.findByEmail(email);
        
        if (!customer.isPresent()) {
            throw new IllegalArgumentException("Customer not found");
        }
        
        if (!customer.get().getIsActive()) {
            throw new IllegalStateException("Customer account is deactivated");
        }
        
        if (!customer.get().isLicenseValid()) {
            throw new IllegalStateException("Driver's license is expired. Please renew before renting.");
        }
        
        return customer.get();
    }
    
    // BUSINESS LOGIC METHODS
    
    /**
     * Check if customer can rent a specific vehicle type
     * BUSINESS RULE: License type determines what vehicles can be rented
     */
    public boolean canCustomerRentVehicleType(Long customerId, String vehicleType) {
        Optional<Customer> customer = customerRepository.findById(customerId);
        if (!customer.isPresent()) {
            return false;
        }
        
        return customer.get().canRentVehicleType(vehicleType);
    }
    
    /**
     * Add loyalty points to customer
     * BUSINESS RULE: Loyalty program management
     */
    public void addLoyaltyPoints(Long customerId, int points) {
        Optional<Customer> customer = customerRepository.findById(customerId);
        if (customer.isPresent()) {
            customer.get().addLoyaltyPoints(points);
            customerRepository.save(customer.get());
        }
    }
    
    /**
     * Check if customer is eligible for discount
     * BUSINESS RULE: >100 loyalty points = discount eligibility
     */
    public boolean isEligibleForDiscount(Long customerId) {
        Optional<Customer> customer = customerRepository.findById(customerId);
        return customer.isPresent() && customer.get().isEligibleForDiscount();
    }
    
    /**
     * Calculate discount percentage for customer
     * BUSINESS LOGIC: Loyalty-based discount calculation
     */
    public double calculateDiscountPercentage(Long customerId) {
        Optional<Customer> customer = customerRepository.findById(customerId);
        if (customer.isPresent()) {
            int loyaltyPoints = customer.get().getLoyaltyPoints();
            if (loyaltyPoints >= 500) {
                return 0.15; // 15% discount for VIP customers
            } else if (loyaltyPoints >= 200) {
                return 0.10; // 10% discount for loyal customers
            } else if (loyaltyPoints >= 100) {
                return 0.05; // 5% discount for regular customers
            }
        }
        return 0.0; // No discount
    }
    
    /**
     * Deactivate customer account
     * BUSINESS RULE: Soft delete - keep data but prevent login/rental
     */
    public void deactivateCustomer(Long customerId) {
        Optional<Customer> customer = customerRepository.findById(customerId);
        if (customer.isPresent()) {
            customer.get().deactivateAccount();
            customerRepository.save(customer.get());
        }
    }
    
    /**
     * Reactivate customer account
     */
    public void reactivateCustomer(Long customerId) {
        Optional<Customer> customer = customerRepository.findById(customerId);
        if (customer.isPresent()) {
            customer.get().activateAccount();
            customerRepository.save(customer.get());
        }
    }
    
    // SEARCH AND FILTER METHODS
    
    /**
     * Search customers by name
     */
    public List<Customer> searchCustomersByName(String name) {
        return customerRepository.findByNameContaining(name);
    }
    
    /**
     * Get customers by license type
     */
    public List<Customer> getCustomersByLicenseType(LicenseType licenseType) {
        return customerRepository.findByLicenseType(licenseType);
    }
    
    /**
     * Get active customers only
     */
    public List<Customer> getActiveCustomers() {
        return customerRepository.findByIsActiveTrue();
    }
    
    /**
     * Get customers with expiring licenses
     * BUSINESS LOGIC: Find customers who need license renewal reminders
     */
    public List<Customer> getCustomersWithExpiringLicenses(int daysFromNow) {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.now().plusDays(daysFromNow);
        return customerRepository.findByLicenseExpiringBetween(startDate, endDate);
    }
    
    /**
     * Get customers with expired licenses
     */
    public List<Customer> getCustomersWithExpiredLicenses() {
        return customerRepository.findByLicenseExpiryDateBefore(LocalDate.now());
    }
    
    /**
     * Get top loyal customers
     */
    public List<Customer> getTopLoyalCustomers(int limit) {
        return customerRepository.findTopCustomersByLoyaltyPoints()
            .stream()
            .limit(limit)
            .collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * Get new customers from last X days
     */
    public List<Customer> getNewCustomers(int days) {
        LocalDate cutoffDate = LocalDate.now().minusDays(days);
        return customerRepository.findByRegistrationDateAfter(cutoffDate);
    }
    
    // VALIDATION METHODS
    
    /**
     * Validate customer registration data
     * BUSINESS RULES: Comprehensive data validation
     */
    private void validateCustomerRegistration(Customer customer) {
        // Basic info validation
        if (customer.getFirstName() == null || customer.getFirstName().trim().isEmpty()) {
            throw new IllegalArgumentException("First name is required");
        }
        
        if (customer.getLastName() == null || customer.getLastName().trim().isEmpty()) {
            throw new IllegalArgumentException("Last name is required");
        }
        
        // Email validation
        if (customer.getEmail() == null || customer.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }
        
        if (!EMAIL_PATTERN.matcher(customer.getEmail()).matches()) {
            throw new IllegalArgumentException("Invalid email format");
        }
        
        // Phone validation
        if (customer.getPhoneNumber() == null || customer.getPhoneNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number is required");
        }
        
        if (!PHONE_PATTERN.matcher(customer.getPhoneNumber()).matches()) {
            throw new IllegalArgumentException("Invalid phone number format");
        }
        
        // Date of birth validation
        if (customer.getDateOfBirth() == null) {
            throw new IllegalArgumentException("Date of birth is required");
        }
        
        if (customer.getAge() < 18) {
            throw new IllegalArgumentException("Customer must be at least 18 years old");
        }
        
        if (customer.getAge() > 100) {
            throw new IllegalArgumentException("Invalid date of birth");
        }
        
        // License validation
        if (customer.getLicenseNumber() == null || customer.getLicenseNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("License number is required");
        }
        
        if (customer.getLicenseType() == null) {
            throw new IllegalArgumentException("License type is required");
        }
        
        if (customer.getLicenseExpiryDate() == null) {
            throw new IllegalArgumentException("License expiry date is required");
        }
        
        if (customer.getLicenseExpiryDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Driver's license is expired");
        }
        
        // Address validation
        if (customer.getAddress() == null || customer.getAddress().trim().isEmpty()) {
            throw new IllegalArgumentException("Address is required");
        }
        
        if (customer.getCity() == null || customer.getCity().trim().isEmpty()) {
            throw new IllegalArgumentException("City is required");
        }
    }
    
    /**
     * Validate customer update data
     */
    private void validateCustomerUpdate(Customer customer) {
        validateCustomerRegistration(customer); // Use same validation rules
    }
}