package com.flowzone.auth.internal.dto;

public record GoogleUserInfo(
        String googleId, String email,
        String displayName,
        String givenName,
        String familyName,
        String picture,
        String locale
) {}