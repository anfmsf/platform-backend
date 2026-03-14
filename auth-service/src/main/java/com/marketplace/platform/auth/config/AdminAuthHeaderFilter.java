package com.marketplace.platform.auth.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.UUID;

/**
 * For requests to /auth/admin/**, trusts X-Auth-Id and X-Auth-Role set by the API Gateway (after JWT validation).
 * Sets SecurityContext so that admin endpoints can use hasRole("ADMIN").
 */
public class AdminAuthHeaderFilter extends OncePerRequestFilter {

    private static final String ADMIN_ROLE = "ADMIN";
    private static final String ROLE_PREFIX = "ROLE_";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if (!request.getRequestURI().startsWith("/auth/admin/")) {
            filterChain.doFilter(request, response);
            return;
        }
        String authId = request.getHeader("X-Auth-Id");
        String role = request.getHeader("X-Auth-Role");
        if (authId != null && !authId.isBlank() && ADMIN_ROLE.equals(role)) {
            try {
                UUID principal = UUID.fromString(authId.trim());
                var auth = new UsernamePasswordAuthenticationToken(
                        principal,
                        null,
                        Collections.singletonList(new SimpleGrantedAuthority(ROLE_PREFIX + ADMIN_ROLE))
                );
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (IllegalArgumentException ignored) {
                // invalid UUID
            }
        }
        filterChain.doFilter(request, response);
    }
}
