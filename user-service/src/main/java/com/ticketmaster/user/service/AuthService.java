package com.ticketmaster.user.service;

import com.ticketmaster.common.error.BusinessException;
import com.ticketmaster.common.jwt.JwtService;
import com.ticketmaster.user.dto.*;
import com.ticketmaster.user.entity.RefreshToken;
import com.ticketmaster.user.entity.User;
import com.ticketmaster.user.entity.UserRole;
import com.ticketmaster.user.entity.UserStatus;
import com.ticketmaster.user.repository.RefreshTokenRepository;
import com.ticketmaster.user.repository.UserRepository;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepo;
    private final RefreshTokenRepository refreshRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenHashService tokenHash;

    @Value("${app.jwt.access-token-seconds}")
    private long accessSeconds;

    @Transactional
    public TokenResponse register(RegisterRequest req) {
        if (userRepo.existsByEmail(req.email())) {
            throw new BusinessException("EMAIL_TAKEN", "Email already registered", HttpStatus.CONFLICT);
        }
        User u = User.builder()
                .email(req.email())
                .passwordHash(passwordEncoder.encode(req.password()))
                .fullName(req.fullName())
                .phone(req.phone())
                .role(UserRole.CUSTOMER)
                .status(UserStatus.ACTIVE)
                .build();
        userRepo.save(u);
        return issueTokens(u);
    }

    @Transactional
    public TokenResponse login(LoginRequest req) {
        User u = userRepo.findByEmail(req.email())
                .orElseThrow(() -> new BusinessException("INVALID_CREDENTIALS", "Invalid email or password", HttpStatus.UNAUTHORIZED));
        if (u.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessException("USER_DISABLED", "Account disabled", HttpStatus.FORBIDDEN);
        }
        if (!passwordEncoder.matches(req.password(), u.getPasswordHash())) {
            throw new BusinessException("INVALID_CREDENTIALS", "Invalid email or password", HttpStatus.UNAUTHORIZED);
        }
        return issueTokens(u);
    }

    @Transactional
    public TokenResponse refresh(RefreshRequest req) {
        Claims claims;
        try {
            claims = jwtService.parse(req.refreshToken());
        } catch (Exception e) {
            throw new BusinessException("INVALID_TOKEN", "Refresh token invalid or expired", HttpStatus.UNAUTHORIZED);
        }
        if (!"refresh".equals(claims.get("type"))) {
            throw new BusinessException("INVALID_TOKEN", "Not a refresh token", HttpStatus.UNAUTHORIZED);
        }
        String hash = tokenHash.sha256(req.refreshToken());
        RefreshToken stored = refreshRepo.findByTokenHash(hash)
                .orElseThrow(() -> new BusinessException("INVALID_TOKEN", "Refresh token not found", HttpStatus.UNAUTHORIZED));
        if (stored.isRevoked() || stored.getExpiresAt().isBefore(OffsetDateTime.now())) {
            throw new BusinessException("INVALID_TOKEN", "Refresh token revoked or expired", HttpStatus.UNAUTHORIZED);
        }
        // Rotate: revoke old, issue new pair
        stored.setRevoked(true);
        refreshRepo.save(stored);

        User u = userRepo.findById(stored.getUserId())
                .orElseThrow(() -> new BusinessException("USER_NOT_FOUND", "User not found", HttpStatus.UNAUTHORIZED));
        return issueTokens(u);
    }

    @Transactional
    public void logout(UUID userId) {
        refreshRepo.revokeAllForUser(userId);
    }

    private TokenResponse issueTokens(User u) {
        String access = jwtService.generateAccessToken(u.getId(), u.getEmail(), u.getRole().name());
        String refresh = jwtService.generateRefreshToken(u.getId());
        Claims rc = jwtService.parse(refresh);

        RefreshToken rt = RefreshToken.builder()
                .userId(u.getId())
                .tokenHash(tokenHash.sha256(refresh))
                .expiresAt(rc.getExpiration().toInstant().atOffset(ZoneOffset.UTC))
                .revoked(false)
                .build();
        refreshRepo.save(rt);

        return new TokenResponse(u.getId(), u.getEmail(), u.getRole().name(), access, refresh, accessSeconds);
    }
}