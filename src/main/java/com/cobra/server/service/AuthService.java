package com.cobra.server.service;

import com.cobra.server.dto.request.LoginRequest;
import com.cobra.server.dto.request.RefreshTokenRequest;
import com.cobra.server.dto.request.RegisterRequest;
import com.cobra.server.dto.response.LoginResponse;
import com.cobra.server.dto.response.TokenResponse;
import com.cobra.server.dto.response.UserSummaryResponse;
import com.cobra.server.entity.RefreshToken;
import com.cobra.server.entity.User;
import com.cobra.server.entity.UserPreferences;
import com.cobra.server.exception.DuplicateEntryException;
import com.cobra.server.exception.UnauthorizedException;
import com.cobra.server.repository.RefreshTokenRepository;
import com.cobra.server.repository.UserPreferencesRepository;
import com.cobra.server.repository.UserRepository;
import com.cobra.server.util.HashUtil;
import com.cobra.server.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserPreferencesRepository userPreferencesRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final HashUtil hashUtil;

    @Value("${cobra.jwt.refresh-token-expiration-ms}")
    private long refreshTokenExpirationMs;

    @Transactional
    public UserSummaryResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateEntryException("Username already taken: " + request.getUsername());
        }
        if (request.getEmail() != null && userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEntryException("Email already registered: " + request.getEmail());
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .build();
        user = userRepository.save(user);

        UserPreferences prefs = UserPreferences.builder()
                .user(user)
                .build();
        userPreferencesRepository.save(prefs);

        return toSummary(user);
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid credentials");
        }
        if (!user.isActive()) {
            throw new UnauthorizedException("Account is deactivated");
        }

        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername(), user.isAdmin());
        String rawRefreshToken = hashUtil.generateSecureToken();
        String tokenHash = hashUtil.sha256(rawRefreshToken);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .tokenHash(tokenHash)
                .expiresAt(Instant.now().plusMillis(refreshTokenExpirationMs))
                .build();
        refreshTokenRepository.save(refreshToken);

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(rawRefreshToken)
                .tokenType("Bearer")
                .user(toSummary(user))
                .build();
    }

    @Transactional
    public TokenResponse refreshToken(RefreshTokenRequest request) {
        String tokenHash = hashUtil.sha256(request.getRefreshToken());

        RefreshToken stored = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (stored.isRevoked()) {
            throw new UnauthorizedException("Refresh token has been revoked");
        }
        if (stored.getExpiresAt().isBefore(Instant.now())) {
            throw new UnauthorizedException("Refresh token has expired");
        }

        // Rotate: revoke old, issue new
        stored.setRevoked(true);
        refreshTokenRepository.save(stored);

        User user = stored.getUser();
        String newAccessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername(), user.isAdmin());
        String newRaw = hashUtil.generateSecureToken();
        String newHash = hashUtil.sha256(newRaw);

        RefreshToken newToken = RefreshToken.builder()
                .user(user)
                .device(stored.getDevice())
                .tokenHash(newHash)
                .expiresAt(Instant.now().plusMillis(refreshTokenExpirationMs))
                .build();
        refreshTokenRepository.save(newToken);

        return TokenResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRaw)
                .tokenType("Bearer")
                .build();
    }

    @Transactional
    public void logout(RefreshTokenRequest request) {
        String tokenHash = hashUtil.sha256(request.getRefreshToken());
        refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(token -> {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
        });
    }

    private UserSummaryResponse toSummary(User user) {
        return UserSummaryResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .active(user.isActive())
                .admin(user.isAdmin())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
