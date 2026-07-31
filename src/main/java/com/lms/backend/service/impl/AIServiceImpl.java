package com.lms.backend.service.impl;

import com.lms.backend.dto.request.AIChatHistoryMessage;
import com.lms.backend.dto.request.AIChatRequest;
import com.lms.backend.dto.request.AIVideoAnalysisRequest;
import com.lms.backend.dto.response.AIChatResponse;
import com.lms.backend.dto.response.AIUsageResponse;
import com.lms.backend.dto.response.AIVideoAnalysisResponse;
import com.lms.backend.entity.AccountEntity;
import com.lms.backend.entity.AiUsageEntity;
import com.lms.backend.entity.LessonEntity;
import com.lms.backend.repository.AccountRepository;
import com.lms.backend.repository.AiUsageRepository;
import com.lms.backend.repository.LessonRepository;
import com.lms.backend.service.IAIService;
import com.lms.backend.service.IStudentService;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.net.URI;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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

    @Value("${cloudinary.cloud-name}")
    private String cloudinaryCloudName;

    @Override
    public AIChatResponse chat(AIChatRequest request) {
        AiUsageEntity usage;

        try {
            // Kiểm tra thông tin sử dụng AI (giới hạn 5 lượt / ngày)
            if (request.getTopicId() == null || request.getTopicId().isBlank()) {
                return new AIChatResponse("Không xác định được chương học hiện tại.", -1);
            }
            usage = aiUsageRepository.findByUserAndTopic(
                    getAuthenticatedStudentId(),
                    request.getTopicId()
            );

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

        if (lesson != null && lesson.getVideoUrl() != null && !lesson.getVideoUrl().isBlank()) {
            int remaining = Math.max(0, usage.getLimit() - usage.getUsedCount());
            if (lesson.getVideoRelevant() == null) {
                return new AIChatResponse(
                        "Mình chưa phân tích xong nội dung video nên chưa thể tóm tắt chính xác. "
                                + "Vui lòng chờ trạng thái đọc video hoàn tất rồi thử lại.",
                        remaining
                );
            }
            if (Boolean.FALSE.equals(lesson.getVideoRelevant())) {
                String reason = lesson.getVideoAnalysisReason();
                return new AIChatResponse(
                        "Video này không phù hợp với tiêu đề bài học"
                                + (reason == null || reason.isBlank() ? "." : ": " + reason)
                                + " Vì vậy mình không thể tóm tắt video thành nội dung bài học.",
                        remaining
                );
            }
        }

        // Gửi yêu cầu tới Groq (OpenAI-compatible chat completions)
        String aiAnswer;
        try {
            RestTemplate restTemplate = new RestTemplate();

            // 1) System: mô tả vai trò trợ giảng
            ChatMessage systemMessage = new ChatMessage(
                    "system",
                    """
                    Bạn là trợ giảng lập trình trong hệ thống LMS dành cho học viên Việt Nam.
                    Quy tắc bắt buộc:
                    - Chỉ dùng dữ liệu bài học được cung cấp làm nguồn sự thật chính. Không tự đổi sang ngôn ngữ lập trình hoặc chủ đề khác.
                    - Trả lời bằng tiếng Việt tự nhiên, đúng trọng tâm câu hỏi, không mở đầu dài dòng.
                    - Nếu tóm tắt: nêu mục tiêu, 3-6 ý chính và một lưu ý quan trọng; không chép nguyên văn cả bài.
                    - Nếu giải thích: dùng từ đơn giản và ví dụ ngắn bám đúng ngôn ngữ lập trình của bài.
                    - Nếu hướng dẫn bài tập: phân tích và gợi ý từng bước trước; không đưa toàn bộ đáp án ngay trừ khi học viên yêu cầu rõ.
                    - Hiểu câu hỏi nối tiếp dựa trên lịch sử hội thoại.
                    - Nếu nội dung bài không đủ để trả lời, nói rõ điều đó thay vì bịa.
                    """
            );

            // 2) Context: thông tin/bài học hiện tại (nếu có)
            ChatMessage contextMessage = null;
            if (lesson != null) {
                String normalizedQuestion = request.getMessage() == null
                        ? ""
                        : request.getMessage().toLowerCase();
                boolean hasVideo = lesson.getVideoUrl() != null && !lesson.getVideoUrl().isBlank();
                boolean asksForSummary = normalizedQuestion.contains("tóm tắt")
                        || normalizedQuestion.contains("tom tat");
                boolean asksAboutVideo = normalizedQuestion.contains("video")
                        || normalizedQuestion.contains("bài giảng")
                        || normalizedQuestion.contains("bai giang")
                        || (hasVideo && asksForSummary);
                StringBuilder context = new StringBuilder();
                context.append(asksAboutVideo
                        ? "Nguồn sự thật duy nhất để trả lời câu hỏi về video:\n"
                        : "Thông tin bài học hiện tại:\n");
                if (lesson.getLessonName() != null) {
                    context.append("- Tên bài: ").append(lesson.getLessonName()).append("\n");
                }
                if (!asksAboutVideo && lesson.getDescription() != null) {
                    context.append("- Mô tả / đề bài: ").append(stripHtml(lesson.getDescription())).append("\n");
                }
                if (!asksAboutVideo && lesson.getContent() != null) {
                    context.append("- Nội dung chi tiết:\n").append(stripHtml(lesson.getContent())).append("\n");
                }
                if (Boolean.FALSE.equals(lesson.getVideoRelevant())) {
                    context.append("- CẢNH BÁO: Video không phù hợp với tiêu đề bài học. ")
                            .append(lesson.getVideoAnalysisReason() == null ? "" : lesson.getVideoAnalysisReason())
                            .append("\nKhi người học hỏi về video, phải thông báo video không hợp lệ và không suy diễn nội dung.\n");
                } else if (Boolean.TRUE.equals(lesson.getVideoRelevant())) {
                    if (lesson.getVideoSummary() != null) {
                        context.append("- Tóm tắt nội dung video: ").append(lesson.getVideoSummary()).append("\n");
                    }
                    if (lesson.getVideoExtractedText() != null) {
                        context.append("- Chữ trích xuất từ các slide:\n")
                                .append(lesson.getVideoExtractedText()).append("\n");
                    }
                    if (asksAboutVideo) {
                        context.append("""
                                - Chỉ trả lời từ tóm tắt và chữ trích xuất trong video ở trên.
                                - Không bổ sung kiến thức từ tên, mô tả hay nội dung bài học.
                                - Nếu dữ liệu video không đề cập một ý thì nói rõ video không cung cấp ý đó.
                                """);
                        if (asksForSummary) {
                            context.append("""
                                    - Đây là yêu cầu TÓM TẮT VIDEO. Không được chỉ trả lời một câu nhắc lại tiêu đề.
                                    - Trình bày rõ: (1) mục tiêu bài giảng, (2) 3-6 ý chính,
                                      (3) cú pháp hoặc ví dụ xuất hiện trong video nếu đọc được,
                                      và (4) một lưu ý quan trọng.
                                    - Độ dài khoảng 120-220 từ, dễ đọc và bám sát dữ liệu video.
                                    """);
                        }
                    }
                }

                context.append("Không được nhầm nội dung này với bài học hoặc ngôn ngữ lập trình khác.");

                contextMessage = new ChatMessage("system", context.toString());
            }

            // 3) User: câu hỏi thực tế của học sinh
            ChatMessage userMessage = new ChatMessage("user", request.getMessage());

            List<ChatMessage> messages = new ArrayList<>();
            messages.add(systemMessage);
            if (contextMessage != null) {
                messages.add(contextMessage);
            }
            if (request.getHistory() != null) {
                request.getHistory().stream()
                        .filter(item -> item != null && item.getContent() != null)
                        .skip(Math.max(0, request.getHistory().size() - 8L))
                        .forEach(item -> messages.add(toHistoryMessage(item)));
            }
            messages.add(userMessage);

            ChatCompletionRequest groqRequest = new ChatCompletionRequest(
                    model,
                    messages.toArray(ChatMessage[]::new)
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


    @Override
    public AIUsageResponse getUsage(String topicId) {
        AiUsageEntity usage = aiUsageRepository.findByUserAndTopic(
                getAuthenticatedStudentId(),
                topicId
        );
        return new AIUsageResponse(
                usage.getLimit(),
                Math.max(usage.getLimit() - usage.getUsedCount(), 0)
        );
    }

    private ChatMessage toHistoryMessage(AIChatHistoryMessage item) {
        String role = "assistant".equals(item.getRole()) ? "assistant" : "user";
        return new ChatMessage(role, item.getContent());
    }

    private String stripHtml(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replaceAll("(?i)<br\\s*/?>", "\n")
                .replaceAll("(?i)</(p|li|h[1-6]|pre)>", "\n")
                .replaceAll("<[^>]+>", " ")
                .replace("&nbsp;", " ")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&amp;", "&")
                .replaceAll("[ \\t]+", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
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
    public AIVideoAnalysisResponse analyzeVideo(AIVideoAnalysisRequest request) {
        if (request == null || request.getLessonId() == null || request.getLessonId().isBlank()) {
            throw new IllegalArgumentException("lessonId is required");
        }

        LessonEntity lesson = lessonRepository.findById(request.getLessonId());
        if (lesson == null) {
            throw new IllegalArgumentException("Lesson not found");
        }
        if ("READY_V2".equals(lesson.getVideoAnalysisStatus())
                && lesson.getVideoRelevant() != null
                && ((lesson.getVideoSummary() != null && !lesson.getVideoSummary().isBlank())
                    || (lesson.getVideoAnalysisReason() != null && !lesson.getVideoAnalysisReason().isBlank()))) {
            return new AIVideoAnalysisResponse(
                    "READY", lesson.getVideoRelevant(), lesson.getVideoSummary(),
                    lesson.getVideoExtractedText(), lesson.getVideoAnalysisReason()
            );
        }

        List<String> frames = request.getFrames() == null
                ? List.of()
                : request.getFrames().stream()
                    .filter(frame -> frame != null && frame.startsWith("data:image/"))
                    .limit(3)
                    .toList();
        if (frames.isEmpty() && lesson.getVideoUrl() != null && !lesson.getVideoUrl().isBlank()) {
            if (lesson.getVideoUrl().contains("res.cloudinary.com")
                    && lesson.getVideoUrl().contains("/video/upload/")) {
                frames = cloudinaryFrameUrls(lesson.getVideoUrl());
            } else {
                frames = cloudinaryFetchFrameUrls(lesson.getVideoUrl());
            }
        }
        if (frames.isEmpty()) {
            throw new IllegalArgumentException("At least one video frame is required");
        }

        try {
            List<Map<String, Object>> content = new ArrayList<>();
            content.add(Map.of(
                    "type", "text",
                    "text", """
                            Phân tích các khung hình lấy từ cùng một video bài học.
                            Tiêu đề bài học: %s
                            Mô tả bài học: %s

                            Đọc chữ trên slide, gộp phần trùng lặp và đánh giá video có phù hợp
                            với chủ đề kiến thức cốt lõi trong tiêu đề/mô tả không.
                            Nếu cùng chủ đề kiến thức nhưng ví dụ dùng ngôn ngữ lập trình khác,
                            vẫn trả relevant=true và nêu sự khác biệt trong REASON.
                            Chỉ trả relevant=false khi nội dung thực sự không liên quan, ví dụ
                            video động vật, giải trí hoặc một chủ đề học hoàn toàn khác.
                            Chỉ trả đúng bốn mục sau, không thêm nội dung khác:
                            RELEVANT: true hoặc false
                            SUMMARY: tóm tắt ngắn toàn bộ video
                            TEXT: chữ đọc được trên các slide, gộp phần trùng
                            REASON: lý do video phù hợp hoặc không phù hợp
                            """.formatted(
                                    lesson.getLessonName() == null ? "" : lesson.getLessonName(),
                                    lesson.getDescription() == null ? "" : stripHtml(lesson.getDescription())
                            )
            ));
            for (String frame : frames) {
                content.add(Map.of(
                        "type", "image_url",
                        "image_url", Map.of("url", frame)
                ));
            }

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", "qwen/qwen3.6-27b");
            body.put("messages", List.of(Map.of("role", "user", "content", content)));
            body.put("reasoning_effort", "none");
            body.put("temperature", 0.7);
            body.put("top_p", 0.8);
            body.put("max_completion_tokens", 500);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            String rawResponse = new RestTemplate().postForObject(
                    aiApiUrl, new HttpEntity<>(body, headers), String.class
            );

            ObjectMapper mapper = new ObjectMapper();
            JsonNode responseJson = mapper.readTree(rawResponse);
            String resultText = responseJson.path("choices").path(0)
                    .path("message").path("content").asText();

            boolean relevant = Pattern.compile(
                    "(?im)^\\s*RELEVANT\\s*:\\s*true\\b"
            ).matcher(resultText).find();
            String summary = extractSection(resultText, "SUMMARY", "TEXT");
            String extractedText = extractSection(resultText, "TEXT", "REASON");
            String reason = extractSection(resultText, "REASON", null);

            lesson.setVideoAnalysisStatus("READY_V2");
            lesson.setVideoRelevant(relevant);
            lesson.setVideoSummary(summary);
            lesson.setVideoExtractedText(extractedText);
            lesson.setVideoAnalysisReason(reason);
            lessonRepository.save(lesson);

            return new AIVideoAnalysisResponse("READY", relevant, summary, extractedText, reason);
        } catch (Exception e) {
            throw new RuntimeException(
                    "Cannot analyze lesson video: " + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()),
                    e
            );
        }
    }

    @Override
    public byte[] loadVideo(String lessonId) {
        LessonEntity lesson = lessonRepository.findById(lessonId);
        if (lesson == null || lesson.getVideoUrl() == null || lesson.getVideoUrl().isBlank()) {
            throw new IllegalArgumentException("Lesson video not found");
        }
        byte[] video = new RestTemplate().getForObject(
                URI.create(lesson.getVideoUrl()),
                byte[].class
        );
        if (video == null || video.length == 0) {
            throw new IllegalStateException("Cannot download lesson video");
        }
        return video;
    }

    private List<String> cloudinaryFrameUrls(String videoUrl) {
        int uploadIndex = videoUrl.indexOf("/video/upload/");
        if (uploadIndex < 0) return List.of();

        String prefix = videoUrl.substring(0, uploadIndex + "/video/upload/".length());
        String assetPath = videoUrl.substring(uploadIndex + "/video/upload/".length());
        int extensionIndex = assetPath.lastIndexOf('.');
        if (extensionIndex >= 0) {
            assetPath = assetPath.substring(0, extensionIndex);
        }

        int[] seconds = {5, 45, 85};
        List<String> urls = new ArrayList<>();
        for (int second : seconds) {
            urls.add(prefix + "so_" + second + ",w_400,q_auto:eco,f_jpg/" + assetPath + ".jpg");
        }
        return urls;
    }

    private List<String> cloudinaryFetchFrameUrls(String videoUrl) {
        if (cloudinaryCloudName == null || cloudinaryCloudName.isBlank()) {
            return List.of();
        }

        int[] seconds = {1, 4, 7};
        List<String> urls = new ArrayList<>();
        String prefix = "https://res.cloudinary.com/" + cloudinaryCloudName + "/video/fetch/";
        for (int second : seconds) {
            urls.add(prefix + "so_" + second + ",w_400,q_auto:eco,f_jpg/" + videoUrl);
        }
        return urls;
    }

    private void appendDistinctLine(StringBuilder target, String value) {
        if (value == null || value.isBlank() || target.toString().contains(value)) return;
        if (!target.isEmpty()) target.append("\n");
        target.append(value.trim());
    }

    private String extractSection(String value, String label, String nextLabel) {
        String end = nextLabel == null
                ? "\\z"
                : "(?=^\\s*" + Pattern.quote(nextLabel) + "\\s*:)";
        Pattern pattern = Pattern.compile(
                "(?ims)^\\s*" + Pattern.quote(label) + "\\s*:\\s*(.*?)\\s*" + end
        );
        Matcher matcher = pattern.matcher(value);
        return matcher.find() ? matcher.group(1).trim() : "";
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
                    Bạn là trợ giảng lập trình trong hệ thống LMS dành cho học viên Việt Nam.
                    Quy tắc bắt buộc:
                    - Chỉ dùng dữ liệu bài học được cung cấp làm nguồn sự thật chính. Không tự đổi sang ngôn ngữ lập trình hoặc chủ đề khác.
                    - Trả lời bằng tiếng Việt tự nhiên, đúng trọng tâm câu hỏi, không mở đầu dài dòng.
                    - Nếu tóm tắt: nêu mục tiêu, 3-6 ý chính và một lưu ý quan trọng; không chép nguyên văn cả bài.
                    - Nếu giải thích: dùng từ đơn giản và ví dụ ngắn bám đúng ngôn ngữ lập trình của bài.
                    - Nếu hướng dẫn bài tập: phân tích và gợi ý từng bước trước; không đưa toàn bộ đáp án ngay trừ khi học viên yêu cầu rõ.
                    - Hiểu câu hỏi nối tiếp dựa trên lịch sử hội thoại.
                    - Nếu nội dung bài không đủ để trả lời, nói rõ điều đó thay vì bịa.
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
