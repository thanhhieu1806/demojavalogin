package com.example.demo_login.service;

import com.example.demo_login.model.User;
import com.example.demo_login.repository.UserRepository;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class DefaultUserSeeder {

    public void seedIfEmpty(UserRepository userRepository) {
        if (userRepository.count() > 0) {
            return;
        }
        seedDefaults(userRepository);
    }

    public void seedDefaults(UserRepository userRepository) {
        userRepository.saveAll(List.of(
                buildUser("admin@example.com", "admin", "Admin@123", User.UserRole.ADMIN),
                buildUser("user1@example.com", "user1", "User@123", User.UserRole.USER),
                buildUser("report@example.com", "report", "Report@123", User.UserRole.VIEWER)
        ));
    }

    private User buildUser(String email, String username, String rawPassword, User.UserRole role) {
        User user = new User();
        user.setEmail(email);
        user.setUsername(username);
        user.setPassword(hashPassword(rawPassword));
        user.setRole(role);
        user.setStatus(User.UserStatus.ACT);
        user.setCounterLogin(0);
        user.setCreatedDate(LocalDateTime.now());
        user.setUpdatedDate(LocalDateTime.now());
        return user;
    }

    private String hashPassword(String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(plain.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return plain;
        }
    }
}
