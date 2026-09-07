package com.lms.backend.service;

import com.lms.backend.dto.response.LessonSubmissionResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ILessonSubmissionService {

    LessonSubmissionResponse submit(
            String studentId,
            String studentName,
            String topicId,
            String topicName,
            String lessonId,
            String lessonName,
            MultipartFile file
    );

    LessonSubmissionResponse getLatestByStudentAndLesson(String studentId, String lessonId);

    List<LessonSubmissionResponse> getByStudentId(String studentId);

    void delete(String submissionId);
}