package com.epam.finaltask.auth;

public class AuthenticationResponse {

    private final String accessToken;
    private final String tokenType;
    private final long expiresIn;
    private final String username;

    public AuthenticationResponse(String accessToken, String tokenType, long expiresIn, String username) {
        this.accessToken = accessToken;
        this.tokenType = tokenType;
        this.expiresIn = expiresIn;
        this.username = username;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public String getUsername() {
        return username;
    }
}
