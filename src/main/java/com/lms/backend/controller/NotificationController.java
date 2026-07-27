package com.lms.backend.controller;

import com.lms.backend.dto.response.NotificationResponse;
import com.lms.backend.entity.AccountEntity;
import com.lms.backend.repository.AccountRepository;
import com.lms.backend.service.INotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class NotificationController {

    private final INotificationService notificationService;
    private final AccountRepository accountRepository;

    // ==========================================
    // 1. LUỒNG DÙNG AUTHENTICATION (ACCOUNT ID)
    // ==========================================

    @GetMapping("/my")
    public ResponseEntity<List<Map<String, Object>>> getMyNotifications(Authentication authentication) {
        String accountId = extractAccountIdFromAuth(authentication);
        List<Map<String, Object>> result = notificationService.getMyNotifications(accountId);
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{type}/{notificationDocId}/read")
    public ResponseEntity<Void> markAsReadByType(
            Authentication authentication,
            @PathVariable String type,
            @PathVariable String notificationDocId) {
        String accountId = extractAccountIdFromAuth(authentication);
        notificationService.markAsRead(accountId, type, notificationDocId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/read-all")
    public ResponseEntity<Void> markAllAsReadByAccount(Authentication authentication) {
        String accountId = extractAccountIdFromAuth(authentication);
        notificationService.markAllAsReadByAccount(accountId);
        return ResponseEntity.noContent().build();
    }


    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<NotificationResponse>> getByStudent(
            @PathVariable String studentId,
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(notificationService.getByStudentId(studentId, limit));
    }

    @GetMapping("/student/{studentId}/unread-count")
    public ResponseEntity<Map<String, Long>> countUnread(@PathVariable String studentId) {
        return ResponseEntity.ok(Map.of("count", notificationService.countUnread(studentId)));
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<Void> markAsReadById(@PathVariable String id) {
        notificationService.markAsRead(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/student/{studentId}/read-all")
    public ResponseEntity<Void> markAllAsReadByStudent(@PathVariable String studentId) {
        notificationService.markAllAsRead(studentId);
        return ResponseEntity.noContent().build();
    }

    private String extractAccountIdFromAuth(Authentication authentication) {
        String email = authentication.getName();
        AccountEntity account = accountRepository.findByUsername(email)
                .orElseThrow(() -> new IllegalStateException("Account not found: " + email));
        return account.getId();
    }
}