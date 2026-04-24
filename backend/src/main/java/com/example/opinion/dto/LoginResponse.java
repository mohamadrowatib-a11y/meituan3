package com.example.opinion.dto;

public class LoginResponse {
    private boolean success;
    private String token;
    private String username;
    private String role;
    private String displayName;
    private String message;

    public LoginResponse() {
    }

    public LoginResponse(boolean success, String token, String username, String role, String displayName, String message) {
        this.success = success;
        this.token = token;
        this.username = username;
        this.role = role;
        this.displayName = displayName;
        this.message = message;
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
