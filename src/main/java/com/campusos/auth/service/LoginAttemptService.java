package com.campusos.auth.service;

import com.campusos.auth.entity.User;
import com.campusos.auth.repository.UserRepository;
import com.campusos.common.exception.ApiException;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LoginAttemptService {

    private static final int MAX_FAILURES = 5;
    private static final long LOCK_SECONDS = 15 * 60L;

    private final UserRepository userRepository;

    public void assertNotLocked(User user) {
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(Instant.now())) {
            throw new ApiException("Account temporarily locked. Try again later.");
        }
    }

    @Transactional
    public void recordFailure(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);
            if (user.getFailedLoginAttempts() >= MAX_FAILURES) {
                user.setLockedUntil(Instant.now().plusSeconds(LOCK_SECONDS));
            }
            userRepository.save(user);
        });
    }

    @Transactional
    public void recordSuccess(User user) {
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        userRepository.save(user);
    }
}
