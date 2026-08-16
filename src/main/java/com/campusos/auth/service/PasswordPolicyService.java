package com.campusos.auth.service;

import com.campusos.common.exception.ApiException;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class PasswordPolicyService {

    private static final Set<String> COMMON_PASSWORDS = Set.of(
            "password", "password1", "password123", "admin123", "qwerty123", "letmein123", "campusos123"
    );

    public void validate(String password) {
        if (password == null || password.length() < 10) {
            throw new ApiException("Password must be at least 10 characters long");
        }
        if (COMMON_PASSWORDS.contains(password.toLowerCase())) {
            throw new ApiException("Password is too common");
        }
        if (!password.matches(".*[A-Z].*")
                || !password.matches(".*[a-z].*")
                || !password.matches(".*\\d.*")
                || !password.matches(".*[^A-Za-z0-9].*")) {
            throw new ApiException("Password must include uppercase, lowercase, digit, and special character");
        }
    }
}
