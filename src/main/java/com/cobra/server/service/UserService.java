package com.cobra.server.service;

import com.cobra.server.dto.request.UpdatePreferencesRequest;
import com.cobra.server.dto.request.UpdateProfileRequest;
import com.cobra.server.dto.response.UserPreferencesResponse;
import com.cobra.server.dto.response.UserProfileResponse;
import com.cobra.server.entity.User;
import com.cobra.server.entity.UserPreferences;
import com.cobra.server.exception.DuplicateEntryException;
import com.cobra.server.exception.ResourceNotFoundException;
import com.cobra.server.repository.UserPreferencesRepository;
import com.cobra.server.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserPreferencesRepository userPreferencesRepository;

    public UserProfileResponse getProfile(UUID userId) {
        User user = findUser(userId);
        return toProfileResponse(user);
    }

    @Transactional
    public UserProfileResponse updateProfile(UUID userId, UpdateProfileRequest request) {
        User user = findUser(userId);

        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new DuplicateEntryException("Email already in use");
            }
            user.setEmail(request.getEmail());
        }
        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }

        return toProfileResponse(userRepository.save(user));
    }

    public UserPreferencesResponse getPreferences(UUID userId) {
        User user = findUser(userId);
        UserPreferences prefs = userPreferencesRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Preferences not found for user"));
        return toPrefsResponse(prefs);
    }

    @Transactional
    public UserPreferencesResponse updatePreferences(UUID userId, UpdatePreferencesRequest request) {
        User user = findUser(userId);
        UserPreferences prefs = userPreferencesRepository.findByUser(user)
                .orElseGet(() -> UserPreferences.builder().user(user).build());

        if (request.getAutoPlay() != null) prefs.setAutoPlay(request.getAutoPlay());
        if (request.getPreferredQuality() != null) prefs.setPreferredQuality(request.getPreferredQuality());
        if (request.getBufferDurationSeconds() != null) prefs.setBufferDurationSeconds(request.getBufferDurationSeconds());
        if (request.getTheme() != null) prefs.setTheme(request.getTheme());
        if (request.getLanguage() != null) prefs.setLanguage(request.getLanguage());

        return toPrefsResponse(userPreferencesRepository.save(prefs));
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    public UserProfileResponse toProfileResponse(User user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .active(user.isActive())
                .admin(user.isAdmin())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    private UserPreferencesResponse toPrefsResponse(UserPreferences prefs) {
        return UserPreferencesResponse.builder()
                .id(prefs.getId())
                .userId(prefs.getUser().getId())
                .autoPlay(prefs.isAutoPlay())
                .preferredQuality(prefs.getPreferredQuality())
                .bufferDurationSeconds(prefs.getBufferDurationSeconds())
                .theme(prefs.getTheme())
                .language(prefs.getLanguage())
                .updatedAt(prefs.getUpdatedAt())
                .build();
    }
}
