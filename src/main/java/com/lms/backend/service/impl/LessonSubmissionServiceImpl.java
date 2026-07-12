package com.lms.backend.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.lms.backend.dto.response.LessonSubmissionResponse;
import com.lms.backend.entity.LessonSubmissionEntity;
import com.lms.backend.repository.LessonSubmissionRepository;
import com.lms.backend.service.ILessonSubmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LessonSubmissionServiceImpl implements ILessonSubmissionService {

    private final LessonSubmissionRepository submissionRepository;
    private final Cloudinary cloudinary;

    private static final long MAX_FILE_SIZE_BYTES = 20L * 1024 * 1024; // giới hạn 20MB / file

    @Override
    public LessonSubmissionResponse submit(String studentId, String lessonId, MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn file bài làm trước khi nộp");
        }

        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("File vượt quá dung lượng cho phép (tối đa 20MB)");
        }

        String safeFileName = file.getOriginalFilename() != null
                ? file.getOriginalFilename()
                : "bai-nop";

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", "submissions/" + lessonId + "/" + studentId,
                            // "auto" cho phép Cloudinary tự nhận diện ảnh/video/file thường
                            // (zip, pdf, docx, mã nguồn...) và xử lý đúng loại tương ứng
                            "resource_type", "auto",
                            "use_filename", true,
                            "unique_filename", true
                    )
            );

            LessonSubmissionEntity entity = LessonSubmissionEntity.builder()
                    .studentId(studentId)
                    .lessonId(lessonId)
                    .fileName(safeFileName)
                    .publicId((String) uploadResult.get("public_id"))
                    .secureUrl((String) uploadResult.get("secure_url"))
                    .fileSize(file.getSize())
                    .contentType(file.getContentType())
                    .deleted(false)
                    .submittedAt(LocalDateTime.now())
                    .build();

            LessonSubmissionEntity saved = submissionRepository.save(entity);

            return toResponse(saved);

        } catch (IOException e) {
            throw new RuntimeException("Không thể tải file lên Cloudinary", e);
        }
    }

    @Override
    public LessonSubmissionResponse getLatestByStudentAndLesson(String studentId, String lessonId) {

        LessonSubmissionEntity entity =
                submissionRepository.findLatestByStudentAndLesson(studentId, lessonId);

        return entity == null ? null : toResponse(entity);
    }

    @Override
    public List<LessonSubmissionResponse> getByStudentId(String studentId) {

        return submissionRepository.findByStudentId(studentId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private LessonSubmissionResponse toResponse(LessonSubmissionEntity entity) {

        return LessonSubmissionResponse.builder()
                .id(entity.getId())
                .studentId(entity.getStudentId())
                .lessonId(entity.getLessonId())
                .fileName(entity.getFileName())
                .fileSize(entity.getFileSize())
                .contentType(entity.getContentType())
                .downloadUrl(entity.getSecureUrl()) // URL vĩnh viễn, không cần tự sinh lại
                .submittedAt(entity.getSubmittedAt())
                .build();
    }
}
