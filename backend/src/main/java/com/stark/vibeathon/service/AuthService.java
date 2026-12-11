package com.stark.vibeathon.service;

import com.stark.vibeathon.config.AuthenticatedUser;
import com.stark.vibeathon.dto.AuthResponse;
import com.stark.vibeathon.dto.LoginRequest;
import com.stark.vibeathon.dto.RefreshTokenRequest;
import com.stark.vibeathon.dto.UserResponse;

public interface AuthService {

    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(RefreshTokenRequest request);

    void logout(RefreshTokenRequest request);

    UserResponse getCurrentUser(AuthenticatedUser currentUser);
}
