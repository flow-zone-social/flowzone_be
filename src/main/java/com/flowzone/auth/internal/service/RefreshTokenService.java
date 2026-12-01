package com.flowzone.auth.internal.service;

import com.flowzone.auth.internal.dto.AuthenticationResponse;
import com.flowzone.auth.internal.entity.RefreshToken;

public interface RefreshTokenService {
    RefreshToken createRefreshToken(String accountId, String userAgent, String ipAddress);
    RefreshToken validRefreshToken(String token, String userAgent, String ipAddress);
    AuthenticationResponse refreshAccessToken(String refreshToken, String userAgent, String ipAddress);
    void disableRefreshToken(String refreshToken);
}
