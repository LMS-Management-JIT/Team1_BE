package com.lms.backend.service;

import com.lms.backend.dto.request.TopicRequest;
import com.lms.backend.dto.response.LessonResponse;
import com.lms.backend.dto.response.TopicSummaryResponse;
import com.lms.backend.dto.response.TopicWithLessonsResponse;
import java.util.List;
import java.util.concurrent.ExecutionException;

public interface lTopicService {
    List<TopicSummaryResponse> getTopicsByModule(String moduleId) throws ExecutionException, InterruptedException;
    List<LessonResponse> getLessonsByTopic(String topicId) throws ExecutionException, InterruptedException;
    TopicWithLessonsResponse getTopicDetail(String topicId) throws ExecutionException, InterruptedException;
}