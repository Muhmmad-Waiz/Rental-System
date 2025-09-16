package com.vehiclerental.controller;

import com.vehiclerental.model.Customer;
import com.vehiclerental.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:3000")
public class AdminController {
    
    @Autowired
    private AdminService adminService;
    
    @GetMapping("/users/admins")
    public ResponseEntity<List<Customer>> getAllAdmins() {
        List<Customer> admins = adminService.getAllAdmins();
        return ResponseEntity.ok(admins);
    }
    
    @GetMapping("/users/{id}/is-admin")
    public ResponseEntity<Boolean> isUserAdmin(@PathVariable Long id) {
        boolean isAdmin = adminService.isUserAdmin(id);
        return ResponseEntity.ok(isAdmin);
    }
    
    @PutMapping("/users/{id}/admin-status")
    public ResponseEntity<?> setAdminStatus(@PathVariable Long id, @RequestParam Boolean isAdmin) {
        boolean success = adminService.toggleAdminStatus(id, isAdmin);
        if (success) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}