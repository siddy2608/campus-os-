package com.campusos.auth.service;

import com.campusos.auth.dto.AuthResponse;
import com.campusos.auth.dto.LoginRequest;
import com.campusos.auth.dto.RegisterRequest;
import com.campusos.auth.dto.UserSummary;
import com.campusos.auth.entity.Role;
import com.campusos.auth.entity.User;
import com.campusos.auth.repository.RoleRepository;
import com.campusos.auth.repository.UserRepository;
import com.campusos.common.exception.ApiException;
import com.campusos.common.util.JwtUtil;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final PasswordPolicyService passwordPolicyService;
    private final LoginAttemptService loginAttemptService;
    private final TwoFactorService twoFactorService;
    private final TwoFactorChallengeService twoFactorChallengeService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ApiException("Email is already registered");
        }
        passwordPolicyService.validate(request.password());

        String requestedRole = request.role() == null || request.role().isBlank()
                ? "STUDENT"
                : request.role().trim().toUpperCase(Locale.ROOT);
        Role role = roleRepository.findByName(requestedRole)
                .orElseThrow(() -> new ApiException("Unsupported role: " + requestedRole));

        User user = User.builder()
                .fullName(request.fullName())
                .email(request.email().toLowerCase(Locale.ROOT))
                .passwordHash(passwordEncoder.encode(request.password()))
                .enabled(true)
                .build();
        user.getRoles().add(role);

        return toAuthResponse(userRepository.save(user));
    }

    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        loginAttemptService.assertNotLocked(user);
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(normalizedEmail, request.password()));
        } catch (BadCredentialsException ex) {
            loginAttemptService.recordFailure(normalizedEmail);
            throw ex;
        }
        loginAttemptService.recordSuccess(user);
        if (user.isTwoFactorEnabled()) {
            return new AuthResponse(null, "Bearer", jwtUtil.expirationSeconds(), toUserSummary(user), true, twoFactorChallengeService.issue(user.getEmail()));
        }
        return toAuthResponse(user);
    }

    public AuthResponse verifyTwoFactor(String challengeId, String code) {
        String email = twoFactorChallengeService.consume(challengeId)
                .orElseThrow(() -> new ApiException("2FA challenge is invalid or expired"));
        User user = userRepository.findByEmail(email.toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new ApiException("User account missing after authentication"));
        if (!twoFactorService.verify(user, code)) {
            throw new ApiException("Invalid 2FA code");
        }
        return toAuthResponse(user);
    }

    public AuthResponse issueAccessToken(User user) {
        return toAuthResponse(user);
    }

    private AuthResponse toAuthResponse(User user) {
        String token = jwtUtil.generateToken(user.getEmail(), user.roleNames());
        return new AuthResponse(token, "Bearer", jwtUtil.expirationSeconds(), toUserSummary(user));
    }

    private UserSummary toUserSummary(User user) {
        return new UserSummary(user.getId(), user.getFullName(), user.getEmail(), user.roleNames());
    }
}
