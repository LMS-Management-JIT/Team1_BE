package com.lms.backend.service.impl;

import com.lms.backend.dto.request.QuizAnswerItem;
import com.lms.backend.dto.request.QuizQuestionRequest;
import com.lms.backend.dto.request.QuizSubmissionRequest;
import com.lms.backend.dto.response.*;
import com.lms.backend.entity.LessonProgressEntity;
import com.lms.backend.entity.QuizQuestionEntity;
import com.lms.backend.repository.LessonProgressRepository;
import com.lms.backend.repository.QuizQuestionRepository;
import com.lms.backend.service.IAuthService;
import com.lms.backend.service.IQuizQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuizQuestionServiceImpl implements IQuizQuestionService {

    private final QuizQuestionRepository quizQuestionRepository;
    
    // THÊM 2 DEPENDENCY ĐỂ KIỂM TRA QUYỀN VÀ TIẾN ĐỘ
    private final IAuthService authService;
    private final LessonProgressRepository lessonProgressRepository;

    @Override
    public QuizQuestionResponse create(QuizQuestionRequest request) {
        validateCorrectIndex(request);
        QuizQuestionEntity entity = QuizQuestionEntity.builder()
                .lessonId(request.getLessonId())
                .questionText(request.getQuestionText())
                .options(request.getOptions())
                .correctOptionIndex(request.getCorrectOptionIndex())
                .questionOrder(request.getQuestionOrder())
                .deleted(false)
                .build();
        return toFullResponse(quizQuestionRepository.save(entity));
    }

    @Override
    public QuizQuestionResponse update(String id, QuizQuestionRequest request) {
        QuizQuestionEntity entity = quizQuestionRepository.findById(id);
        if (entity == null) {
            throw new NoSuchElementException("Không tìm thấy câu hỏi");
        }
        validateCorrectIndex(request);
        entity.setLessonId(request.getLessonId());
        entity.setQuestionText(request.getQuestionText());
        entity.setOptions(request.getOptions());
        entity.setCorrectOptionIndex(request.getCorrectOptionIndex());
        entity.setQuestionOrder(request.getQuestionOrder());
        return toFullResponse(quizQuestionRepository.save(entity));
    }

    @Override
    public void delete(String id) {
        QuizQuestionEntity entity = quizQuestionRepository.findById(id);
        if (entity == null) {
            throw new NoSuchElementException("Không tìm thấy câu hỏi");
        }
        quizQuestionRepository.deleteById(id);
    }

    @Override
    public List<QuizQuestionResponse> getFullByLessonId(String lessonId) {
        return quizQuestionRepository.findByLessonId(lessonId)
                .stream()
                .map(this::toFullResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<QuizQuestionPublicResponse> getPublicByLessonId(String lessonId) {
        // KIỂM TRA BẢO MẬT: Xem user hiện tại đã pass bài này chưa?
        boolean hasCompleted = false;
        try {
            UserResponse currentUser = authService.getCurrentUser();
            if (currentUser != null && currentUser.getStudentId() != null) {
                LessonProgressEntity progress = lessonProgressRepository.findByStudentAndLesson(currentUser.getStudentId(), lessonId);
                if (progress != null && Boolean.TRUE.equals(progress.getCompleted())) {
                    hasCompleted = true; // Đã pass -> Cho phép xem đáp án
                }
            }
        } catch (Exception e) {
            // User chưa đăng nhập hoặc lỗi, mặc định là false
        }

        final boolean revealAnswer = hasCompleted;

        return quizQuestionRepository.findByLessonId(lessonId)
                .stream()
                .map(entity -> toPublicResponse(entity, revealAnswer))
                .collect(Collectors.toList());
    }

    @Override
    public QuizSubmissionResponse submit(QuizSubmissionRequest request) {
        List<QuizQuestionEntity> questions = quizQuestionRepository.findByLessonId(request.getLessonId());
        List<QuizAnswerResult> results = new ArrayList<>();

        int correctCount = 0;
        for (QuizAnswerItem answer : request.getAnswers()) {
            QuizQuestionEntity question = questions.stream()
                    .filter(q -> q.getId().equals(answer.getQuestionId()))
                    .findFirst()
                    .orElse(null);

            if (question == null) continue;

            boolean isCorrect = question.getCorrectOptionIndex() != null
                    && question.getCorrectOptionIndex().equals(answer.getSelectedOptionIndex());

            if (isCorrect) {
                correctCount++;
            }

            results.add(QuizAnswerResult.builder()
                    .questionId(question.getId())
                    .selectedOptionIndex(answer.getSelectedOptionIndex())
                    .correctOptionIndex(question.getCorrectOptionIndex())
                    .correct(isCorrect)
                    .build());
        }

        int total = questions.size();
        double scorePercent = total == 0 ? 0 : (correctCount * 100.0) / total;

        return QuizSubmissionResponse.builder()
                .correctCount(correctCount)
                .totalCount(total)
                .scorePercent(Math.round(scorePercent * 10) / 10.0)
                .results(results)
                .build();
    }

    private void validateCorrectIndex(QuizQuestionRequest request) {
        int optionCount = request.getOptions() == null ? 0 : request.getOptions().size();
        if (request.getCorrectOptionIndex() >= optionCount) {
            throw new IllegalArgumentException("correctOptionIndex vượt quá số lượng option");
        }
    }

    private QuizQuestionResponse toFullResponse(QuizQuestionEntity entity) {
        return QuizQuestionResponse.builder()
                .id(entity.getId())
                .lessonId(entity.getLessonId())
                .questionText(entity.getQuestionText())
                .options(entity.getOptions())
                .correctOptionIndex(entity.getCorrectOptionIndex())
                .questionOrder(entity.getQuestionOrder())
                .build();
    }

    private QuizQuestionPublicResponse toPublicResponse(QuizQuestionEntity entity, boolean revealAnswer) {
        return QuizQuestionPublicResponse.builder()
                .id(entity.getId())
                .questionText(entity.getQuestionText())
                .options(entity.getOptions())
                .questionOrder(entity.getQuestionOrder())
                // TRẢ VỀ ĐÁP ÁN NẾU ĐÃ PASS, KHÔNG THÌ NULL
                .correctOptionIndex(revealAnswer ? entity.getCorrectOptionIndex() : null)
                .build();
    }
}