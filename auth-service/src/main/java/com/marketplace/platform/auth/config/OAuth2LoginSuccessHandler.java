package com.marketplace.platform.auth.config;

import com.marketplace.platform.auth.application.JwtService;
import com.marketplace.platform.auth.adapter.out.persistence.entity.UserEntity;
import com.marketplace.platform.auth.adapter.out.persistence.UserRepository;
import com.marketplace.platform.auth.adapter.out.persistence.RefreshTokenRepository;
import com.marketplace.platform.auth.adapter.out.persistence.entity.RefreshTokenEntity;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

/**
 * After successful OAuth2 (Google/Facebook) login: find or create user with role CUSTOMER,
 * issue our JWT, redirect to frontend with tokens in URL fragment.
 */
@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private static final Logger log = LogManager.getLogger(OAuth2LoginSuccessHandler.class);
    private static final String OAUTH_NO_PASSWORD = "OAUTH_NO_PASSWORD";

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;

    @Value("${app.oauth.frontend-redirect-uri:http://localhost:3000/oauth/callback}")
    private String frontendRedirectUri;

    @Override
    @Transactional
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
        String email = getEmail(oauth2User);
        if (email == null || email.isBlank()) {
            log.warn("OAuth2 user missing email");
            redirectWithError(response, "Email not provided by provider");
            return;
        }

        UserEntity user = userRepository.findByEmail(email).orElseGet(() -> {
            UserEntity newUser = UserEntity.builder()
                    .email(email)
                    .passwordHash(OAUTH_NO_PASSWORD)
                    .role("CUSTOMER")
                    .enabled(true)
                    .build();
            return userRepository.save(newUser);
        });

        if (!user.getEnabled()) {
            redirectWithError(response, "Account disabled");
            return;
        }

        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getRole());
        String refreshToken = jwtService.generateRefreshToken(user.getId());
        storeRefreshToken(user.getId(), refreshToken);

        String redirectUrl = UriComponentsBuilder.fromUriString(frontendRedirectUri)
                .fragment("access_token=" + accessToken + "&refresh_token=" + refreshToken + "&token_type=Bearer")
                .build()
                .toUriString();

        log.info("OAuth2 login success for email={}, redirecting to frontend", user.getEmail());
        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
    }

    private String getEmail(OAuth2User oauth2User) {
        String email = oauth2User.getAttribute("email");
        if (email != null) return email;
        // Some providers use different keys
        Object mail = oauth2User.getAttributes().get("email");
        if (mail != null) return mail.toString();
        return null;
    }

    private void storeRefreshToken(UUID userId, String refreshToken) {
        Instant expiresAt = Instant.now().plusSeconds(604800); // 7 days
        RefreshTokenEntity entity = RefreshTokenEntity.builder()
                .userId(userId)
                .token(refreshToken)
                .expiresAt(expiresAt)
                .revoked(false)
                .build();
        refreshTokenRepository.save(entity);
    }

    private void redirectWithError(HttpServletResponse response, String error) throws IOException {
        String url = UriComponentsBuilder.fromUriString(frontendRedirectUri)
                .fragment("error=" + URLEncoder.encode(error, StandardCharsets.UTF_8))
                .build()
                .toUriString();
        response.sendRedirect(url);
    }
}
