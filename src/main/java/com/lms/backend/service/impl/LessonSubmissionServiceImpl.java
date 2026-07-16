package com.lms.backend.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.lms.backend.dto.response.LessonSubmissionResponse;
import com.lms.backend.entity.LessonProgressEntity;
import com.lms.backend.entity.LessonSubmissionEntity;
import com.lms.backend.repository.LessonProgressRepository;
import com.lms.backend.repository.LessonSubmissionRepository;
import com.lms.backend.service.ILessonSubmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LessonSubmissionServiceImpl implements ILessonSubmissionService {

    private final LessonSubmissionRepository submissionRepository;
    private final LessonProgressRepository lessonProgressRepository;
    private final Cloudinary cloudinary;

    private static final long MAX_FILE_SIZE_BYTES = 20L * 1024 * 1024; // 20MB / file
    private static final Pattern DIACRITICS = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
    private static final Pattern UNSAFE_CHARS = Pattern.compile("[^a-zA-Z0-9-_]+");

    @Override
    public LessonSubmissionResponse submit(
            String studentId,
            String studentName,
            String topicId,
            String topicName,
            String lessonId,
            String lessonName,
            MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn file bài làm trước khi nộp");
        }

        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("File vượt quá dung lượng cho phép (tối đa 20MB)");
        }

        String safeFileName = file.getOriginalFilename() != null
                ? file.getOriginalFilename()
                : "bai-nop";

        // Nếu học viên đã từng nộp bài này trước đó -> xoá file cũ trên Cloudinary
        // và TÁI SỬ DỤNG cùng 1 document Firestore (ghi đè), không tạo bản ghi mới trùng lặp.
        LessonSubmissionEntity existing =
                submissionRepository.findLatestByStudentAndLesson(studentId, lessonId);

        if (existing != null && existing.getPublicId() != null) {
            deleteFromCloudinary(existing);
        }

        // Cấu trúc thư mục: {tên học viên}/{tên topic}/{tên bài tập} — dùng TÊN thật,
        // không dùng ID, để dễ tra cứu trực tiếp trên Cloudinary Dashboard.
        String folderName = "submissions/"
                + slugify(studentName != null ? studentName : studentId)
                + "/" + slugify(topicName != null ? topicName : topicId)
                + "/" + slugify(lessonName != null ? lessonName : lessonId);

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", folderName,
                            "resource_type", "auto",
                            "use_filename", true,
                            "unique_filename", true
                    )
            );

            LessonSubmissionEntity entity = LessonSubmissionEntity.builder()
                    .id(existing != null ? existing.getId() : null) // ghi đè cùng document nếu đã tồn tại
                    .studentId(studentId)
                    .lessonId(lessonId)
                    .fileName(safeFileName)
                    .publicId((String) uploadResult.get("public_id"))
                    .secureUrl((String) uploadResult.get("secure_url"))
                    // Cloudinary trả về loại THẬT đã tự nhận diện (image/video/raw) dù ta gửi "auto" —
                    // bắt buộc lưu lại để dùng đúng khi gọi destroy() sau này.
                    .resourceType((String) uploadResult.get("resource_type"))
                    .fileSize(file.getSize())
                    .contentType(file.getContentType())
                    .deleted(false)
                    .submittedAt(LocalDateTime.now())
                    .build();

            LessonSubmissionEntity saved = submissionRepository.save(entity);

            // TRIGGER: nộp bài thành công -> tự động đánh dấu hoàn thành tiến độ học tập,
            // không cần Frontend gọi thêm 1 request riêng tới /api/lesson-progress nữa.
            markLessonAsCompleted(studentId, lessonId);

            return toResponse(saved);

        } catch (IOException e) {
            throw new RuntimeException("Không thể tải file lên Cloudinary", e);
        }
    }

    private void markLessonAsCompleted(String studentId, String lessonId) {

        LessonProgressEntity existingProgress =
                lessonProgressRepository.findByStudentAndLesson(studentId, lessonId);

        LocalDateTime now = LocalDateTime.now();

        LessonProgressEntity progress = LessonProgressEntity.builder()
                .id(existingProgress != null ? existingProgress.getId() : null)
                .studentId(studentId)
                .lessonId(lessonId)
                .progress(100)
                .completed(true)
                .lastPosition(0)
                .completedAt(existingProgress != null && existingProgress.getCompletedAt() != null
                        ? existingProgress.getCompletedAt()
                        : now)
                .createdAt(existingProgress != null && existingProgress.getCreatedAt() != null
                        ? existingProgress.getCreatedAt()
                        : now)
                .updatedAt(now)
                .build();

        lessonProgressRepository.save(progress);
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

    @Override
    public void delete(String submissionId) {

        LessonSubmissionEntity entity = submissionRepository.findById(submissionId);

        if (entity == null) {
            throw new NoSuchElementException("Không tìm thấy bài nộp");
        }

        if (entity.getPublicId() != null) {
            deleteFromCloudinary(entity);
        }

        submissionRepository.deleteById(submissionId);
    }

    // Xoá file thật trên Cloudinary — PHẢI dùng đúng resource_type đã lưu lúc upload
    // (image/video/raw), KHÔNG được truyền "auto" vì API destroy không chấp nhận giá trị này.
    private void deleteFromCloudinary(LessonSubmissionEntity entity) {
        try {
            String resourceType = entity.getResourceType() != null ? entity.getResourceType() : "image";
            cloudinary.uploader().destroy(entity.getPublicId(), ObjectUtils.asMap("resource_type", resourceType));
        } catch (Exception e) {
            // Không chặn luồng chính (nộp bài mới / xoá bản ghi) nếu xoá file cũ thất bại
            System.out.println("Không thể xoá file trên Cloudinary (vẫn tiếp tục): " + e.getMessage());
        }
    }

    private LessonSubmissionResponse toResponse(LessonSubmissionEntity entity) {

        return LessonSubmissionResponse.builder()
                .id(entity.getId())
                .studentId(entity.getStudentId())
                .lessonId(entity.getLessonId())
                .fileName(entity.getFileName())
                .fileSize(entity.getFileSize())
                .contentType(entity.getContentType())
                .downloadUrl(entity.getSecureUrl())
                .submittedAt(entity.getSubmittedAt())
                .build();
    }

    // Chuẩn hoá tên (học viên/topic/bài tập) thành dạng an toàn cho tên thư mục Cloudinary
    // (bỏ dấu tiếng Việt, khoảng trắng -> gạch dưới, loại ký tự đặc biệt)
    private String slugify(String input) {
        String noDiacritics = DIACRITICS.matcher(Normalizer.normalize(input, Normalizer.Form.NFD)).replaceAll("");
        String replaced = noDiacritics.replace('đ', 'd').replace('Đ', 'D').trim().replaceAll("\\s+", "_");
        String cleaned = UNSAFE_CHARS.matcher(replaced).replaceAll("");
        return cleaned.isEmpty() ? "unknown" : cleaned;
    }
}