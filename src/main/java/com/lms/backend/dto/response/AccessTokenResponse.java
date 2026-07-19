package com.lms.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor // Tạo constructor nhận đủ 5 tham số (gồm cả studentId)
@NoArgsConstructor  // Thêm cái này để tránh lỗi nếu các thư viện Jackson cần map JSON trống
public class AccessTokenResponse {
    private String accessToken;
    private long accessTokenTtlSeconds;
    private String username;
    private String role;
    private String studentId; // 1. Thêm trường studentId vào đây

    // 2. Cập nhật constructor 2 tham số (đang dùng ở hàm login)
    public AccessTokenResponse(String accessToken, long accessTokenTtlSeconds) {
        this.accessToken = accessToken;
        this.accessTokenTtlSeconds = accessTokenTtlSeconds;
    }

    // 3. Tạo thêm một constructor 3 tham số để dùng riêng cho hàm login mới
    public AccessTokenResponse(String accessToken, long accessTokenTtlSeconds, String studentId) {
        this.accessToken = accessToken;
        this.accessTokenTtlSeconds = accessTokenTtlSeconds;
        this.studentId = studentId;
    }
}