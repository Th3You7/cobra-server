package com.cobra.server.service;

import com.cobra.server.dto.request.DeviceCheckRequest;
import com.cobra.server.dto.response.DeviceCheckResponse;
import com.cobra.server.entity.Device;
import com.cobra.server.repository.DeviceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class DeviceService {

    private final DeviceRepository deviceRepository;

    @Value("${cobra.device.trial-duration-days:7}")
    private int trialDurationDays;

    @Transactional
    public DeviceCheckResponse checkDevice(DeviceCheckRequest request) {
        return deviceRepository.findByDeviceKey(request.getDeviceKey())
                .map(device -> updateAndRespond(device, request))
                .orElseGet(() -> createTrialDevice(request));
    }

    private DeviceCheckResponse createTrialDevice(DeviceCheckRequest request) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(trialDurationDays, ChronoUnit.DAYS);

        Device device = Device.builder()
                .deviceKey(request.getDeviceKey())
                .macAddress(request.getMacAddress())
                .osName(request.getOsName())
                .osVersion(request.getOsVersion())
                .deviceModel(request.getDeviceModel())
                .manufacturer(request.getManufacturer())
                .brand(request.getBrand())
                .appVersion(request.getAppVersion())
                .ipAddress(request.getIpAddress())
                .physicalDevice(request.getPhysicalDevice())
                .authorized(true)
                .trial(true)
                .authorizedAt(now)
                .expiresAt(expiresAt)
                .firstSeenAt(now)
                .lastSeenAt(now)
                .build();

        deviceRepository.save(device);

        return DeviceCheckResponse.builder()
                .authorized(true)
                .trial(true)
                .expiresAt(expiresAt)
                .message("Trial access granted for " + trialDurationDays + " days")
                .build();
    }

    private DeviceCheckResponse updateAndRespond(Device device, DeviceCheckRequest request) {
        Instant now = Instant.now();
        device.setLastSeenAt(now);
        if (request.getIpAddress() != null) device.setIpAddress(request.getIpAddress());
        if (request.getAppVersion() != null) device.setAppVersion(request.getAppVersion());
        deviceRepository.save(device);

        boolean isAuthorized = device.isAuthorized() &&
                (device.getExpiresAt() == null || device.getExpiresAt().isAfter(now));

        String message = null;
        if (!device.isAuthorized()) {
            message = "Device is not authorized";
        } else if (device.getExpiresAt() != null && !device.getExpiresAt().isAfter(now)) {
            message = "Device authorization has expired";
        }

        return DeviceCheckResponse.builder()
                .authorized(isAuthorized)
                .trial(device.isTrial())
                .expiresAt(device.getExpiresAt())
                .message(message)
                .build();
    }
}
