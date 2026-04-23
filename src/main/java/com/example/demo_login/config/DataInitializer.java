package com.example.demo_login.config;

import com.example.demo_login.repository.UserRepository;
import com.example.demo_login.service.DefaultUserSeeder;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDefaultUsers(UserRepository userRepository, DefaultUserSeeder defaultUserSeeder) {
        return args -> defaultUserSeeder.seedIfEmpty(userRepository);
    }
}
