package com.marketplace.platform.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Validates JWT from Authorization header and adds X-Auth-Id, X-Auth-Role to the request.
 * For paths under /admin/ requires role ADMIN and returns 403 otherwise.
 */
@Component
public class JwtAuthGatewayFilterFactory implements GlobalFilter, Ordered {

    private static final Logger log = LogManager.getLogger(JwtAuthGatewayFilterFactory.class);

    private static final String ADMIN_ROLE = "ADMIN";

    @Value("${app.jwt.secret:default-secret-change-in-production-min-256-bits}")
    private String jwtSecret;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().value();
        String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);

        boolean isAdminPath = path.startsWith("/admin/");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            if (isAdminPath) {
                log.debug("Admin path {} without Bearer token, returning 403", path);
                exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                return exchange.getResponse().setComplete();
            }
            return chain.filter(exchange);
        }

        String token = authHeader.substring(7).trim();
        return Mono.fromCallable(() -> parseToken(token))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(claims -> {
                    if (claims == null) {
                        if (isAdminPath) {
                            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                            return exchange.getResponse().setComplete();
                        }
                        return chain.filter(exchange);
                    }
                    String role = claims.get("role", String.class);
                    if (isAdminPath && !ADMIN_ROLE.equals(role)) {
                        exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                        return exchange.getResponse().setComplete();
                    }
                    String userId = claims.getSubject();
                    log.debug("JWT valid for userId={} role={} path={}", userId, role, path);
                    ServerHttpRequest mutated = exchange.getRequest().mutate()
                            .header("X-Auth-Id", userId)
                            .header("X-Auth-Role", role != null ? role : "")
                            .build();
                    return chain.filter(exchange.mutate().request(mutated).build());
                })
                .onErrorResume(e -> {
                    log.debug("JWT parse error: {}", e.getMessage());
                    if (isAdminPath) {
                        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                        return exchange.getResponse().setComplete();
                    }
                    return chain.filter(exchange);
                });
    }

    private Claims parseToken(String token) {
        if (token.isEmpty()) return null;
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    @Override
    public int getOrder() {
        return -100; // run early
    }
}
