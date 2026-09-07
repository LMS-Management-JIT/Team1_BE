package com.lms.backend.event;

import com.google.cloud.firestore.DocumentSnapshot;
import com.lms.backend.entity.CourseProgressEntity;
import com.lms.backend.repository.CourseProgressRepository;
import com.lms.backend.repository.DashboardRepository;
import com.lms.backend.repository.RankRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserActivityConsumer {

    private final RankRepository rankRepository;
    private final DashboardRepository dashboardRepository;
    private final CourseProgressRepository courseProgressRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @KafkaListener(topics = "user-activity-events", groupId = "lms-activity-group")
    public void consume(UserActivityEvent event) {
        log.info("🔥 [KAFKA] Đang xử lý ngầm tiến độ & XP cho học viên: {}", event.getStudentId());
        try {
            // 1. CỘNG ĐIỂM XP NGẦM
            if (event.getXpEarned() > 0) {
                rankRepository.addXp(event.getStudentId(), event.getXpEarned(), event.getLessonId());

                // 🚀 BẮN WEBSOCKET TỚI TRANG RANK: Báo cho mọi người biết bảng xếp hạng vừa thay đổi!
                messagingTemplate.convertAndSend("/topic/ranks", "RANK_UPDATED");
            }

            // 2. TÍNH LẠI % TIẾN ĐỘ KHÓA HỌC NGẦM
            if (event.getCourseId() != null && !event.getCourseId().isBlank()) {
                recalculateAndSaveCourseProgress(event.getStudentId(), event.getCourseId());
            }

        } catch (Exception e) {
            log.error("❌ [KAFKA ERROR] Lỗi khi xử lý UserActivityEvent", e);
        }
    }

    // Tái sử dụng logic tính toán từ Dashboard của bạn
    private void recalculateAndSaveCourseProgress(String studentId, String courseId) throws Exception {
        Set<String> lessonIds = new LinkedHashSet<>();
        for (String moduleId : dashboardRepository.findModuleIdsByCourseId(courseId)) {
            for (String topicId : dashboardRepository.findTopicIdsByModuleId(moduleId)) {
                lessonIds.addAll(dashboardRepository.findLessonIdsByTopicId(topicId));
            }
        }
        if (lessonIds.isEmpty()) return;

        int completedLessons = 0;
        for (String lessonId : lessonIds) {
            DocumentSnapshot progressDoc = dashboardRepository.findLessonProgress(studentId, lessonId);
            if (progressDoc != null && progressDoc.exists() && Boolean.TRUE.equals(progressDoc.getBoolean("completed"))) {
                completedLessons++;
            }
        }

        int progress = Math.round(completedLessons * 100f / lessonIds.size());

        // Lưu vào bảng course_progress trên Firebase
        CourseProgressEntity entity = courseProgressRepository.findByStudentAndCourse(studentId, courseId);
        if (entity == null) {
            entity = CourseProgressEntity.builder().studentId(studentId).courseId(courseId).build();
        }
        entity.setProgress(progress);
        entity.setTotalLessons(lessonIds.size());
        entity.setCompletedLessons(completedLessons);
        entity.setUpdatedAt(LocalDateTime.now());

        courseProgressRepository.saveOrUpdate(entity);
        log.info("✅ [KAFKA] Tính xong: {}% cho khóa {}", progress, courseId);
    }
}