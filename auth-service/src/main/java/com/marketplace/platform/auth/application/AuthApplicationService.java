package com.marketplace.platform.auth.application;

import com.marketplace.platform.auth.adapter.out.persistence.RefreshTokenRepository;
import com.marketplace.platform.auth.adapter.out.persistence.entity.RefreshTokenEntity;
import com.marketplace.platform.auth.adapter.out.persistence.entity.UserEntity;
import com.marketplace.platform.auth.adapter.out.persistence.UserRepository;
import com.marketplace.platform.common.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthApplicationService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public SignupResult signup(SignupCommand command) {
        if (userRepository.existsByEmail(command.getEmail())) {
            throw new ApiException(409, "Email already registered");
        }
        UserEntity user = UserEntity.builder()
                .email(command.getEmail())
                .passwordHash(passwordEncoder.encode(command.getPassword()))
                .role(command.getRole())
                .enabled(true)
                .build();
        user = userRepository.save(user);
        return new SignupResult(user.getId(), user.getEmail(), user.getRole());
    }

    public TokenResult login(String email, String password) {
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(401, "Invalid email or password"));
        if (!user.getEnabled()) {
            throw new ApiException(403, "Account is disabled");
        }
        if ("OAUTH_NO_PASSWORD".equals(user.getPasswordHash())) {
            throw new ApiException(401, "This account uses Google/Facebook sign-in. Use that to log in.");
        }
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new ApiException(401, "Invalid email or password");
        }
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getRole());
        String refreshToken = jwtService.generateRefreshToken(user.getId());
        storeRefreshToken(user.getId(), refreshToken);
        return new TokenResult(
                accessToken,
                refreshToken,
                jwtService.getAccessTokenValiditySeconds(),
                "Bearer"
        );
    }

    @Transactional
    public TokenResult refresh(String refreshTokenValue) {
        if (!jwtService.isRefreshToken(refreshTokenValue)) {
            throw new ApiException(401, "Invalid refresh token");
        }
        RefreshTokenEntity token = refreshTokenRepository.findByTokenAndRevokedFalse(refreshTokenValue)
                .orElseThrow(() -> new ApiException(401, "Refresh token expired or revoked"));
        if (token.getExpiresAt().isBefore(Instant.now())) {
            throw new ApiException(401, "Refresh token expired");
        }
        UUID userId = jwtService.getUserIdFromRefreshToken(refreshTokenValue);
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(401, "User not found"));
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getRole());
        String newRefresh = jwtService.generateRefreshToken(user.getId());
        token.setRevoked(true);
        refreshTokenRepository.save(token);
        storeRefreshToken(user.getId(), newRefresh);
        return new TokenResult(accessToken, newRefresh, jwtService.getAccessTokenValiditySeconds(), "Bearer");
    }

    @Transactional
    public void logout(String refreshTokenValue) {
        refreshTokenRepository.findByTokenAndRevokedFalse(refreshTokenValue).ifPresent(t -> {
            t.setRevoked(true);
            refreshTokenRepository.save(t);
        });
    }

    private void storeRefreshToken(UUID userId, String token) {
        Instant expiresAt = Instant.now().plusSeconds(604800); // 7 days, align with JwtProperties
        RefreshTokenEntity entity = RefreshTokenEntity.builder()
                .userId(userId)
                .token(token)
                .expiresAt(expiresAt)
                .revoked(false)
                .build();
        refreshTokenRepository.save(entity);
    }

    @lombok.Data
    public static class SignupCommand {
        private String email;
        private String password;
        private String role;
        private String firstName;
        private String lastName;
        private String phone;
    }

    @lombok.Data
    public static class SignupResult {
        private final UUID userId;
        private final String email;
        private final String role;
    }

    @lombok.Data
    public static class TokenResult {
        private final String accessToken;
        private final String refreshToken;
        private final long expiresIn;
        private final String tokenType;
    }
}
