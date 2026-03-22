package com.cobra.server.service;

import com.cobra.server.dto.request.*;
import com.cobra.server.dto.response.AdminDeviceResponse;
import com.cobra.server.dto.response.SourceResponse;
import com.cobra.server.dto.response.UserProfileResponse;
import com.cobra.server.entity.*;
import com.cobra.server.exception.DuplicateEntryException;
import com.cobra.server.exception.ResourceNotFoundException;
import com.cobra.server.repository.*;
import com.cobra.server.util.AesEncryptionUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final DeviceRepository deviceRepository;
    private final UserRepository userRepository;
    private final UserPreferencesRepository userPreferencesRepository;
    private final SourceRepository sourceRepository;
    private final DeviceSourceRepository deviceSourceRepository;
    private final PasswordEncoder passwordEncoder;
    private final AesEncryptionUtil aesEncryptionUtil;
    private final UserService userService;
    private final SourceService sourceService;

    // ---- Devices ----

    public Page<AdminDeviceResponse> getDevices(String status, Pageable pageable) {
        return deviceRepository.findAllByStatus(status, Instant.now(), pageable)
                .map(this::toDeviceResponse);
    }

    public AdminDeviceResponse getDevice(UUID id) {
        return toDeviceResponse(findDevice(id));
    }

    @Transactional
    public AdminDeviceResponse updateDevice(UUID id, AdminDeviceUpdateRequest request) {
        Device device = findDevice(id);

        if (request.getAuthorized() != null) device.setAuthorized(request.getAuthorized());
        if (request.getExpiresAt() != null) device.setExpiresAt(request.getExpiresAt());
        if (request.getAuthorizationNote() != null) device.setAuthorizationNote(request.getAuthorizationNote());
        if (request.getUserId() != null) {
            User user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User", request.getUserId()));
            device.setUser(user);
        }

        return toDeviceResponse(deviceRepository.save(device));
    }

    @Transactional
    public AdminDeviceResponse authorizeDevice(UUID id, AuthorizeDeviceRequest request) {
        Device device = findDevice(id);
        device.setAuthorized(true);
        device.setAuthorizedAt(Instant.now());
        device.setExpiresAt(request != null ? request.getExpiresAt() : null);
        device.setTrial(false);
        return toDeviceResponse(deviceRepository.save(device));
    }

    @Transactional
    public AdminDeviceResponse revokeDevice(UUID id) {
        Device device = findDevice(id);
        device.setAuthorized(false);
        device.setAuthorizedAt(null);
        return toDeviceResponse(deviceRepository.save(device));
    }

    // ---- Users ----

    public Page<UserProfileResponse> getUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(userService::toProfileResponse);
    }

    public UserProfileResponse getUser(UUID id) {
        return userService.toProfileResponse(findUser(id));
    }

    @Transactional
    public UserProfileResponse createUser(AdminUserRequest request) {
        if (request.getUsername() != null && userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateEntryException("Username already taken");
        }
        if (request.getEmail() != null && userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEntryException("Email already registered");
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(request.getPassword() != null ? passwordEncoder.encode(request.getPassword()) : null)
                .fullName(request.getFullName())
                .admin(Boolean.TRUE.equals(request.getAdmin()))
                .active(request.getActive() == null || request.getActive())
                .build();
        user = userRepository.save(user);

        UserPreferences prefs = UserPreferences.builder().user(user).build();
        userPreferencesRepository.save(prefs);

        return userService.toProfileResponse(user);
    }

    @Transactional
    public UserProfileResponse updateUser(UUID id, AdminUserRequest request) {
        User user = findUser(id);

        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new DuplicateEntryException("Email already in use");
            }
            user.setEmail(request.getEmail());
        }
        if (request.getFullName() != null) user.setFullName(request.getFullName());
        if (request.getPassword() != null) user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        if (request.getAdmin() != null) user.setAdmin(request.getAdmin());
        if (request.getActive() != null) user.setActive(request.getActive());

        return userService.toProfileResponse(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(UUID id) {
        userRepository.delete(findUser(id));
    }

    // ---- Sources ----

    public Page<SourceResponse> getSources(Pageable pageable) {
        return sourceRepository.findAll(pageable)
                .map(s -> sourceService.toResponse(s, null, true));
    }

    @Transactional
    public SourceResponse createAdminSource(AdminSourceRequest request) {
        Source source = Source.builder()
                .type(request.getType())
                .name(request.getName())
                .url(request.getUrl())
                .username(request.getUsername())
                .password(encryptPassword(request.getType(), request.getPassword()))
                .scope("admin")
                .global(Boolean.TRUE.equals(request.getGlobal()))
                .build();
        return sourceService.toResponse(sourceRepository.save(source), null, true);
    }

    @Transactional
    public SourceResponse updateAdminSource(UUID id, AdminSourceRequest request) {
        Source source = sourceService.findSource(id);

        source.setType(request.getType());
        source.setName(request.getName());
        source.setUrl(request.getUrl());
        source.setUsername(request.getUsername());
        source.setPassword(encryptPassword(request.getType(), request.getPassword()));
        if (request.getGlobal() != null) source.setGlobal(request.getGlobal());

        return sourceService.toResponse(sourceRepository.save(source), null, true);
    }

    @Transactional
    public void deleteAdminSource(UUID id) {
        sourceRepository.delete(sourceService.findSource(id));
    }

    @Transactional
    public void assignSourceToDevices(UUID sourceId, AssignSourceRequest request) {
        Source source = sourceService.findSource(sourceId);

        for (UUID deviceId : request.getDeviceIds()) {
            deviceRepository.findById(deviceId).ifPresent(device -> {
                if (!deviceSourceRepository.existsByDeviceAndSource(device, source)) {
                    DeviceSource ds = DeviceSource.builder()
                            .device(device)
                            .source(source)
                            .build();
                    deviceSourceRepository.save(ds);
                }
            });
        }
    }

    @Transactional
    public void makeSourceGlobal(UUID sourceId) {
        Source source = sourceService.findSource(sourceId);
        source.setGlobal(true);
        sourceRepository.save(source);

        // Assign to all existing devices that don't have it
        List<Device> allDevices = deviceRepository.findAll();
        for (Device device : allDevices) {
            if (!deviceSourceRepository.existsByDeviceAndSource(device, source)) {
                DeviceSource ds = DeviceSource.builder()
                        .device(device)
                        .source(source)
                        .build();
                deviceSourceRepository.save(ds);
            }
        }
    }

    private Device findDevice(UUID id) {
        return deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Device", id));
    }

    private User findUser(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    private String encryptPassword(String type, String password) {
        if ("xtream".equals(type) && password != null) {
            return aesEncryptionUtil.encrypt(password);
        }
        return null;
    }

    private AdminDeviceResponse toDeviceResponse(Device d) {
        return AdminDeviceResponse.builder()
                .id(d.getId())
                .deviceKey(d.getDeviceKey())
                .macAddress(d.getMacAddress())
                .osName(d.getOsName())
                .osVersion(d.getOsVersion())
                .deviceModel(d.getDeviceModel())
                .manufacturer(d.getManufacturer())
                .brand(d.getBrand())
                .appVersion(d.getAppVersion())
                .ipAddress(d.getIpAddress())
                .physicalDevice(d.getPhysicalDevice())
                .authorized(d.isAuthorized())
                .authorizedAt(d.getAuthorizedAt())
                .expiresAt(d.getExpiresAt())
                .trial(d.isTrial())
                .authorizationNote(d.getAuthorizationNote())
                .userId(d.getUser() != null ? d.getUser().getId() : null)
                .firstSeenAt(d.getFirstSeenAt())
                .lastSeenAt(d.getLastSeenAt())
                .createdAt(d.getCreatedAt())
                .build();
    }
}
