package com.lms.backend.service.impl;

import com.lms.backend.dto.request.LessonProgressRequest;
import com.lms.backend.dto.response.LessonProgressResponse;
import com.lms.backend.entity.LessonEntity;
import com.lms.backend.entity.LessonProgressEntity;
import com.lms.backend.entity.NotificationEntity;
import com.lms.backend.entity.NotificationType;
import com.lms.backend.kafka.LessonEventProducer;
import com.lms.backend.kafka.event.LessonCompletedEvent;
import com.lms.backend.mapper.LessonProgressMapper;
import com.lms.backend.repository.LessonProgressRepository;
import com.lms.backend.repository.LessonRepository;
import com.lms.backend.repository.NotificationRepository;
import com.lms.backend.service.ILessonProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LessonProgressServiceImpl implements ILessonProgressService {

    private final LessonProgressRepository lessonProgressRepository;
    private final LessonProgressMapper lessonProgressMapper;
    private final LessonRepository lessonRepository;
    private final NotificationRepository notificationRepository;
    private final LessonEventProducer lessonEventProducer;

    @Override
    public LessonProgressResponse createLessonProgress(
            LessonProgressRequest request) {

        LessonProgressEntity entity = lessonProgressMapper.toEntity(request);

        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());

        if (Boolean.TRUE.equals(request.getCompleted())) {
            entity.setCompletedAt(LocalDateTime.now());
        }
        LessonProgressEntity saved = lessonProgressRepository.save(entity);

        if (Boolean.TRUE.equals(request.getCompleted())) {
            notifyLessonCompleted(saved.getStudentId(), saved.getLessonId());
            publishLessonCompleted(saved);
        }

        return lessonProgressMapper.toResponse(saved);
    }

    @Override
    public LessonProgressResponse getLessonProgressById(
            String progressId) {

        LessonProgressEntity entity =
                lessonProgressRepository.findById(progressId);

        if (entity == null) {
            throw new RuntimeException("Lesson progress not found");
        }

        return lessonProgressMapper.toResponse(entity);
    }

    @Override
    public List<LessonProgressResponse> getAllLessonProgress() {

        return lessonProgressRepository.findAll()
                .stream()
                .map(lessonProgressMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<LessonProgressResponse> getByStudentId(
            String studentId) {

        return lessonProgressRepository.findByStudentId(studentId)
                .stream()
                .map(lessonProgressMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public LessonProgressResponse getByStudentAndLesson(
            String studentId,
            String lessonId) {

        LessonProgressEntity entity =
                lessonProgressRepository.findByStudentAndLesson(studentId, lessonId);

        if (entity == null) {
            return null;
        }

        return lessonProgressMapper.toResponse(entity);
    }

    @Override
    public LessonProgressResponse updateLessonProgress(
            String progressId,
            LessonProgressRequest request) {

        LessonProgressEntity entity =
                lessonProgressRepository.findById(progressId);

        if (entity == null) {
            throw new RuntimeException("Lesson progress not found");
        }

        boolean isFirstTimeCompleted = Boolean.TRUE.equals(request.getCompleted())
                && entity.getCompletedAt() == null;

        lessonProgressMapper.updateEntityFromRequest(request, entity);
        if (Boolean.TRUE.equals(request.getCompleted())
                && entity.getCompletedAt() == null) {
            entity.setCompletedAt(LocalDateTime.now());
        }
        LessonProgressEntity updated =
                lessonProgressRepository.save(entity);

        if (isFirstTimeCompleted) {
            notifyLessonCompleted(updated.getStudentId(), updated.getLessonId());
            publishLessonCompleted(updated);
        }

        return lessonProgressMapper.toResponse(updated);
    }

    @Override
    public void deleteLessonProgress(String progressId) {

        lessonProgressRepository.deleteById(progressId);
    }

    private void publishLessonCompleted(LessonProgressEntity progress) {
        LessonCompletedEvent event = new LessonCompletedEvent(
                UUID.randomUUID().toString(),
                progress.getStudentId(),
                progress.getLessonId(),
                progress.getCompletedAt()
        );

        lessonEventProducer.sendLessonCompleted(event);
    }

    private void notifyLessonCompleted(String studentId, String lessonId) {
        if (studentId == null || lessonId == null) {
            return;
        }

        try {
            LessonEntity lesson;
            try {
                lesson = lessonRepository.findById(lessonId);
            } catch (Exception e) {
                lesson = null;
            }

            if (lesson == null || lesson.getLessonName() == null || lesson.getLessonName().isBlank()) {
                return;
            }

            NotificationEntity notification = NotificationEntity.builder()
                    .studentId(studentId)
                    .type(NotificationType.LESSON_COMPLETED)
                    .title("Đã hoàn thành: " + lesson.getLessonName())
                    .message("Bạn vừa hoàn thành xong bài học này. Tiếp tục phát huy nhé!")
                    .refId(lessonId)
                    .isRead(false)
                    .createdAt(LocalDateTime.now())
                    .build();

            notificationRepository.save(notification);

        } catch (Exception e) {
            System.err.println("Không thể tạo thông báo LESSON_COMPLETED cho " + studentId + ": " + e.getMessage());
        }
    }
}
