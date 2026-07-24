package com.lms.backend.controller;

import com.lms.backend.dto.response.NotificationResponse;
import com.lms.backend.service.INotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class NotificationController {

    private final INotificationService notificationService;

    // Lấy danh sách thông báo của học viên, mới nhất trước — dùng cho dropdown chuông 🔔
    @GetMapping("/student/{studentId}")
    public List<NotificationResponse> getByStudent(
            @PathVariable String studentId,
            @RequestParam(defaultValue = "20") int limit) {

        return notificationService.getByStudentId(studentId, limit);
    }

    // Đếm số chưa đọc — dùng để hiện badge số trên icon chuông (thay số "5" cứng hiện tại)
    @GetMapping("/student/{studentId}/unread-count")
    public Map<String, Long> countUnread(@PathVariable String studentId) {
        return Map.of("count", notificationService.countUnread(studentId));
    }

    @PutMapping("/{id}/read")
    public void markAsRead(@PathVariable String id) {
        notificationService.markAsRead(id);
    }

    // Đánh dấu tất cả đã đọc — gọi khi người dùng mở dropdown
    @PutMapping("/student/{studentId}/read-all")
    public void markAllAsRead(@PathVariable String studentId) {
        notificationService.markAllAsRead(studentId);
    }
}
