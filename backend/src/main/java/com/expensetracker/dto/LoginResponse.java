package com.expensetracker.dto;

public class LoginResponse {

    private String message;
    private boolean success;
    private String token;
    private String email;

    public LoginResponse(String message, boolean success,
                         String token, String email) {
        this.message = message;
        this.success = success;
        this.token = token;
        this.email = email;
    }

    public String getMessage() {
        return message;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getToken() {
        return token;
    }

    public String getEmail() {
        return email;
    }
}