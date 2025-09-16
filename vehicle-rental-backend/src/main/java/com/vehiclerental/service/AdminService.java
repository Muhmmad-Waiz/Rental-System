package com.vehiclerental.service;

import com.vehiclerental.model.Customer;
import com.vehiclerental.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AdminService {
    
    @Autowired
    private CustomerRepository customerRepository;
    
    public List<Customer> getAllAdmins() {
        return customerRepository.findByIsAdminTrue();
    }
    
    public boolean toggleAdminStatus(Long customerId, boolean isAdmin) {
        Optional<Customer> customer = customerRepository.findById(customerId);
        if (customer.isPresent()) {
            customer.get().setIsAdmin(isAdmin);
            customerRepository.save(customer.get());
            return true;
        }
        return false;
    }
    
    public boolean isUserAdmin(Long customerId) {
        Optional<Customer> customer = customerRepository.findById(customerId);
        return customer.isPresent() && Boolean.TRUE.equals(customer.get().getIsAdmin());
    }
}