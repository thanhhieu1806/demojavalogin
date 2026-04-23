package com.example.demo_login.controller;

import com.example.demo_login.dto.Dto;
import com.example.demo_login.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    // = LOGIN 
    @PostMapping("/login")
    public ResponseEntity<Dto.LoginResponse> login(@RequestBody Dto.LoginRequest req) {
        Dto.LoginResponse res = userService.login(req.getUsername(), req.getPassword());
        HttpStatus status = res.isSuccess() ? HttpStatus.OK : HttpStatus.UNAUTHORIZED;
        return ResponseEntity.status(status).body(res);
    }

    // ===== LIST USERS =====
    @GetMapping("/users")
    public ResponseEntity<List<Dto.UserResponse>> getUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    // ===== DETAIL USER =====
    @GetMapping("/users/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id) {
        Dto.UserResponse user = userService.getUserById(id);
        if (user == null)
            return ResponseEntity.notFound().build();
        return ResponseEntity.ok(user);
    }

    // ===== ADD USER =====
    @PostMapping("/users")
    public ResponseEntity<Dto.CreateUserResponse> addUser(@RequestBody Dto.CreateUserRequest req) {
        Dto.CreateUserResponse result = userService.addUser(req);
        boolean ok = result.isSuccess();
        return ResponseEntity.status(ok ? HttpStatus.CREATED : HttpStatus.BAD_REQUEST).body(result);
    }

    // ===== EDIT USER =====
    @PutMapping("/users/{id}")
    public ResponseEntity<Map<String, String>> editUser(
            @PathVariable Long id,
            @RequestBody Dto.EditUserRequest req) {
        Map<String, String> result = userService.editUser(id, req);
        boolean ok = "true".equals(result.get("success"));
        return ResponseEntity.status(ok ? HttpStatus.OK : HttpStatus.BAD_REQUEST).body(result);
    }

    // ===== DELETE USER (soft delete) =====
    @DeleteMapping("/users/{id}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Long id) {
        Map<String, String> result = userService.deleteUser(id);
        return ResponseEntity.ok(result);
    }

    // ===== UNLOCK USER =====
    @PatchMapping("/users/{id}/unlock")
    public ResponseEntity<Map<String, String>> unlockUser(@PathVariable Long id) {
        Map<String, String> result = userService.unlockUser(id);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/admin/reset")
    public ResponseEntity<Map<String, String>> resetDatabase() {
        Map<String, String> result = userService.resetDatabase();
        return ResponseEntity.ok(result);
    }

    // ===== STATUS CHECK =====
    @GetMapping("/status")
    public Map<String, String> status() {
        Map<String, String> res = new HashMap<>();
        res.put("status", "Application is running successfully");
        res.put("timestamp", new Date().toString());
        return res;
    }
}
