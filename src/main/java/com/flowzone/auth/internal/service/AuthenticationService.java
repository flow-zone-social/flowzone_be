package com.flowzone.auth.internal.service;

import com.flowzone.auth.internal.dto.GoogleDTORequest;
import com.flowzone.auth.internal.dto.AccountLoginRequest;
import com.flowzone.auth.internal.dto.AuthenticationResponse;
import com.flowzone.auth.internal.dto.IntrospectResponse;
import jakarta.servlet.http.HttpServletRequest;

public interface AuthenticationService {
    AuthenticationResponse login(AccountLoginRequest request, String userAgent, HttpServletRequest httpRequest);
    IntrospectResponse introspect(String token);
    AuthenticationResponse loginWithGoogle(GoogleDTORequest request, String userAgent, HttpServletRequest httpRequest);
}
