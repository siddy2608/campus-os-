package com.campusos.common.validation;

import com.campusos.common.exception.ApiException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class FormDataSanitizer {

    private static final int MAX_DEPTH = 5;
    private static final int MAX_KEYS = 100;

    public Map<String, Object> sanitize(Map<String, Object> input) {
        if (input == null) {
            return Map.of();
        }
        return sanitizeMap(input, 0);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> sanitizeMap(Map<String, Object> input, int depth) {
        if (depth > MAX_DEPTH) {
            throw new ApiException("Form data is too deeply nested");
        }
        if (input.size() > MAX_KEYS) {
            throw new ApiException("Form data contains too many fields");
        }
        Map<String, Object> sanitized = new LinkedHashMap<>();
        input.forEach((key, value) -> {
            if (key == null || key.startsWith("$") || key.contains(".")) {
                throw new ApiException("Form data contains an unsafe key");
            }
            if (value instanceof Map<?, ?> nested) {
                sanitized.put(key, sanitizeMap((Map<String, Object>) nested, depth + 1));
            } else {
                sanitized.put(key, value);
            }
        });
        return sanitized;
    }
}
