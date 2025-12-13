package com.kaabuydev.kaabuy.Controllers;

import com.kaabuydev.kaabuy.DTO.Authentication.StaffResponse;
import com.kaabuydev.kaabuy.DTO.Staff.StaffRequest;
import com.kaabuydev.kaabuy.Exceptions.ResourceNotFoundException;
import com.kaabuydev.kaabuy.Services.StaffService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/staff")
@CrossOrigin(origins = "*")
@PreAuthorize("hasAuthority('ROLE_owner')")
public class StaffController {

    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    // Create new staff
    @PostMapping
    public ResponseEntity<?> createStaff(@Valid @RequestBody StaffRequest request) {
        try {
            StaffResponse response = staffService.createStaff(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            return buildErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // Get all staff
    @GetMapping
    public ResponseEntity<List<StaffResponse>> getAllStaff() {
        List<StaffResponse> staff = staffService.getAllStaff();
        return ResponseEntity.ok(staff);
    }

    // Get staff by ID
    @GetMapping("/{staffId}")
    public ResponseEntity<?> getStaffById(@PathVariable Integer staffId) {
        try {
            StaffResponse response = staffService.getStaffById(staffId);
            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            return buildErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    // Update staff
    @PutMapping("/{staffId}")
    public ResponseEntity<?> updateStaff(@PathVariable Integer staffId, @Valid @RequestBody StaffRequest request) {
        try {
            StaffResponse response = staffService.updateStaff(staffId, request);
            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            return buildErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
        } catch (RuntimeException e) {
            return buildErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    // Delete staff
    @DeleteMapping("/{staffId}")
    public ResponseEntity<?> deleteStaff(@PathVariable Integer staffId) {
        try {
            staffService.deleteStaff(staffId);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Staff deleted successfully");
            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            return buildErrorResponse(e.getMessage(), HttpStatus.NOT_FOUND);
        }
    }

    // Helper method to build error response
    private ResponseEntity<Map<String, String>> buildErrorResponse(String message, HttpStatus status) {
        Map<String, String> error = new HashMap<>();
        error.put("error", message);
        return ResponseEntity.status(status).body(error);
    }
}
