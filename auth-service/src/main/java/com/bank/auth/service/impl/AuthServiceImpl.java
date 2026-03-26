package com.bank.auth.service.impl;

import com.bank.auth.dto.AuthResponseDto;
import com.bank.auth.dto.LoginRequestDto;
import com.bank.auth.dto.RefreshTokenRequestDto;
import com.bank.auth.dto.RegisterRequestDto;
import com.bank.auth.dto.RegisterResponseDto;
import com.bank.auth.event.AuthEventPublisher;
import com.bank.auth.event.UserAuthEvent;
import com.bank.auth.exception.AuthException;
import com.bank.auth.model.Role;
import com.bank.auth.model.User;
import com.bank.auth.repository.UserRepository;
import com.bank.auth.service.AuthService;
import com.bank.auth.util.JwtUtil;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.adapter.rxjava.RxJava3Adapter;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de autenticación y autorización.
 * Combina MongoDB (persistencia), Redis (caché/blacklist) y Kafka (eventos)
 * manteniendo programación reactiva con RxJava3.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    /** Prefijo de clave Redis para blacklist de tokens revocados. */
    private static final String BLACKLIST_PREFIX = "auth:blacklist:";

    /** Prefijo de clave Redis para refresh tokens activos. */
    private static final String REFRESH_PREFIX = "auth:refresh:";

    /** Repositorio de usuarios en MongoDB. */
    private final UserRepository userRepository;

    /** Codificador BCrypt para contraseñas. */
    private final PasswordEncoder passwordEncoder;

    /** Utilidad JWT para generación y validación de tokens. */
    private final JwtUtil jwtUtil;

    /** Template reactivo para operaciones en Redis. */
    private final ReactiveStringRedisTemplate redisTemplate;

    /** Publicador de eventos de autenticación a Kafka. */
    private final AuthEventPublisher eventPublisher;

    /** {@inheritDoc} */
    @Override
    public Single<RegisterResponseDto> register(final RegisterRequestDto request) {
        log.info("User Registration: {}", request.getUsername());
        return RxJava3Adapter.monoToSingle(
            userRepository.existsByUsername(request.getUsername())
                .flatMap(existsUsername -> {
                    if (Boolean.TRUE.equals(existsUsername)) {
                        return Mono.error(new IllegalArgumentException(
                            "That username is already taken: " + request.getUsername()));
                    }
                    return userRepository.existsByEmail(request.getEmail());
                })
                .flatMap(existsEmail -> {
                    if (Boolean.TRUE.equals(existsEmail)) {
                        return Mono.error(new IllegalArgumentException(
                            "The email address is already registered: " + request.getEmail()));
                    }
                    return userRepository.save(buildUser(request));
                })
                .doOnNext(saved -> eventPublisher.publishAuthEvent(
                    UserAuthEvent.of("USER_REGISTERED", saved.getId(), saved.getUsername())))
                .map(this::toRegisterResponse));
    }

    /** {@inheritDoc} */
    @Override
    public Single<AuthResponseDto> login(final LoginRequestDto request) {
        log.info("User login: {}", request.getUsername());
        return RxJava3Adapter.monoToSingle(
            userRepository.findByUsername(request.getUsername())
                .switchIfEmpty(Mono.error(
                    new AuthException("Invalid credentials")))
                .flatMap(user -> {
                    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                        return Mono.error(new AuthException("Invalid credentials"));
                    }
                    if (!"ACTIVE".equals(user.getStatus())) {
                        return Mono.error(new AuthException("Inactive account"));
                    }
                    return generateTokensAndCache(user);
                }));
    }

    /** {@inheritDoc} */
    @Override
    public Single<String> logout(final String accessToken) {
        log.info("Processing logout");
        return RxJava3Adapter.monoToSingle(
            Mono.fromCallable(() -> {
                    if (!jwtUtil.validateToken(accessToken)) {
                        throw new AuthException("Invalid token for logout");
                    }
                    return jwtUtil.extractJti(accessToken);
                })
                .flatMap(jti -> {
                    long ttlMs = jwtUtil.getRemainingValidity(accessToken);
                    Duration ttl = Duration.ofMillis(ttlMs > 0 ? ttlMs : 1L);
                    String username = jwtUtil.extractUsername(accessToken);
                    String blacklistKey = BLACKLIST_PREFIX + jti;
                    String refreshKey = REFRESH_PREFIX + username;

                    return redisTemplate.opsForValue()
                        .set(blacklistKey, username, ttl)
                        .then(redisTemplate.delete(refreshKey))
                        .then(userRepository.findByUsername(username))
                        .doOnNext(user -> eventPublisher.publishAuthEvent(
                            UserAuthEvent.of("USER_LOGGED_OUT", user.getId(), username)))
                        .thenReturn("Session successfully closed for: " + username);
                }));
    }

    /** {@inheritDoc} */
    @Override
    public Single<AuthResponseDto> refreshToken(final RefreshTokenRequestDto request) {
        log.info("Refreshing access token");
        return RxJava3Adapter.monoToSingle(
            Mono.fromCallable(() -> {
                    if (!jwtUtil.validateToken(request.getRefreshToken())) {
                        throw new AuthException("Refresh token invalid or expired");
                    }
                    String type = jwtUtil.extractAllClaims(request.getRefreshToken())
                        .get("type", String.class);
                    if (!"refresh".equals(type)) {
                        throw new AuthException("The token provided is not a refresh token");
                    }
                    return jwtUtil.extractUsername(request.getRefreshToken());
                })
                .flatMap(username -> {
                    String jti = jwtUtil.extractJti(request.getRefreshToken());
                    String blacklistKey = BLACKLIST_PREFIX + jti;
                    return redisTemplate.hasKey(blacklistKey)
                        .flatMap(isBlacklisted -> {
                            if (Boolean.TRUE.equals(isBlacklisted)) {
                                return Mono.error(new AuthException("Refresh token revoked"));
                            }
                            return userRepository.findByUsername(username);
                        });
                })
                .switchIfEmpty(Mono.error(new AuthException("User not found")))
                .map(user -> {
                    List<String> roles = user.getRoles().stream()
                        .map(Role::name)
                        .collect(Collectors.toList());
                    String newAccessToken = jwtUtil.generateAccessToken(
                        user.getId(), user.getUsername(), roles);
                    return AuthResponseDto.builder()
                        .accessToken(newAccessToken)
                        .refreshToken(request.getRefreshToken())
                        .tokenType("Bearer")
                        .expiresIn(jwtUtil.getAccessTokenExpiration())
                        .userId(user.getId())
                        .username(user.getUsername())
                        .roles(roles)
                        .build();
                }));
    }

    /**
     * Genera el par de tokens y almacena el refresh token en Redis.
     * @param user usuario autenticado
     * @return Mono con la respuesta de autenticación
     */
    private Mono<AuthResponseDto> generateTokensAndCache(final User user) {
        List<String> roles = user.getRoles().stream()
            .map(Role::name)
            .collect(Collectors.toList());

        String accessToken = jwtUtil.generateAccessToken(
            user.getId(), user.getUsername(), roles);
        String refreshToken = jwtUtil.generateRefreshToken(user.getUsername());

        String refreshKey = REFRESH_PREFIX + user.getUsername();
        Duration refreshTtl = Duration.ofMillis(jwtUtil.getRefreshTokenExpiration());

        return redisTemplate.opsForValue()
            .set(refreshKey, refreshToken, refreshTtl)
            .doOnSuccess(ok -> eventPublisher.publishAuthEvent(
                UserAuthEvent.of("USER_LOGGED_IN", user.getId(), user.getUsername())))
            .thenReturn(AuthResponseDto.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtUtil.getAccessTokenExpiration())
                .userId(user.getId())
                .username(user.getUsername())
                .roles(roles)
                .build());
    }

    /**
     * Construye la entidad User con contraseña hasheada y rol por defecto.
     * @param req solicitud de registro
     * @return entidad User lista para persistir
     */
    private User buildUser(final RegisterRequestDto req) {
        return User.builder()
            .username(req.getUsername())
            .email(req.getEmail())
            .password(passwordEncoder.encode(req.getPassword()))
            .roles(List.of(Role.ROLE_USER))
            .status("ACTIVE")
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
    }

    /**
     * Mapea la entidad User al DTO de respuesta de registro.
     * @param user entidad guardada
     * @return DTO de respuesta
     */
    private RegisterResponseDto toRegisterResponse(final User user) {
        List<String> roles = user.getRoles().stream()
            .map(Role::name)
            .collect(Collectors.toList());
        return RegisterResponseDto.builder()
            .id(user.getId())
            .username(user.getUsername())
            .email(user.getEmail())
            .roles(roles)
            .status(user.getStatus())
            .createdAt(user.getCreatedAt())
            .build();
    }
}
