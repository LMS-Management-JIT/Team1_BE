package com.lms.backend.service.impl;

import com.lms.backend.dto.request.AIChatRequest;
import com.lms.backend.dto.response.AIChatResponse;
import com.lms.backend.entity.AccountEntity;
import com.lms.backend.entity.AiUsageEntity;
import com.lms.backend.entity.LessonEntity;
import com.lms.backend.repository.AccountRepository;
import com.lms.backend.repository.AiUsageRepository;
import com.lms.backend.repository.LessonRepository;
import com.lms.backend.service.IAIService;
import com.lms.backend.service.IStudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class AIServiceImpl implements IAIService {

    private final AiUsageRepository aiUsageRepository;
    private final AccountRepository accountRepository;
    private final IStudentService studentService;

    // Dùng để lấy nội dung bài học / bài tập làm context cho AI
    private final LessonRepository lessonRepository;

    @Value("${groq.api.url}")
    private String aiApiUrl;

    @Value("${groq.api.key}")
    private String apiKey;

    @Value("${groq.model}")
    private String model;

    @Override
    public AIChatResponse chat(AIChatRequest request) {
        AiUsageEntity usage;

        try {
            // Kiểm tra thông tin sử dụng AI (giới hạn 5 lượt / ngày)
            usage = aiUsageRepository.findByUserId(getAuthenticatedStudentId());

            if (usage.getUsedCount() >= usage.getLimit()) {
                return new AIChatResponse(
                        "Bạn đã vượt quá giới hạn hỏi AI trong ngày!",
                        0
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new AIChatResponse(
                    "Không thể kiểm tra thông tin sử dụng AI. Hãy thử lại sau.",
                    -1
            );
        }

        // Lấy nội dung bài học theo lessonId (nếu có)
        LessonEntity lesson = null;
        try {
            if (request.getLessonId() != null && !request.getLessonId().isBlank()) {
                lesson = lessonRepository.findById(request.getLessonId());
            }
        } catch (Exception e) {
            // Không chặn chat nếu lỗi lấy bài học, chỉ log để debug
            e.printStackTrace();
        }

        // Gửi yêu cầu tới Groq (OpenAI-compatible chat completions)
        String aiAnswer;
        try {
            RestTemplate restTemplate = new RestTemplate();

            // 1) System: mô tả vai trò trợ giảng
            ChatMessage systemMessage = new ChatMessage(
                    "system",
                    """
                    Bạn là trợ giảng lập trình trong một hệ thống LMS.
                    Nhiệm vụ của bạn:
                    - Giải thích nội dung bài học một cách dễ hiểu.
                    - Khi người dùng yêu cầu "tóm tắt", hãy tóm tắt ngắn gọn, có cấu trúc (ý chính, các bước quan trọng).
                    - Khi người dùng yêu cầu "hướng dẫn làm bài", hãy phân tích đề bài, gợi ý từng bước và đưa gợi ý, 
                      KHÔNG đưa đáp án hoàn chỉnh ngay lập tức, ưu tiên giúp học sinh tự suy nghĩ.
                    - Nếu câu hỏi không rõ, hãy hỏi lại để làm rõ yêu cầu.
                    """
            );

            // 2) Context: thông tin/bài học hiện tại (nếu có)
            ChatMessage contextMessage = null;
            if (lesson != null) {
                StringBuilder context = new StringBuilder();
                context.append("Thông tin bài học hiện tại:\n");
                if (lesson.getLessonName() != null) {
                    context.append("- Tên bài: ").append(lesson.getLessonName()).append("\n");
                }
                if (lesson.getDescription() != null) {
                    context.append("- Mô tả / đề bài: ").append(lesson.getDescription()).append("\n");
                }
                if (lesson.getContent() != null) {
                    context.append("- Nội dung chi tiết:\n").append(lesson.getContent()).append("\n");
                }

                context.append("Hãy luôn dựa vào nội dung trên để trả lời các câu hỏi liên quan tới bài này.");

                contextMessage = new ChatMessage("system", context.toString());
            }

            // 3) User: câu hỏi thực tế của học sinh
            ChatMessage userMessage = new ChatMessage("user", request.getMessage());

            // Ghép các message lại (có hoặc không có context)
            ChatMessage[] messages;
            if (contextMessage != null) {
                messages = new ChatMessage[]{systemMessage, contextMessage, userMessage};
            } else {
                messages = new ChatMessage[]{systemMessage, userMessage};
            }

            ChatCompletionRequest groqRequest = new ChatCompletionRequest(
                    model,
                    messages
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<ChatCompletionRequest> entity = new HttpEntity<>(groqRequest, headers);

            ChatCompletionResponse response = restTemplate.postForObject(
                    aiApiUrl,
                    entity,
                    ChatCompletionResponse.class
            );

            aiAnswer = extractAnswer(response);
            if (aiAnswer == null || aiAnswer.isBlank()) {
                aiAnswer = "Không nhận được phản hồi hợp lệ từ AI.";
            }

        } catch (HttpClientErrorException.TooManyRequests e) {
            // Lỗi 429 từ Groq: quá giới hạn phía provider
            e.printStackTrace();
            return new AIChatResponse(
                    "Hệ thống AI đang quá tải hoặc đã vượt giới hạn từ nhà cung cấp. Hãy thử lại sau ít phút.",
                    usage.getLimit() - usage.getUsedCount()
            );
        } catch (Exception e) {
            e.printStackTrace();
            return new AIChatResponse(
                    "Không thể kết nối với AI. Hãy thử lại sau.",
                    usage.getLimit() - usage.getUsedCount()
            );
        }

        // Cập nhật số lượt sử dụng AI
        try {
            usage.setUsedCount(usage.getUsedCount() + 1);
            aiUsageRepository.save(usage);
        } catch (Exception e) {
            e.printStackTrace();
            return new AIChatResponse(
                    "Đã có lỗi khi cập nhật số lượt sử dụng AI.",
                    usage.getLimit() - usage.getUsedCount()
            );
        }

        int remaining = usage.getLimit() - usage.getUsedCount();
        return new AIChatResponse(
                aiAnswer,
                Math.max(remaining, 0)
        );
    }

    private String getAuthenticatedStudentId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("Authentication required");
        }

        AccountEntity account = accountRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated account not found"));

        return studentService.findStudentIdByAccountId(account.getId());
    }

    @Override
    public String summarize(String lessonId) {
        // Tóm tắt bài học nhanh theo lessonId (chưa tính vào quota 5 lượt, nếu bạn muốn có thể tái sử dụng logic usage)
        LessonEntity lesson = null;
        try {
            if (lessonId != null && !lessonId.isBlank()) {
                lesson = lessonRepository.findById(lessonId);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "Không thể lấy dữ liệu bài học để tóm tắt.";
        }

        if (lesson == null) {
            return "Không tìm thấy bài học để tóm tắt.";
        }

        try {
            RestTemplate restTemplate = new RestTemplate();

            ChatMessage systemMessage = new ChatMessage(
                    "system",
                    """
                    Bạn là trợ giảng. Hãy tóm tắt bài học dưới đây thành 3–6 bullet point,
                    tập trung vào:
                    - Kiến thức chính
                    - Các bước / quy trình quan trọng
                    - Lưu ý / lỗi thường gặp (nếu có)
                    """
            );

            StringBuilder context = new StringBuilder();
            context.append("Tên bài: ").append(lesson.getLessonName()).append("\n");
            if (lesson.getDescription() != null) {
                context.append("Mô tả: ").append(lesson.getDescription()).append("\n");
            }
            if (lesson.getContent() != null) {
                context.append("Nội dung chi tiết:\n").append(lesson.getContent()).append("\n");
            }
//            if (lesson.getStarterCode() != null) {
//                context.append("Starter code:\n").append(lesson.getStarterCode()).append("\n");
//            }

            ChatMessage contextMessage = new ChatMessage("user", context.toString());

            ChatCompletionRequest groqRequest = new ChatCompletionRequest(
                    model,
                    new ChatMessage[]{systemMessage, contextMessage}
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<ChatCompletionRequest> entity = new HttpEntity<>(groqRequest, headers);

            ChatCompletionResponse response = restTemplate.postForObject(
                    aiApiUrl,
                    entity,
                    ChatCompletionResponse.class
            );

            String summary = extractAnswer(response);
            if (summary == null || summary.isBlank()) {
                return "Không nhận được bản tóm tắt hợp lệ từ AI.";
            }
            return summary;

        } catch (Exception e) {
            e.printStackTrace();
            return "Không thể kết nối với AI để tóm tắt bài học. Hãy thử lại sau.";
        }
    }

    // ====== Các class nội bộ map request/response của Groq (OpenAI style) ======

    /**
     * Request gửi lên /v1/chat/completions.
     */
    private static class ChatCompletionRequest {
        private String model;
        private ChatMessage[] messages;

        public ChatCompletionRequest() {
        }

        public ChatCompletionRequest(String model, ChatMessage[] messages) {
            this.model = model;
            this.messages = messages;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public ChatMessage[] getMessages() {
            return messages;
        }

        public void setMessages(ChatMessage[] messages) {
            this.messages = messages;
        }
    }

    private static class ChatMessage {
        private String role;
        private String content;

        public ChatMessage() {
        }

        public ChatMessage(String role, String content) {
            this.role = role;
            this.content = content;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }
    }

    /**
     * Response rút gọn từ Groq/OpenAI:
     * choices[0].message.content
     */
    private static class ChatCompletionResponse {
        private Choice[] choices;

        public Choice[] getChoices() {
            return choices;
        }

        public void setChoices(Choice[] choices) {
            this.choices = choices;
        }
    }

    private static class Choice {
        private ChatMessage message;

        public ChatMessage getMessage() {
            return message;
        }

        public void setMessage(ChatMessage message) {
            this.message = message;
        }
    }

    private String extractAnswer(ChatCompletionResponse response) {
        try {
            if (response == null || response.getChoices() == null || response.getChoices().length == 0) {
                return null;
            }
            ChatMessage msg = response.getChoices()[0].getMessage();
            return msg != null ? msg.getContent() : null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
