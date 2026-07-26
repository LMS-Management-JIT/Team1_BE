package com.lms.backend.controller;

import com.lms.backend.entity.AccountEntity;
import com.lms.backend.repository.AccountRepository;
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
    private final AccountRepository accountRepository; // BỔ SUNG

    @GetMapping("/my")
    public ResponseEntity<List<Map<String, Object>>> getMyNotifications(Authentication authentication) {

        String email = authentication.getName();

        AccountEntity account = accountRepository.findByUsername(email)
                .orElseThrow(() -> new IllegalStateException("Account not found: " + email));
        String accountId = account.getId();
        List<Map<String, Object>> result = notificationService.getMyNotifications(accountId);
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{type}/{notificationDocId}/read")
    public ResponseEntity<Void> markAsRead(
            Authentication authentication,
            @PathVariable String type,
            @PathVariable String notificationDocId) {
        String accountId = extractAccountIdFromAuth(authentication);
        notificationService.markAsRead(accountId, type, notificationDocId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(Authentication authentication) {
        String accountId = extractAccountIdFromAuth(authentication);
        notificationService.markAllAsRead(accountId);
        return ResponseEntity.noContent().build();
    }

    // SỬA: token subject là email, cần lookup ngược ra accountId thật
    // (khớp path Firestore user_notifications/{accountId}/... mà Admin/Teacher đang ghi vào)
    private String extractAccountIdFromAuth(Authentication authentication) {
        String email = authentication.getName();
        AccountEntity account = accountRepository.findByUsername(email)
                .orElseThrow(() -> new IllegalStateException("Account not found: " + email));
        return account.getId();
    }
}