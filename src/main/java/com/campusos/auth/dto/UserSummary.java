package com.campusos.auth.dto;

import java.util.Set;

public record UserSummary(Long id, String fullName, String email, Set<String> roles) {
}
