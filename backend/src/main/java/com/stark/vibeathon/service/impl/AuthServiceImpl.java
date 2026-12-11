package com.stark.vibeathon.service.impl;

import com.stark.vibeathon.config.AuthenticatedUser;
import com.stark.vibeathon.dto.AuthResponse;
import com.stark.vibeathon.dto.LoginRequest;
import com.stark.vibeathon.dto.RefreshTokenRequest;
import com.stark.vibeathon.dto.UserResponse;
import com.stark.vibeathon.entity.RefreshToken;
import com.stark.vibeathon.entity.User;
import com.stark.vibeathon.exception.ForbiddenException;
import com.stark.vibeathon.exception.ResourceNotFoundException;
import com.stark.vibeathon.exception.UnauthorizedException;
import com.stark.vibeathon.repository.RefreshTokenRepository;
import com.stark.vibeathon.repository.UserRepository;
import com.stark.vibeathon.service.AuthService;
import com.stark.vibeathon.service.JwtService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final long refreshExpirationMs;

    public AuthServiceImpl(
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            @Value("${app.jwt.refresh-expiration-ms:604800000}") long refreshExpirationMs
    ) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!user.getRole().isEmployee()) {
            throw new ForbiddenException("Access restricted to restaurant employees (Manager and Waiter)");
        }

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
        );

        if (!user.isActive()) {
            throw new UnauthorizedException("This employee account has been deactivated");
        }

        return issueTokenPair(user, UUID.randomUUID().toString());
    }

    @Override
    @Transactional(noRollbackFor = UnauthorizedException.class)
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String incomingHash = jwtService.hashToken(request.getRefreshToken().trim());
        RefreshToken existingToken = refreshTokenRepository.findByTokenHash(incomingHash)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (existingToken.isRevoked()) {
            log.warn("Refresh token reuse detected for family {}", existingToken.getFamilyId());
            refreshTokenRepository.revokeFamilyTokens(existingToken.getFamilyId());
            throw new UnauthorizedException("Refresh token has been revoked");
        }

        if (existingToken.getExpiresAt().isBefore(Instant.now())) {
            existingToken.setRevoked(true);
            refreshTokenRepository.save(existingToken);
            throw new UnauthorizedException("Refresh token has expired");
        }

        User user = existingToken.getUser();
        if (!user.isActive() || !user.getRole().isEmployee()) {
            refreshTokenRepository.revokeAllUserTokens(user.getId());
            throw new UnauthorizedException("Employee account is inactive or unauthorized");
        }

        String newRawRefresh = jwtService.generateOpaqueRefreshToken();
        String newRefreshHash = jwtService.hashToken(newRawRefresh);

        existingToken.setRevoked(true);
        existingToken.setReplacedByTokenHash(newRefreshHash);
        refreshTokenRepository.save(existingToken);

        RefreshToken rotatedToken = RefreshToken.builder()
                .tokenHash(newRefreshHash)
                .familyId(existingToken.getFamilyId())
                .user(user)
                .expiresAt(Instant.now().plusMillis(refreshExpirationMs))
                .revoked(false)
                .build();
        refreshTokenRepository.save(rotatedToken);

        String accessToken = jwtService.generateAccessToken(user);
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(newRawRefresh)
                .tokenType("Bearer")
                .expiresInMs(jwtService.getAccessExpirationMs())
                .user(DtoMapper.toUserResponse(user))
                .build();
    }

    @Override
    @Transactional
    public void logout(RefreshTokenRequest request) {
        if (request == null || request.getRefreshToken() == null || request.getRefreshToken().isBlank()) {
            return;
        }
        String tokenHash = jwtService.hashToken(request.getRefreshToken().trim());
        refreshTokenRepository.findByTokenHash(tokenHash)
                .ifPresent(token -> refreshTokenRepository.revokeFamilyTokens(token.getFamilyId()));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(AuthenticatedUser currentUser) {
        User user = userRepository.findById(currentUser.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));
        return DtoMapper.toUserResponse(user);
    }

    private AuthResponse issueTokenPair(User user, String familyId) {
        String accessToken = jwtService.generateAccessToken(user);
        String rawRefreshToken = jwtService.generateOpaqueRefreshToken();

        RefreshToken refreshToken = RefreshToken.builder()
                .tokenHash(jwtService.hashToken(rawRefreshToken))
                .familyId(familyId)
                .user(user)
                .expiresAt(Instant.now().plusMillis(refreshExpirationMs))
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshToken);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(rawRefreshToken)
                .tokenType("Bearer")
                .expiresInMs(jwtService.getAccessExpirationMs())
                .user(DtoMapper.toUserResponse(user))
                .build();
    }
}
