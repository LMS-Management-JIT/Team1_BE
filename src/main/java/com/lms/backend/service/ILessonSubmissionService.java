package com.lms.backend.service;

import com.lms.backend.dto.response.LessonSubmissionResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ILessonSubmissionService {

    LessonSubmissionResponse submit(String studentId, String lessonId, MultipartFile file);

    LessonSubmissionResponse getLatestByStudentAndLesson(String studentId, String lessonId);

    List<LessonSubmissionResponse> getByStudentId(String studentId);
}
