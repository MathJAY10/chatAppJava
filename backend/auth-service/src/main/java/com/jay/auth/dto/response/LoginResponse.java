package com.jay.auth.dto.response;

public class LoginResponse {

    private String accessToken;
    private Long userId;
    private String name;

    public LoginResponse() {
    }

    public LoginResponse(String accessToken, Long userId, String name) {
        this.accessToken = accessToken;
        this.userId = userId;
        this.name = name;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
