package com.cobra.server.controller;

import com.cobra.server.dto.request.DeviceCheckRequest;
import com.cobra.server.dto.response.DeviceCheckResponse;
import com.cobra.server.service.DeviceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/device")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;

    @PostMapping("/check")
    public ResponseEntity<DeviceCheckResponse> checkDevice(@Valid @RequestBody DeviceCheckRequest request) {
        return ResponseEntity.ok(deviceService.checkDevice(request));
    }

    @PostMapping("/register")
    public ResponseEntity<DeviceCheckResponse> registerDevice(@Valid @RequestBody DeviceCheckRequest request) {
        return ResponseEntity.ok(deviceService.checkDevice(request));
    }
}
