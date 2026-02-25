package com.example.icarservice.Models;

import com.google.gson.annotations.SerializedName;

public class LoginResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private LoginData data;

    public static class LoginData {
        @SerializedName("userId")
        private int userId;

        @SerializedName("username")
        private String username;

        @SerializedName("email")
        private String email;

        @SerializedName("phone")
        private String phone;

        @SerializedName("role")
        private String role;

        @SerializedName("isEmailVerified")
        private boolean isEmailVerified;

        @SerializedName("token")
        private String token;

        @SerializedName("needVerification")
        private boolean needVerification;

        // Геттеры
        public int getUserId() { return userId; }
        public String getUsername() { return username; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
        public String getRole() { return role; }
        public boolean isEmailVerified() { return isEmailVerified; }
        public String getToken() { return token; }
        public boolean isNeedVerification() { return needVerification; }

        // Сеттеры
        public void setUserId(int userId) { this.userId = userId; }
        public void setUsername(String username) { this.username = username; }
        public void setEmail(String email) { this.email = email; }
        public void setPhone(String phone) { this.phone = phone; }
        public void setRole(String role) { this.role = role; }
        public void setEmailVerified(boolean emailVerified) { isEmailVerified = emailVerified; }
        public void setToken(String token) { this.token = token; }
        public void setNeedVerification(boolean needVerification) { this.needVerification = needVerification; }
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public LoginData getData() { return data; }

    public void setSuccess(boolean success) { this.success = success; }
    public void setMessage(String message) { this.message = message; }
    public void setData(LoginData data) { this.data = data; }
}