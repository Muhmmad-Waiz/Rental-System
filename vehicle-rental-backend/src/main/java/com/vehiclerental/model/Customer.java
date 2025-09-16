package com.vehiclerental.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "customers")
public class Customer {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String firstName;
    
    @Column(nullable = false)
    private String lastName;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(nullable = false)
    private String phoneNumber;
    
    @Column(nullable = false)
    private LocalDate dateOfBirth;
    
    @Column(nullable = false, unique = true)
    private String licenseNumber;
    
    @Enumerated(EnumType.STRING)
    private LicenseType licenseType;
    
    private LocalDate licenseExpiryDate;
    
    // Address details
    private String address;
    private String city;
    private String state;
    private String zipCode;
    private String country;
    
    // Account details
    private LocalDate registrationDate;
    private Boolean isActive;
    private Integer loyaltyPoints;
    
    // ADMIN FIELD - ADD THIS
    @Column(name = "is_admin", nullable = false)
    private Boolean isAdmin = false;
    
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Rental> rentals;
    
    public Customer() {
        this.registrationDate = LocalDate.now();
        this.isActive = true;
        this.loyaltyPoints = 0;
        this.isAdmin = false; // Ensure default is false
    }
    
    public Customer(String firstName, String lastName, String email, String phoneNumber,
                   LocalDate dateOfBirth, String licenseNumber, LicenseType licenseType,
                   LocalDate licenseExpiryDate, String address, String city, String state,
                   String zipCode, String country) {
        this();
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.dateOfBirth = dateOfBirth;
        this.licenseNumber = licenseNumber;
        this.licenseType = licenseType;
        this.licenseExpiryDate = licenseExpiryDate;
        this.address = address;
        this.city = city;
        this.state = state;
        this.zipCode = zipCode;
        this.country = country;
    }
    
    // Business methods
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    public int getAge() {
        return LocalDate.now().getYear() - dateOfBirth.getYear();
    }
    
    public boolean isLicenseValid() {
        return licenseExpiryDate != null && licenseExpiryDate.isAfter(LocalDate.now());
    }
    
    public boolean isEligibleForDiscount() {
        return loyaltyPoints > 100;
    }
    
    public boolean canRentVehicleType(String vehicleType) {
        switch (licenseType) {
            case MOTORCYCLE:
                return "BIKE".equals(vehicleType);
            case REGULAR:
                return "CAR".equals(vehicleType) || "BIKE".equals(vehicleType);
            case COMMERCIAL:
                return true;
            default:
                return false;
        }
    }
    
    public void addLoyaltyPoints(int points) {
        this.loyaltyPoints += points;
    }
    
    public void deactivateAccount() {
        this.isActive = false;
    }
    
    public void activateAccount() {
        this.isActive = true;
    }
    
    // ADMIN METHODS - ADD THESE
    public boolean isAdmin() {
        return Boolean.TRUE.equals(isAdmin);
    }
    
    public void promoteToAdmin() {
        this.isAdmin = true;
    }
    
    public void demoteFromAdmin() {
        this.isAdmin = false;
    }
    
    // Getters and setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }
    
    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }
    
    public String getLicenseNumber() {
        return licenseNumber;
    }
    
    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }
    
    public LicenseType getLicenseType() {
        return licenseType;
    }
    
    public void setLicenseType(LicenseType licenseType) {
        this.licenseType = licenseType;
    }
    
    public LocalDate getLicenseExpiryDate() {
        return licenseExpiryDate;
    }
    
    public void setLicenseExpiryDate(LocalDate licenseExpiryDate) {
        this.licenseExpiryDate = licenseExpiryDate;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getCity() {
        return city;
    }
    
    public void setCity(String city) {
        this.city = city;
    }
    
    public String getState() {
        return state;
    }
    
    public void setState(String state) {
        this.state = state;
    }
    
    public String getZipCode() {
        return zipCode;
    }
    
    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }
    
    public String getCountry() {
        return country;
    }
    
    public void setCountry(String country) {
        this.country = country;
    }
    
    public LocalDate getRegistrationDate() {
        return registrationDate;
    }
    
    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public Integer getLoyaltyPoints() {
        return loyaltyPoints;
    }
    
    public void setLoyaltyPoints(Integer loyaltyPoints) {
        this.loyaltyPoints = loyaltyPoints;
    }
    
    // ADMIN GETTER/SETTER - ADD THESE
    public Boolean getIsAdmin() {
        return isAdmin;
    }
    
    public void setIsAdmin(Boolean isAdmin) {
        this.isAdmin = isAdmin != null ? isAdmin : false;
    }
    
    public List<Rental> getRentals() {
        return rentals;
    }
    
    public void setRentals(List<Rental> rentals) {
        this.rentals = rentals;
    }
    
    @Override
    public String toString() {
        return String.format("Customer{id=%d, name='%s %s', email='%s', admin=%s}", 
            id, firstName, lastName, email, isAdmin);
    }
    
}