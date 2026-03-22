package com.cobra.server.service;

import com.cobra.server.dto.request.WatchHistoryRequest;
import com.cobra.server.dto.response.WatchHistoryResponse;
import com.cobra.server.entity.Device;
import com.cobra.server.entity.Source;
import com.cobra.server.entity.User;
import com.cobra.server.entity.WatchHistory;
import com.cobra.server.exception.ResourceNotFoundException;
import com.cobra.server.repository.DeviceRepository;
import com.cobra.server.repository.SourceRepository;
import com.cobra.server.repository.UserRepository;
import com.cobra.server.repository.WatchHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WatchHistoryService {

    private final WatchHistoryRepository watchHistoryRepository;
    private final UserRepository userRepository;
    private final SourceRepository sourceRepository;
    private final DeviceRepository deviceRepository;

    public Page<WatchHistoryResponse> getHistory(UUID userId, Pageable pageable) {
        User user = findUser(userId);
        return watchHistoryRepository.findByUser(user, pageable).map(this::toResponse);
    }

    @Transactional
    public WatchHistoryResponse upsertHistory(UUID userId, WatchHistoryRequest request) {
        User user = findUser(userId);
        Source source = request.getSourceId() != null
                ? sourceRepository.findById(request.getSourceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Source", request.getSourceId()))
                : null;
        Device device = request.getDeviceId() != null
                ? deviceRepository.findById(request.getDeviceId()).orElse(null)
                : null;

        WatchHistory history = watchHistoryRepository
                .findByUserAndContentIdAndSource(user, request.getContentId(), source)
                .orElseGet(() -> WatchHistory.builder()
                        .user(user)
                        .contentId(request.getContentId())
                        .source(source)
                        .build());

        history.setContentType(request.getContentType());
        history.setContentName(request.getContentName());
        history.setContentIcon(request.getContentIcon());
        history.setDevice(device);

        if (request.getLastPositionSeconds() != null)
            history.setLastPositionSeconds(request.getLastPositionSeconds());
        if (request.getTotalDurationSeconds() != null)
            history.setTotalDurationSeconds(request.getTotalDurationSeconds());
        if (request.getWatchedDurationSeconds() != null)
            history.setWatchedDurationSeconds(request.getWatchedDurationSeconds());

        return toResponse(watchHistoryRepository.save(history));
    }

    @Transactional
    public void deleteEntry(UUID userId, String contentId, UUID sourceId) {
        User user = findUser(userId);
        Source source = sourceId != null
                ? sourceRepository.findById(sourceId)
                    .orElseThrow(() -> new ResourceNotFoundException("Source", sourceId))
                : null;
        watchHistoryRepository.deleteByUserAndContentIdAndSource(user, contentId, source);
    }

    @Transactional
    public void clearAll(UUID userId) {
        User user = findUser(userId);
        watchHistoryRepository.deleteByUser(user);
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    private WatchHistoryResponse toResponse(WatchHistory h) {
        return WatchHistoryResponse.builder()
                .id(h.getId())
                .userId(h.getUser().getId())
                .deviceId(h.getDevice() != null ? h.getDevice().getId() : null)
                .contentId(h.getContentId())
                .contentType(h.getContentType())
                .contentName(h.getContentName())
                .contentIcon(h.getContentIcon())
                .sourceId(h.getSource() != null ? h.getSource().getId() : null)
                .lastPositionSeconds(h.getLastPositionSeconds())
                .totalDurationSeconds(h.getTotalDurationSeconds())
                .watchedDurationSeconds(h.getWatchedDurationSeconds())
                .firstWatchedAt(h.getFirstWatchedAt())
                .lastWatchedAt(h.getLastWatchedAt())
                .build();
    }
}
