package com.cobra.server.controller;

import com.cobra.server.dto.request.*;
import com.cobra.server.dto.response.AdminDeviceResponse;
import com.cobra.server.dto.response.SourceResponse;
import com.cobra.server.dto.response.UserProfileResponse;
import com.cobra.server.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    // ---- Devices ----

    @GetMapping("/devices")
    public ResponseEntity<Page<AdminDeviceResponse>> getDevices(
            @RequestParam(defaultValue = "all") String status,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(adminService.getDevices(status, pageable));
    }

    @GetMapping("/devices/{id}")
    public ResponseEntity<AdminDeviceResponse> getDevice(@PathVariable UUID id) {
        return ResponseEntity.ok(adminService.getDevice(id));
    }

    @PutMapping("/devices/{id}")
    public ResponseEntity<AdminDeviceResponse> updateDevice(
            @PathVariable UUID id,
            @RequestBody AdminDeviceUpdateRequest request) {
        return ResponseEntity.ok(adminService.updateDevice(id, request));
    }

    @PostMapping("/devices/{id}/authorize")
    public ResponseEntity<AdminDeviceResponse> authorizeDevice(
            @PathVariable UUID id,
            @RequestBody(required = false) AuthorizeDeviceRequest request) {
        return ResponseEntity.ok(adminService.authorizeDevice(id, request));
    }

    @PostMapping("/devices/{id}/revoke")
    public ResponseEntity<AdminDeviceResponse> revokeDevice(@PathVariable UUID id) {
        return ResponseEntity.ok(adminService.revokeDevice(id));
    }

    // ---- Users ----

    @GetMapping("/users")
    public ResponseEntity<Page<UserProfileResponse>> getUsers(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(adminService.getUsers(pageable));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserProfileResponse> getUser(@PathVariable UUID id) {
        return ResponseEntity.ok(adminService.getUser(id));
    }

    @PostMapping("/users")
    public ResponseEntity<UserProfileResponse> createUser(@Valid @RequestBody AdminUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createUser(request));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<UserProfileResponse> updateUser(
            @PathVariable UUID id,
            @RequestBody AdminUserRequest request) {
        return ResponseEntity.ok(adminService.updateUser(id, request));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        adminService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    // ---- Sources ----

    @GetMapping("/sources")
    public ResponseEntity<Page<SourceResponse>> getSources(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(adminService.getSources(pageable));
    }

    @PostMapping("/sources")
    public ResponseEntity<SourceResponse> createSource(@Valid @RequestBody AdminSourceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createAdminSource(request));
    }

    @PutMapping("/sources/{id}")
    public ResponseEntity<SourceResponse> updateSource(
            @PathVariable UUID id,
            @Valid @RequestBody AdminSourceRequest request) {
        return ResponseEntity.ok(adminService.updateAdminSource(id, request));
    }

    @DeleteMapping("/sources/{id}")
    public ResponseEntity<Void> deleteSource(@PathVariable UUID id) {
        adminService.deleteAdminSource(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/sources/{id}/assign")
    public ResponseEntity<Void> assignSource(
            @PathVariable UUID id,
            @Valid @RequestBody AssignSourceRequest request) {
        adminService.assignSourceToDevices(id, request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/sources/{id}/global")
    public ResponseEntity<Void> makeGlobal(@PathVariable UUID id) {
        adminService.makeSourceGlobal(id);
        return ResponseEntity.noContent().build();
    }
}
