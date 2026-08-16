package com.campusos.auth.service;

import com.campusos.auth.entity.Role;
import com.campusos.auth.entity.User;
import com.campusos.auth.repository.RoleRepository;
import com.campusos.auth.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class AuthDataInitializer {

    @Bean
    CommandLineRunner seedIdentityData(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            List<String> roleNames = List.of("ADMIN", "FACULTY", "STUDENT");
            for (String roleName : roleNames) {
                roleRepository.findByName(roleName)
                        .orElseGet(() -> roleRepository.save(Role.builder()
                                .name(roleName)
                                .description(roleName.substring(0, 1) + roleName.substring(1).toLowerCase() + " role")
                                .build()));
            }

            if (!userRepository.existsByEmail("admin@campusos.local")) {
                Role adminRole = roleRepository.findByName("ADMIN").orElseThrow();
                User admin = User.builder()
                        .fullName("CampusOS Administrator")
                        .email("admin@campusos.local")
                        .passwordHash(passwordEncoder.encode("admin123"))
                        .enabled(true)
                        .build();
                admin.getRoles().add(adminRole);
                userRepository.save(admin);
            }
        };
    }
}
