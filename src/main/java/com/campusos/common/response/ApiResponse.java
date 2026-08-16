package com.campusos.common.response;

import java.time.Instant;

public record ApiResponse<T>(
        boolean success,
        String message,
        String errorCode,
        T data,
        Instant timestamp,
        String path
) {

    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, null, data, Instant.now(), null);
    }

    public static <T> ApiResponse<T> failure(String message, T data) {
        return failure(message, "GENERIC_ERROR", data, null);
    }

    public static <T> ApiResponse<T> failure(String message, String errorCode, T data, String path) {
        return new ApiResponse<>(false, message, errorCode, data, Instant.now(), path);
    }
}
