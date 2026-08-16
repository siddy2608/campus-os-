package com.campusos.auth.controller;

import com.campusos.auth.dto.AuthResponse;
import com.campusos.auth.dto.LoginRequest;
import com.campusos.auth.dto.RegisterRequest;
import com.campusos.auth.dto.TwoFactorSetupResponse;
import com.campusos.auth.dto.TwoFactorVerifyRequest;
import com.campusos.auth.entity.User;
import com.campusos.auth.repository.UserRepository;
import com.campusos.auth.service.AuthService;
import com.campusos.auth.service.RefreshTokenService;
import com.campusos.auth.service.TwoFactorService;
import com.campusos.common.exception.ApiException;
import com.campusos.common.response.ApiResponse;
import jakarta.validation.Valid;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final String REFRESH_COOKIE = "campusos_refresh";

    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;
    private final TwoFactorService twoFactorService;
    private final UserRepository userRepository;

    @Value("${campusos.jwt.refresh-cookie-secure}")
    private boolean refreshCookieSecure;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse auth = authService.register(request);
        return withRefreshCookie(HttpStatus.CREATED, "User registered", auth);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse auth = authService.login(request);
        if (auth.twoFactorRequired()) {
            return ResponseEntity.ok(ApiResponse.success("2FA verification required", auth));
        }
        return withRefreshCookie(HttpStatus.OK, "Login successful", auth);
    }

    @PostMapping("/2fa/verify")
    public ResponseEntity<ApiResponse<AuthResponse>> verifyTwoFactor(@Valid @RequestBody TwoFactorVerifyRequest request) {
        AuthResponse auth = authService.verifyTwoFactor(request.challengeId(), request.code());
        return withRefreshCookie(HttpStatus.OK, "2FA verified", auth);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken) {
        String email = refreshTokenService.subject(refreshToken).orElseThrow(() -> new ApiException("Refresh token is invalid or expired"));
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ApiException("Refresh token subject no longer exists"));
        AuthResponse auth = authService.issueAccessToken(user);
        return ResponseEntity.ok(ApiResponse.success("Access token refreshed", auth));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken) {
        refreshTokenService.revoke(refreshToken);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, expiredCookie().toString())
                .body(ApiResponse.success("Logged out", null));
    }

    @PostMapping("/2fa/enable")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<TwoFactorSetupResponse>> enableTwoFactor(Principal principal) {
        User user = userRepository.findByEmail(principal.getName()).orElseThrow(() -> new ApiException("User not found"));
        return ResponseEntity.ok(ApiResponse.success("2FA enabled", twoFactorService.enable(user)));
    }

    @PostMapping("/2fa/disable")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> disableTwoFactor(Principal principal) {
        User user = userRepository.findByEmail(principal.getName()).orElseThrow(() -> new ApiException("User not found"));
        twoFactorService.disable(user);
        return ResponseEntity.ok(ApiResponse.success("2FA disabled", null));
    }

    private ResponseEntity<ApiResponse<AuthResponse>> withRefreshCookie(HttpStatus status, String message, AuthResponse auth) {
        String refreshToken = refreshTokenService.issue(auth.user().email());
        return ResponseEntity.status(status)
                .header(HttpHeaders.SET_COOKIE, refreshCookie(refreshToken).toString())
                .body(ApiResponse.success(message, auth));
    }

    private ResponseCookie refreshCookie(String refreshToken) {
        return ResponseCookie.from(REFRESH_COOKIE, refreshToken)
                .httpOnly(true)
                .secure(refreshCookieSecure)
                .sameSite("Strict")
                .path("/api/auth")
                .maxAge(refreshTokenService.refreshExpirationSeconds())
                .build();
    }

    private ResponseCookie expiredCookie() {
        return ResponseCookie.from(REFRESH_COOKIE, "")
                .httpOnly(true)
                .secure(refreshCookieSecure)
                .sameSite("Strict")
                .path("/api/auth")
                .maxAge(0)
                .build();
    }
}
