package com.lms.backend.mapper;

import com.lms.backend.dto.request.TopicRequest;
import com.lms.backend.dto.response.LessonResponse;
import com.lms.backend.dto.response.TopicSummaryResponse;
import com.lms.backend.dto.response.TopicWithLessonsResponse;
import com.lms.backend.entity.LessonEntity;
import com.lms.backend.entity.TopicEntity;
import org.springframework.stereotype.Component;

@Component
public class TopicMapper {

    public TopicEntity toEntity(TopicRequest request) {
        TopicEntity entity = new TopicEntity();
        entity.setTopicName(request.getTopicName());
        return entity;
    }

    public TopicSummaryResponse toSummaryResponse(TopicEntity topic) {
        TopicSummaryResponse response = new TopicSummaryResponse();
        response.setId(topic.getId());
        response.setTopicName(topic.getTopicName());
        return response;
    }

    public TopicWithLessonsResponse toWithLessonsResponse(TopicEntity topic) {
        TopicWithLessonsResponse response = new TopicWithLessonsResponse();
        response.setId(topic.getId());
        response.setTopicName(topic.getTopicName());
        return response;
    }

    public LessonResponse toLessonResponse(LessonEntity lesson) {
        LessonResponse response = new LessonResponse();
        response.setLessonName(lesson.getLessonName());
        response.setType(lesson.getType());
        return response;
    }
}