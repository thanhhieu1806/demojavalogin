package com.example.demo_login.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class SpaController {

    @GetMapping({
            "/",
            "/login",
            "/dashboard", 
            "/users",
            "/users/**",
            "/profile",
            "/settings"
    })
    public String forward() {
        return "forward:/index.html";
    }
}