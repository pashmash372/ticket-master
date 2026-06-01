package com.ticketmaster.user.service;

import com.ticketmaster.common.error.BusinessException;
import com.ticketmaster.common.jwt.JwtService;
import com.ticketmaster.user.dto.LoginRequest;
import com.ticketmaster.user.dto.RegisterRequest;
import com.ticketmaster.user.dto.TokenResponse;
import com.ticketmaster.user.entity.User;
import com.ticketmaster.user.entity.UserRole;
import com.ticketmaster.user.entity.UserStatus;
import com.ticketmaster.user.repository.RefreshTokenRepository;
import com.ticketmaster.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepo;
    @Mock RefreshTokenRepository refreshRepo;
    @Mock PasswordEncoder encoder;
    @Mock TokenHashService tokenHash;

    JwtService jwtService;
    AuthService authService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(
                "test-secret-test-secret-test-secret-test-secret",
                3600, 86400, "test-issuer");
        authService = new AuthService(userRepo, refreshRepo, encoder, jwtService, tokenHash);
        ReflectionTestUtils.setField(authService, "accessSeconds", 3600L);
    }

    @Test
    void register_succeeds_for_new_email() {
        when(userRepo.existsByEmail("a@b.com")).thenReturn(false);
        when(encoder.encode("Pass@1234")).thenReturn("hashed");
        when(userRepo.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(UUID.randomUUID());
            return u;
        });
        when(tokenHash.sha256(any())).thenReturn("h");

        TokenResponse resp = authService.register(
                new RegisterRequest("a@b.com", "Pass@1234", "Alice", null));

        assertThat(resp.email()).isEqualTo("a@b.com");
        assertThat(resp.role()).isEqualTo("CUSTOMER");
        assertThat(resp.accessToken()).isNotBlank();
        assertThat(resp.refreshToken()).isNotBlank();
    }

    @Test
    void register_fails_for_duplicate_email() {
        when(userRepo.existsByEmail("a@b.com")).thenReturn(true);
        assertThatThrownBy(() -> authService.register(
                new RegisterRequest("a@b.com", "Pass@1234", "A", null)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Email already registered");
    }

    @Test
    void login_rejects_disabled_user() {
        User u = User.builder().id(UUID.randomUUID()).email("a@b.com")
                .passwordHash("h").fullName("A").role(UserRole.CUSTOMER)
                .status(UserStatus.DISABLED).build();
        when(userRepo.findByEmail("a@b.com")).thenReturn(Optional.of(u));

        assertThatThrownBy(() -> authService.login(new LoginRequest("a@b.com", "x")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Account disabled");
    }

    @Test
    void login_rejects_wrong_password() {
        User u = User.builder().id(UUID.randomUUID()).email("a@b.com")
                .passwordHash("h").fullName("A").role(UserRole.CUSTOMER)
                .status(UserStatus.ACTIVE).build();
        when(userRepo.findByEmail("a@b.com")).thenReturn(Optional.of(u));
        when(encoder.matches("wrong", "h")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("a@b.com", "wrong")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Invalid email or password");
    }
}