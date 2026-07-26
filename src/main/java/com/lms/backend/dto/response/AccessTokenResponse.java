package com.lms.backend.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AccessTokenResponse {
    private String accessToken;
    private long accessTokenTtlSeconds;
    private String username;
    private String role;
    private String studentId;
    private String oneSignalHash;

    public AccessTokenResponse(String accessToken, long accessTokenTtlSeconds) {
        this.accessToken = accessToken;
        this.accessTokenTtlSeconds = accessTokenTtlSeconds;
    }

    public AccessTokenResponse(String accessToken, long accessTokenTtlSeconds, String studentId) {
        this.accessToken = accessToken;
        this.accessTokenTtlSeconds = accessTokenTtlSeconds;
        this.studentId = studentId;
    }

    public AccessTokenResponse(String accessToken, long accessTokenTtlSeconds, String username, String role, String studentId) {
        this.accessToken = accessToken;
        this.accessTokenTtlSeconds = accessTokenTtlSeconds;
        this.username = username;
        this.role = role;
        this.studentId = studentId;
    }
}