package com.campusos.auth.dto;

public record AuthResponse(
        String token,
        String tokenType,
        long expiresInSeconds,
        UserSummary user,
        boolean twoFactorRequired,
        String twoFactorChallengeId
) {

    public AuthResponse(String token, String tokenType, long expiresInSeconds, UserSummary user) {
        this(token, tokenType, expiresInSeconds, user, false, null);
    }

    public AuthResponse(String token, String tokenType, long expiresInSeconds, UserSummary user, boolean twoFactorRequired) {
        this(token, tokenType, expiresInSeconds, user, twoFactorRequired, null);
    }
}
