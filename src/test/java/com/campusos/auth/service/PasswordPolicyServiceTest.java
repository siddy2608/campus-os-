package com.campusos.auth.service;

import com.campusos.common.exception.ApiException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PasswordPolicyServiceTest {

    private final PasswordPolicyService service = new PasswordPolicyService();

    @Test
    void acceptsStrongPassword() {
        assertDoesNotThrow(() -> service.validate("StrongPass1!"));
    }

    @Test
    void rejectsCommonPassword() {
        assertThrows(ApiException.class, () -> service.validate("admin123"));
    }

    @Test
    void rejectsPasswordWithoutRequiredCharacterClasses() {
        assertThrows(ApiException.class, () -> service.validate("longbutweak"));
    }
}
