package com.example.demo_login.service;

import com.example.demo_login.dto.Dto;
import com.example.demo_login.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:adduserfallback;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class UserServiceAddUserFallbackTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @MockBean
    private EmailService emailService;

    @Test
    void addUserStillSucceedsWhenEmailCannotBeSent() {
        when(emailService.sendNewAccountPassword(anyString(), anyString(), anyString())).thenReturn(false);

        Dto.CreateUserRequest req = new Dto.CreateUserRequest();
        req.setEmail("fallback@example.com");
        req.setUsername("fallbackuser");
        req.setRole("USER");

        Dto.CreateUserResponse result = userService.addUser(req);

        assertTrue(result.isSuccess());
        assertTrue(result.getMessage().contains("Khong gui duoc email"));
        assertTrue(result.getMessage().contains("mat khau tam"));
        assertTrue(result.getTempPassword() != null && !result.getTempPassword().isBlank());
        assertTrue(userRepository.existsByUsername("fallbackuser"));
    }
}
