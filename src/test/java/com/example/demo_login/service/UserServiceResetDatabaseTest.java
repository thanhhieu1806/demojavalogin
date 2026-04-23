package com.example.demo_login.service;

import com.example.demo_login.model.User;
import com.example.demo_login.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:resetdb;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class UserServiceResetDatabaseTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Test
    void resetDatabaseRestoresDefaultUsers() {
        User extraUser = new User();
        extraUser.setEmail("temp@example.com");
        extraUser.setUsername("tempuser");
        extraUser.setPassword("hashed");
        extraUser.setRole(User.UserRole.USER);
        extraUser.setStatus(User.UserStatus.ACT);
        extraUser.setCounterLogin(0);
        userRepository.save(extraUser);

        userService.resetDatabase();

        assertEquals(3, userRepository.count());
        assertTrue(userRepository.existsByUsername("admin"));
        assertTrue(userRepository.existsByUsername("user1"));
        assertTrue(userRepository.existsByUsername("report"));
        assertTrue(userRepository.findByUsername("report").orElseThrow().getRole().name().equals("VIEWER"));
    }
}
