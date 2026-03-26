package com.bank.auth.service;

import com.bank.auth.dto.LoginRequestDto;
import com.bank.auth.dto.RefreshTokenRequestDto;
import com.bank.auth.dto.RegisterRequestDto;
import com.bank.auth.event.AuthEventPublisher;
import com.bank.auth.exception.AuthException;
import com.bank.auth.model.Role;
import com.bank.auth.model.User;
import com.bank.auth.repository.UserRepository;
import com.bank.auth.service.impl.AuthServiceImpl;
import com.bank.auth.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.data.redis.core.ReactiveValueOperations;
import org.springframework.security.crypto.password.PasswordEncoder;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias para AuthServiceImpl.
 * Verifica registro, login, logout y refresh token con mocks de dependencias.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private ReactiveStringRedisTemplate redisTemplate;

    @Mock
    private AuthEventPublisher eventPublisher;

    @InjectMocks
    private AuthServiceImpl authService;

    private User activeUser;

    @BeforeEach
    void setUp() {
        activeUser = User.builder()
            .id("user-001")
            .username("jdoe")
            .email("jdoe@bank.com")
            .password("$2a$10$hashedPassword")
            .roles(List.of(Role.ROLE_USER))
            .status("ACTIVE")
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
    }

    // ─────────────────────────── REGISTER ───────────────────────────

    @Test
    @DisplayName("register: usuario nuevo registrado exitosamente")
    void register_success() {
        RegisterRequestDto req = RegisterRequestDto.builder()
            .username("jdoe").email("jdoe@bank.com").password("pass123").build();

        when(userRepository.existsByUsername("jdoe")).thenReturn(Mono.just(false));
        when(userRepository.existsByEmail("jdoe@bank.com")).thenReturn(Mono.just(false));
        when(passwordEncoder.encode("pass123")).thenReturn("$2a$10$hashed");
        when(userRepository.save(any(User.class))).thenReturn(Mono.just(activeUser));
        doNothing().when(eventPublisher).publishAuthEvent(any());

        var result = authService.register(req).blockingGet();

        assertNotNull(result);
        assertEquals("jdoe", result.getUsername());
        assertEquals("ACTIVE", result.getStatus());
        verify(userRepository).save(any(User.class));
        verify(eventPublisher).publishAuthEvent(any());
    }

    @Test
    @DisplayName("register: falla si el username ya existe")
    void register_duplicateUsername_throwsIllegalArgument() {
        RegisterRequestDto req = RegisterRequestDto.builder()
            .username("jdoe").email("new@bank.com").password("pass").build();

        when(userRepository.existsByUsername("jdoe")).thenReturn(Mono.just(true));

        assertThrows(IllegalArgumentException.class,
            () -> authService.register(req).blockingGet());

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("register: falla si el email ya existe")
    void register_duplicateEmail_throwsIllegalArgument() {
        RegisterRequestDto req = RegisterRequestDto.builder()
            .username("newuser").email("jdoe@bank.com").password("pass").build();

        when(userRepository.existsByUsername("newuser")).thenReturn(Mono.just(false));
        when(userRepository.existsByEmail("jdoe@bank.com")).thenReturn(Mono.just(true));

        assertThrows(IllegalArgumentException.class,
            () -> authService.register(req).blockingGet());

        verify(userRepository, never()).save(any());
    }

    // ─────────────────────────── LOGIN ───────────────────────────

    @Test
    @DisplayName("login: autenticación exitosa devuelve tokens")
    void login_success() {
        LoginRequestDto req = LoginRequestDto.builder()
            .username("jdoe").password("pass123").build();

        ReactiveValueOperations<String, String> valueOps = mock(ReactiveValueOperations.class);
        when(userRepository.findByUsername("jdoe")).thenReturn(Mono.just(activeUser));
        when(passwordEncoder.matches("pass123", "$2a$10$hashedPassword"))
            .thenReturn(true);
        when(jwtUtil.generateAccessToken(anyString(), eq("jdoe"), any()))
            .thenReturn("access.token.jwt");
        when(jwtUtil.generateRefreshToken("jdoe")).thenReturn("refresh.token.jwt");
        when(jwtUtil.getAccessTokenExpiration()).thenReturn(3600000L);
        when(jwtUtil.getRefreshTokenExpiration()).thenReturn(604800000L);
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.set(anyString(), anyString(), any())).thenReturn(Mono.just(true));
        doNothing().when(eventPublisher).publishAuthEvent(any());

        var result = authService.login(req).blockingGet();

        assertNotNull(result);
        assertEquals("access.token.jwt", result.getAccessToken());
        assertEquals("refresh.token.jwt", result.getRefreshToken());
        assertEquals("Bearer", result.getTokenType());
        assertEquals("user-001", result.getUserId());
        verify(redisTemplate.opsForValue()).set(anyString(), anyString(), any());
    }

    @Test
    @DisplayName("login: falla con credenciales inválidas (usuario no existe)")
    void login_userNotFound_throwsAuthException() {
        LoginRequestDto req = LoginRequestDto.builder()
            .username("ghost").password("pass").build();

        when(userRepository.findByUsername("ghost")).thenReturn(Mono.empty());

        assertThrows(AuthException.class,
            () -> authService.login(req).blockingGet());
    }

    @Test
    @DisplayName("login: falla si la contraseña no coincide")
    void login_wrongPassword_throwsAuthException() {
        LoginRequestDto req = LoginRequestDto.builder()
            .username("jdoe").password("wrongpass").build();

        when(userRepository.findByUsername("jdoe")).thenReturn(Mono.just(activeUser));
        when(passwordEncoder.matches("wrongpass", "$2a$10$hashedPassword"))
            .thenReturn(false);

        assertThrows(AuthException.class,
            () -> authService.login(req).blockingGet());
    }

    @Test
    @DisplayName("login: falla si la cuenta está inactiva")
    void login_inactiveAccount_throwsAuthException() {
        activeUser.setStatus("INACTIVE");
        LoginRequestDto req = LoginRequestDto.builder()
            .username("jdoe").password("pass123").build();

        when(userRepository.findByUsername("jdoe")).thenReturn(Mono.just(activeUser));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);

        assertThrows(AuthException.class,
            () -> authService.login(req).blockingGet());
    }

    // ─────────────────────────── LOGOUT ───────────────────────────

    @Test
    @DisplayName("logout: token válido se añade a blacklist en Redis")
    void logout_success() {
        String token = "valid.access.token";
        ReactiveValueOperations<String, String> valueOps = mock(ReactiveValueOperations.class);

        when(jwtUtil.validateToken(token)).thenReturn(true);
        when(jwtUtil.extractJti(token)).thenReturn("jti-abc");
        when(jwtUtil.getRemainingValidity(token)).thenReturn(1800000L);
        when(jwtUtil.extractUsername(token)).thenReturn("jdoe");
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        when(valueOps.set(eq("auth:blacklist:jti-abc"), eq("jdoe"), any()))
            .thenReturn(Mono.just(true));
        when(redisTemplate.delete(eq("auth:refresh:jdoe")))
            .thenReturn(Mono.just(1L));
        when(userRepository.findByUsername("jdoe")).thenReturn(Mono.just(activeUser));
        doNothing().when(eventPublisher).publishAuthEvent(any());

        String result = authService.logout(token).blockingGet();

        assertNotNull(result);
        assertEquals("Sesión cerrada exitosamente para: jdoe", result);
        verify(redisTemplate.opsForValue())
            .set(eq("auth:blacklist:jti-abc"), eq("jdoe"), any());
        verify(redisTemplate).delete(eq("auth:refresh:jdoe"));
    }

    @Test
    @DisplayName("logout: falla si el token es inválido")
    void logout_invalidToken_throwsAuthException() {
        when(jwtUtil.validateToken("bad.token")).thenReturn(false);

        assertThrows(AuthException.class,
            () -> authService.logout("bad.token").blockingGet());
    }

    // ─────────────────────────── REFRESH ───────────────────────────

    @Test
    @DisplayName("refreshToken: genera nuevo access token con refresh válido")
    void refreshToken_success() {
        String refreshToken = "valid.refresh.token";
        Claims claims = mock(Claims.class);

        when(jwtUtil.validateToken(refreshToken)).thenReturn(true);
        when(jwtUtil.extractAllClaims(refreshToken)).thenReturn(claims);
        when(claims.get("type", String.class)).thenReturn("refresh");
        when(jwtUtil.extractUsername(refreshToken)).thenReturn("jdoe");
        when(jwtUtil.extractJti(refreshToken)).thenReturn("jti-xyz");

        ReactiveValueOperations<String, String> valueOps = mock(ReactiveValueOperations.class);
        when(redisTemplate.hasKey("auth:blacklist:jti-xyz")).thenReturn(Mono.just(false));
        when(userRepository.findByUsername("jdoe")).thenReturn(Mono.just(activeUser));
        when(jwtUtil.generateAccessToken("user-001", "jdoe", List.of("ROLE_USER")))
            .thenReturn("new.access.token");
        when(jwtUtil.getAccessTokenExpiration()).thenReturn(3600000L);

        var result = authService.refreshToken(
            new RefreshTokenRequestDto(refreshToken)).blockingGet();

        assertNotNull(result);
        assertEquals("new.access.token", result.getAccessToken());
        assertEquals(refreshToken, result.getRefreshToken());
    }

    @Test
    @DisplayName("refreshToken: falla si el token es de tipo access (no refresh)")
    void refreshToken_wrongType_throwsAuthException() {
        String token = "access.token";
        Claims claims = mock(Claims.class);

        when(jwtUtil.validateToken(token)).thenReturn(true);
        when(jwtUtil.extractAllClaims(token)).thenReturn(claims);
        when(claims.get("type", String.class)).thenReturn("access");

        assertThrows(AuthException.class,
            () -> authService.refreshToken(new RefreshTokenRequestDto(token)).blockingGet());
    }

    @Test
    @DisplayName("refreshToken: falla si el token está en la blacklist de Redis")
    void refreshToken_blacklisted_throwsAuthException() {
        String refreshToken = "blacklisted.refresh.token";
        Claims claims = mock(Claims.class);

        when(jwtUtil.validateToken(refreshToken)).thenReturn(true);
        when(jwtUtil.extractAllClaims(refreshToken)).thenReturn(claims);
        when(claims.get("type", String.class)).thenReturn("refresh");
        when(jwtUtil.extractUsername(refreshToken)).thenReturn("jdoe");
        when(jwtUtil.extractJti(refreshToken)).thenReturn("jti-revoked");
        when(redisTemplate.hasKey("auth:blacklist:jti-revoked")).thenReturn(Mono.just(true));

        assertThrows(AuthException.class,
            () -> authService.refreshToken(
                new RefreshTokenRequestDto(refreshToken)).blockingGet());
    }
}
