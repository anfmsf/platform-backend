package com.marketplace.platform.auth.adapter.in.web;

import com.marketplace.platform.auth.application.AuthApplicationService;
import com.marketplace.platform.auth.adapter.in.web.dto.AuthRequest;
import com.marketplace.platform.auth.adapter.in.web.dto.RefreshRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("")
@RequiredArgsConstructor
public class AuthController {

    private static final Logger log = LogManager.getLogger(AuthController.class);
    private final AuthApplicationService authService;

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody AuthApplicationService.SignupCommand command) {
        log.info("Signup request for email={}", command.getEmail());
        AuthApplicationService.SignupResult result = authService.signup(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "userId", result.getUserId(),
                "email", result.getEmail(),
                "role", result.getRole(),
                "message", "Registration successful"
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthApplicationService.TokenResult> login(@Valid @RequestBody AuthRequest request) {
        log.info("Login attempt for email={}", request.getEmail());
        return ResponseEntity.ok(authService.login(request.getEmail(), request.getPassword()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthApplicationService.TokenResult> refresh(@Valid @RequestBody RefreshRequest request) {
        return ResponseEntity.ok(authService.refresh(request.getRefreshToken()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest request) {
        authService.logout(request.getRefreshToken());
        return ResponseEntity.noContent().build();
    }
}
