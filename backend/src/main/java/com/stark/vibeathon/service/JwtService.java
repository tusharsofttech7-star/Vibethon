package com.stark.vibeathon.service;

import com.stark.vibeathon.entity.User;
import org.springframework.security.core.userdetails.UserDetails;

public interface JwtService {

    String generateAccessToken(User user);

    String extractUsername(String token);

    boolean isAccessTokenValid(String token, UserDetails userDetails);

    long getAccessExpirationMs();

    String generateOpaqueRefreshToken();

    String hashToken(String rawToken);
}
