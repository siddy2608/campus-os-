package com.campusos.auth.dto;

public record TwoFactorSetupResponse(String secret, String otpauthUri, boolean enabled) {
}
