package com.marketplace.platform.auth.application;

import com.marketplace.platform.auth.adapter.out.persistence.RefreshTokenRepository;
import com.marketplace.platform.auth.adapter.out.persistence.UserRepository;
import com.marketplace.platform.auth.adapter.out.persistence.entity.UserEntity;
import com.marketplace.platform.common.exception.ApiException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthApplicationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private JwtService jwtService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthApplicationService authService;

    @Test
    void signup_throwsWhenEmailExists() {
        AuthApplicationService.SignupCommand command = new AuthApplicationService.SignupCommand();
        command.setEmail("existing@example.com");
        command.setPassword("pass");
        command.setRole("CUSTOMER");
        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.signup(command))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("already registered");
        verify(userRepository, never()).save(any());
    }

    @Test
    void login_throwsWhenUserNotFound() {
        when(userRepository.findByEmail("nobody@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login("nobody@example.com", "pass"))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Invalid email or password");
    }

    @Test
    void login_throwsWhenPasswordWrong() {
        UserEntity user = UserEntity.builder()
                .id(UUID.randomUUID())
                .email("u@example.com")
                .passwordHash("hash")
                .role("CUSTOMER")
                .enabled(true)
                .build();
        when(userRepository.findByEmail("u@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hash")).thenReturn(false);

        assertThatThrownBy(() -> authService.login("u@example.com", "wrong"))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Invalid email or password");
    }
}
