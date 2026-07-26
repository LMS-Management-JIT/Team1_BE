package com.lms.backend.controller;

import com.lms.backend.service.impl.NotificationServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@CrossOrigin("*")
public class NotificationController {

    private final NotificationServiceImpl notificationService;

    // FE Student gọi API này (kèm token) để lấy danh sách cái chuông
    @GetMapping("/my")
    public ResponseEntity<List<Map<String, Object>>> getMyNotifications(Authentication authentication) {
        // Lấy accountId từ Token (Tùy theo cấu hình JwtFilter của bạn, có thể custom lại cách lấy)
        String accountId = extractAccountIdFromAuth(authentication);

        return ResponseEntity.ok(notificationService.getMyNotifications(accountId));
    }

    private String extractAccountIdFromAuth(Authentication authentication) {
        // Ví dụ: Nếu bạn lưu accountId trong username của token
        return authentication.getName();
    }
}