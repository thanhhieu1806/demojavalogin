package com.example.demo_login.dto;

// ===== LOGIN =====
public class Dto {

    public static class LoginRequest {
        private String username;
        private String password;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    public static class LoginResponse {
        private boolean success;
        private String message;
        private String role;
        private String username;

        public LoginResponse(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public LoginResponse(boolean success, String message, String role, String username) {
            this.success = success;
            this.message = message;
            this.role = role;
            this.username = username;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public String getRole() {
            return role;
        }

        public String getUsername() {
            return username;
        }
    }

    // ===== CREATE USER =====
    public static class CreateUserRequest {
        private String email;
        private String username;
        private String role;

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }
    }

    public static class CreateUserResponse {
        private boolean success;
        private String message;
        private boolean emailSent;
        private String tempPassword;
        private String email;
        private String username;

        public CreateUserResponse() {

        }

        public CreateUserResponse(boolean success, String message, boolean emailSent,
                String tempPassword, String email, String username) {
            this.success = success;
            this.message = message;
            this.emailSent = emailSent;
            this.tempPassword = tempPassword;
            this.email = email;
            this.username = username;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public boolean isEmailSent() {
            return emailSent;
        }

        public String getTempPassword() {
            return tempPassword;
        }

        public String getEmail() {
            return email;
        }

        public String getUsername() {
            return username;
        }
    }

    // ===== EDIT USER =====
    public static class EditUserRequest {
        private String email;
        private String role;
        private String status;
        private boolean resetCounter;

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public boolean isResetCounter() {
            return resetCounter;
        }

        public void setResetCounter(boolean resetCounter) {
            this.resetCounter = resetCounter;
        }
    }

    // ===== USER RESPONSE =====
    public static class UserResponse {
        private Long id;
        private String email;
        private String username;
        private String status;
        private String role;
        private int counterLogin;
        private String lastLoginDate;
        private String createdDate;
        private String updatedDate;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public int getCounterLogin() {
            return counterLogin;
        }

        public void setCounterLogin(int counterLogin) {
            this.counterLogin = counterLogin;
        }

        public String getLastLoginDate() {
            return lastLoginDate;
        }

        public void setLastLoginDate(String lastLoginDate) {
            this.lastLoginDate = lastLoginDate;
        }

        public String getCreatedDate() {
            return createdDate;
        }

        public void setCreatedDate(String createdDate) {
            this.createdDate = createdDate;
        }

        public String getUpdatedDate() {
            return updatedDate;
        }

        public void setUpdatedDate(String updatedDate) {
            this.updatedDate = updatedDate;
        }
    }
}
