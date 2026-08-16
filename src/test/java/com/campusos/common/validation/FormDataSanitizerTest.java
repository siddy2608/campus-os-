package com.campusos.common.validation;

import com.campusos.common.exception.ApiException;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FormDataSanitizerTest {

    private final FormDataSanitizer sanitizer = new FormDataSanitizer();

    @Test
    void keepsSafeFormKeys() {
        Map<String, Object> sanitized = sanitizer.sanitize(Map.of("parentName", "Meera"));
        assertEquals("Meera", sanitized.get("parentName"));
    }

    @Test
    void rejectsMongoOperatorKeys() {
        assertThrows(ApiException.class, () -> sanitizer.sanitize(Map.of("$where", "true")));
    }

    @Test
    void rejectsDottedKeys() {
        assertThrows(ApiException.class, () -> sanitizer.sanitize(Map.of("profile.name", "Asha")));
    }
}
