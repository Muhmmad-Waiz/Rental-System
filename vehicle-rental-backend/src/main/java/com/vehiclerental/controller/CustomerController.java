package com.vehiclerental.controller;

import com.vehiclerental.model.Customer;
import com.vehiclerental.model.LicenseType;
import com.vehiclerental.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * CONTROLLER LAYER: REST API endpoints for Customer operations
 * 
 * WHY THIS IS IMPORTANT:
 * - Handles customer registration, login, profile management
 * - Customer search and filtering for admin
 * - Loyalty program management
 * - Customer eligibility checks for vehicle rentals
 */
@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "http://localhost:3000")
public class CustomerController {
    
    private final CustomerService customerService;
    
    @Autowired
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }
    
    // BASIC CRUD ENDPOINTS
    
    /**
     * GET /api/customers - Get all customers (Admin only)
     * Frontend: axios.get('http://localhost:8080/api/customers')
     */
    @GetMapping
    public ResponseEntity<List<Customer>> getAllCustomers() {
        try {
            List<Customer> customers = customerService.getAllCustomers();
            return ResponseEntity.ok(customers);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * GET /api/customers/{id} - Get customer by ID
     * Frontend: axios.get('http://localhost:8080/api/customers/1')
     */
    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomerById(@PathVariable Long id) {
        try {
            Optional<Customer> customer = customerService.getCustomerById(id);
            if (customer.isPresent()) {
                return ResponseEntity.ok(customer.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * POST /api/customers/register - Register new customer
     * Frontend: axios.post('http://localhost:8080/api/customers/register', customerData)
     * This is the customer registration form!
     */
    @PostMapping("/register")
    public ResponseEntity<?> registerCustomer(@RequestBody Customer customer) {
        try {
            Customer savedCustomer = customerService.registerCustomer(customer);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedCustomer);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to register customer"));
        }
    }
    
    /**
     * PUT /api/customers/{id} - Update customer profile
     * Frontend: axios.put('http://localhost:8080/api/customers/1', updatedData)
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCustomer(@PathVariable Long id, @RequestBody Customer customer) {
        try {
            customer.setId(id);
            Customer updatedCustomer = customerService.updateCustomer(customer);
            return ResponseEntity.ok(updatedCustomer);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to update customer"));
        }
    }
    
    /**
     * DELETE /api/customers/{id} - Delete customer (Admin only)
     * Frontend: axios.delete('http://localhost:8080/api/customers/1')
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCustomer(@PathVariable Long id) {
        try {
            customerService.deleteCustomer(id);
            return ResponseEntity.ok(new SuccessResponse("Customer deleted successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to delete customer"));
        }
    }
    
    // AUTHENTICATION ENDPOINTS
    
    /**
     * POST /api/customers/login - Customer login
     * Frontend: axios.post('http://localhost:8080/api/customers/login', {email: 'user@example.com'})
     * Simplified login - in real app, you'd use password authentication
     */
    @PostMapping("/login")
    public ResponseEntity<?> loginCustomer(@RequestBody LoginRequest loginRequest) {
        try {
            Customer customer = customerService.authenticateCustomer(loginRequest.getEmail());
            LoginResponse response = new LoginResponse(customer, "Login successful");
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse("Invalid email"));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Login failed"));
        }
    }
    
    /**
     * GET /api/customers/email/{email} - Find customer by email
     * Frontend: axios.get('http://localhost:8080/api/customers/email/user@example.com')
     * Used for email validation during registration
     */
    @GetMapping("/email/{email}")
    public ResponseEntity<?> getCustomerByEmail(@PathVariable String email) {
        try {
            Optional<Customer> customer = customerService.findCustomerByEmail(email);
            if (customer.isPresent()) {
                return ResponseEntity.ok(customer.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to find customer"));
        }
    }
    
    // BUSINESS LOGIC ENDPOINTS
    
    /**
     * GET /api/customers/{id}/can-rent/{vehicleType} - Check if customer can rent vehicle type
     * Frontend: axios.get('http://localhost:8080/api/customers/1/can-rent/truck')
     * Used before showing rental options
     */
    @GetMapping("/{id}/can-rent/{vehicleType}")
    public ResponseEntity<?> canCustomerRentVehicleType(@PathVariable Long id, @PathVariable String vehicleType) {
        try {
            boolean canRent = customerService.canCustomerRentVehicleType(id, vehicleType.toUpperCase());
            EligibilityResponse response = new EligibilityResponse(canRent, vehicleType);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to check eligibility"));
        }
    }
    
    /**
     * GET /api/customers/{id}/discount - Get customer's discount percentage
     * Frontend: axios.get('http://localhost:8080/api/customers/1/discount')
     * Used to show discount on booking page
     */
    @GetMapping("/{id}/discount")
    public ResponseEntity<?> getCustomerDiscount(@PathVariable Long id) {
        try {
            double discountPercentage = customerService.calculateDiscountPercentage(id);
            boolean isEligible = customerService.isEligibleForDiscount(id);
            
            DiscountResponse response = new DiscountResponse(discountPercentage, isEligible);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to calculate discount"));
        }
    }
    
    /**
     * POST /api/customers/{id}/loyalty-points - Add loyalty points
     * Frontend: axios.post('http://localhost:8080/api/customers/1/loyalty-points', {points: 50})
     * Used after rental completion
     */
    @PostMapping("/{id}/loyalty-points")
    public ResponseEntity<?> addLoyaltyPoints(@PathVariable Long id, @RequestBody LoyaltyPointsRequest request) {
        try {
            customerService.addLoyaltyPoints(id, request.getPoints());
            return ResponseEntity.ok(new SuccessResponse("Loyalty points added successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to add loyalty points"));
        }
    }
    
    // SEARCH AND FILTER ENDPOINTS
    
    /**
     * GET /api/customers/search - Search customers by name (Admin only)
     * Frontend: axios.get('http://localhost:8080/api/customers/search?name=John')
     */
    @GetMapping("/search")
    public ResponseEntity<List<Customer>> searchCustomers(@RequestParam String name) {
        try {
            List<Customer> customers = customerService.searchCustomersByName(name);
            return ResponseEntity.ok(customers);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * GET /api/customers/license-type/{licenseType} - Get customers by license type (Admin)
     * Frontend: axios.get('http://localhost:8080/api/customers/license-type/COMMERCIAL')
     */
    @GetMapping("/license-type/{licenseType}")
    public ResponseEntity<List<Customer>> getCustomersByLicenseType(@PathVariable LicenseType licenseType) {
        try {
            List<Customer> customers = customerService.getCustomersByLicenseType(licenseType);
            return ResponseEntity.ok(customers);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * GET /api/customers/active - Get active customers only (Admin)
     * Frontend: axios.get('http://localhost:8080/api/customers/active')
     */
    @GetMapping("/active")
    public ResponseEntity<List<Customer>> getActiveCustomers() {
        try {
            List<Customer> customers = customerService.getActiveCustomers();
            return ResponseEntity.ok(customers);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * GET /api/customers/expiring-licenses - Get customers with expiring licenses (Admin)
     * Frontend: axios.get('http://localhost:8080/api/customers/expiring-licenses?days=30')
     * Used to send renewal reminders
     */
    @GetMapping("/expiring-licenses")
    public ResponseEntity<List<Customer>> getCustomersWithExpiringLicenses(
            @RequestParam(defaultValue = "30") int days) {
        try {
            List<Customer> customers = customerService.getCustomersWithExpiringLicenses(days);
            return ResponseEntity.ok(customers);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * GET /api/customers/top-loyal - Get top loyal customers (Admin)
     * Frontend: axios.get('http://localhost:8080/api/customers/top-loyal?limit=10')
     * Used for VIP customer reports
     */
    @GetMapping("/top-loyal")
    public ResponseEntity<List<Customer>> getTopLoyalCustomers(@RequestParam(defaultValue = "10") int limit) {
        try {
            List<Customer> customers = customerService.getTopLoyalCustomers(limit);
            return ResponseEntity.ok(customers);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * GET /api/customers/new - Get new customers from last X days (Admin)
     * Frontend: axios.get('http://localhost:8080/api/customers/new?days=7')
     * Used for growth tracking
     */
    @GetMapping("/new")
    public ResponseEntity<List<Customer>> getNewCustomers(@RequestParam(defaultValue = "7") int days) {
        try {
            List<Customer> customers = customerService.getNewCustomers(days);
            return ResponseEntity.ok(customers);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // ACCOUNT MANAGEMENT ENDPOINTS
    
    /**
     * PUT /api/customers/{id}/deactivate - Deactivate customer account (Admin)
     * Frontend: axios.put('http://localhost:8080/api/customers/1/deactivate')
     */
    @PutMapping("/{id}/deactivate")
    public ResponseEntity<?> deactivateCustomer(@PathVariable Long id) {
        try {
            customerService.deactivateCustomer(id);
            return ResponseEntity.ok(new SuccessResponse("Customer account deactivated"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to deactivate customer"));
        }
    }
    
    /**
     * PUT /api/customers/{id}/reactivate - Reactivate customer account (Admin)
     * Frontend: axios.put('http://localhost:8080/api/customers/1/reactivate')
     */
    @PutMapping("/{id}/reactivate")
    public ResponseEntity<?> reactivateCustomer(@PathVariable Long id) {
        try {
            customerService.reactivateCustomer(id);
            return ResponseEntity.ok(new SuccessResponse("Customer account reactivated"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Failed to reactivate customer"));
        }
    }
    
    // REQUEST/RESPONSE CLASSES
    
    public static class LoginRequest {
        private String email;
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }
    
    public static class LoginResponse {
        private Customer customer;
        private String message;
        private long timestamp;
        
        public LoginResponse(Customer customer, String message) {
            this.customer = customer;
            this.message = message;
            this.timestamp = System.currentTimeMillis();
        }
        
        public Customer getCustomer() { return customer; }
        public String getMessage() { return message; }
        public long getTimestamp() { return timestamp; }
    }
    
    public static class EligibilityResponse {
        private boolean canRent;
        private String vehicleType;
        private String message;
        
        public EligibilityResponse(boolean canRent, String vehicleType) {
            this.canRent = canRent;
            this.vehicleType = vehicleType;
            this.message = canRent ? "Customer can rent " + vehicleType : "Customer cannot rent " + vehicleType;
        }
        
        public boolean isCanRent() { return canRent; }
        public String getVehicleType() { return vehicleType; }
        public String getMessage() { return message; }
    }
    
    public static class DiscountResponse {
        private double discountPercentage;
        private boolean isEligible;
        private String message;
        
        public DiscountResponse(double discountPercentage, boolean isEligible) {
            this.discountPercentage = discountPercentage;
            this.isEligible = isEligible;
            if (isEligible) {
                this.message = String.format("Customer eligible for %.0f%% discount", discountPercentage * 100);
            } else {
                this.message = "Customer not eligible for discount";
            }
        }
        
        public double getDiscountPercentage() { return discountPercentage; }
        public boolean isEligible() { return isEligible; }
        public String getMessage() { return message; }
    }
    
    public static class LoyaltyPointsRequest {
        private int points;
        
        public int getPoints() { return points; }
        public void setPoints(int points) { this.points = points; }
    }
    
    public static class ErrorResponse {
        private String error;
        private long timestamp;
        
        public ErrorResponse(String error) {
            this.error = error;
            this.timestamp = System.currentTimeMillis();
        }
        
        public String getError() { return error; }
        public long getTimestamp() { return timestamp; }
    }
    
    public static class SuccessResponse {
        private String message;
        private long timestamp;
        
        public SuccessResponse(String message) {
            this.message = message;
            this.timestamp = System.currentTimeMillis();
        }
        
        public String getMessage() { return message; }
        public long getTimestamp() { return timestamp; }
    }
}