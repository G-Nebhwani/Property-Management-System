package com.pms.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pms.dto.ApiResponse;
import com.pms.dto.DashboardDTO;
import com.pms.dto.PropertyDTO;
import com.pms.dto.UserDTO;
import com.pms.enums.PropertyStatus;
import com.pms.service.AdminService;
import com.pms.service.impl.PropertyServiceImpl;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final PropertyServiceImpl propertyService;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardDTO>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getDashboard()));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<ApiResponse.PagedResponse<UserDTO>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                adminService.getAllUsers(PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    @PatchMapping("/users/{id}/toggle-status")
    public ResponseEntity<ApiResponse<UserDTO>> toggleUserStatus(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(adminService.toggleUserStatus(id), "User status updated"));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success(null, "User deleted"));
    }

    // ── FIXED: now accepts optional status filter and shows ALL statuses ──
    @GetMapping("/properties")
    public ResponseEntity<ApiResponse<ApiResponse.PagedResponse<PropertyDTO>>> getAdminProperties(
            @RequestParam(required = false) PropertyStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                propertyService.getAllPropertiesForAdmin(status, page, size)));
    }

    @PatchMapping("/properties/{id}/approve")
    public ResponseEntity<ApiResponse<PropertyDTO>> approveProperty(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(propertyService.approveProperty(id), "Property approved"));
    }

    @PatchMapping("/properties/{id}/reject")
    public ResponseEntity<ApiResponse<PropertyDTO>> rejectProperty(
            @PathVariable Long id,
            @RequestParam String reason) {
        return ResponseEntity.ok(ApiResponse.success(propertyService.rejectProperty(id, reason), "Property rejected"));
    }
}
