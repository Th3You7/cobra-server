package com.cobra.server.service;

import com.cobra.server.dto.request.SourceRequest;
import com.cobra.server.dto.response.SourceResponse;
import com.cobra.server.entity.Device;
import com.cobra.server.entity.DeviceSource;
import com.cobra.server.entity.Source;
import com.cobra.server.entity.User;
import com.cobra.server.exception.ForbiddenException;
import com.cobra.server.exception.ResourceNotFoundException;
import com.cobra.server.repository.DeviceRepository;
import com.cobra.server.repository.DeviceSourceRepository;
import com.cobra.server.repository.SourceRepository;
import com.cobra.server.repository.UserRepository;
import com.cobra.server.util.AesEncryptionUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SourceService {

    private final SourceRepository sourceRepository;
    private final UserRepository userRepository;
    private final DeviceRepository deviceRepository;
    private final DeviceSourceRepository deviceSourceRepository;
    private final AesEncryptionUtil aesEncryptionUtil;

    public List<SourceResponse> getSources(UUID userId, String deviceKey) {
        List<Source> result = new ArrayList<>();

        // 1. Global admin sources
        result.addAll(sourceRepository.findByGlobalTrue());

        // 2. Device-specific sources
        if (deviceKey != null) {
            deviceRepository.findByDeviceKey(deviceKey).ifPresent(device -> {
                List<DeviceSource> deviceSources = deviceSourceRepository.findByDevice(device);
                deviceSources.stream()
                        .filter(DeviceSource::isEnabled)
                        .map(DeviceSource::getSource)
                        .filter(s -> !s.isGlobal()) // avoid duplicating globals
                        .forEach(result::add);
            });
        }

        // 3. User's own sources
        if (userId != null) {
            userRepository.findById(userId).ifPresent(user -> {
                sourceRepository.findByUser(user).stream()
                        .filter(s -> !result.contains(s))
                        .forEach(result::add);
            });
        }

        return result.stream()
                .distinct()
                .map(s -> toResponse(s, userId, false))
                .collect(Collectors.toList());
    }

    @Transactional
    public SourceResponse createSource(UUID userId, SourceRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        Source source = Source.builder()
                .type(request.getType())
                .name(request.getName())
                .url(request.getUrl())
                .username(request.getUsername())
                .password(encryptPassword(request.getType(), request.getPassword()))
                .scope("user")
                .user(user)
                .build();

        return toResponse(sourceRepository.save(source), userId, true);
    }

    @Transactional
    public SourceResponse updateSource(UUID sourceId, UUID userId, boolean isAdmin, SourceRequest request) {
        Source source = findSource(sourceId);
        checkOwnerOrAdmin(source, userId, isAdmin);

        source.setType(request.getType());
        source.setName(request.getName());
        source.setUrl(request.getUrl());
        source.setUsername(request.getUsername());
        source.setPassword(encryptPassword(request.getType(), request.getPassword()));

        return toResponse(sourceRepository.save(source), userId, true);
    }

    @Transactional
    public void deleteSource(UUID sourceId, UUID userId, boolean isAdmin) {
        Source source = findSource(sourceId);
        checkOwnerOrAdmin(source, userId, isAdmin);
        sourceRepository.delete(source);
    }

    public SourceResponse toResponse(Source source, UUID requestingUserId, boolean includePassword) {
        String password = null;
        if (includePassword && "xtream".equals(source.getType()) && source.getPassword() != null) {
            try {
                password = aesEncryptionUtil.decrypt(source.getPassword());
            } catch (Exception ignored) {
            }
        }

        return SourceResponse.builder()
                .id(source.getId())
                .type(source.getType())
                .name(source.getName())
                .url(source.getUrl())
                .username(source.getUsername())
                .password(password)
                .scope(source.getScope())
                .global(source.isGlobal())
                .userId(source.getUser() != null ? source.getUser().getId() : null)
                .createdAt(source.getCreatedAt())
                .updatedAt(source.getUpdatedAt())
                .build();
    }

    public Source findSource(UUID sourceId) {
        return sourceRepository.findById(sourceId)
                .orElseThrow(() -> new ResourceNotFoundException("Source", sourceId));
    }

    private void checkOwnerOrAdmin(Source source, UUID userId, boolean isAdmin) {
        if (!isAdmin && (source.getUser() == null || !source.getUser().getId().equals(userId))) {
            throw new ForbiddenException("You do not have permission to modify this source");
        }
    }

    private String encryptPassword(String type, String password) {
        if ("xtream".equals(type) && password != null) {
            return aesEncryptionUtil.encrypt(password);
        }
        return null;
    }
}
