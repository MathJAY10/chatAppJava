package com.jay.auth.dto.request;

import jakarta.validation.constraints.NotBlank;

public class LogoutRequest {
    
    @NotBlank(message = "Refresh token cannot be blank")
    private String refreshToken;

    public LogoutRequest() {
    }

    public LogoutRequest(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
