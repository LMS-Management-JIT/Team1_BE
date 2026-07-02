package com.lms.backend.service.impl;

import com.google.api.core.ApiFuture;
import com.google.cloud.Timestamp;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.lms.backend.dto.request.TopicRequest;
import com.lms.backend.dto.response.LessonResponse;
import com.lms.backend.dto.response.TopicSummaryResponse;
import com.lms.backend.dto.response.TopicWithLessonsResponse;
import com.lms.backend.entity.LessonEntity;
import com.lms.backend.entity.TopicEntity;
import com.lms.backend.mapper.TopicMapper;
import com.lms.backend.repository.TopicRepository;
import com.lms.backend.service.lTopicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Service
public class TopicService implements lTopicService {

    @Autowired
    private TopicRepository topicRepository;

    @Autowired
    private TopicMapper topicMapper;

    @Override
    public List<TopicSummaryResponse> getTopicsByModule(String moduleId) throws ExecutionException, InterruptedException {
        QuerySnapshot topicSnapshot = topicRepository.getTopicCollection()
                .whereEqualTo("module_id", moduleId)
                .whereEqualTo("deleted", false)
                .get()
                .get();

        List<TopicSummaryResponse> result = new ArrayList<>();
        for (QueryDocumentSnapshot topicDoc : topicSnapshot.getDocuments()) {
            TopicEntity topicEntity = topicDoc.toObject(TopicEntity.class);
            topicEntity.setId(topicDoc.getId());
            result.add(topicMapper.toSummaryResponse(topicEntity));
        }
        return result;
    }

    @Override
    public List<LessonResponse> getLessonsByTopic(String topicId) throws ExecutionException, InterruptedException {
        QuerySnapshot lessonSnapshot = topicRepository.getLessonCollection()
                .whereEqualTo("topic_id", topicId)
                .whereEqualTo("deleted", false)
                .get()
                .get();

        List<LessonResponse> result = new ArrayList<>();
        for (QueryDocumentSnapshot lessonDoc : lessonSnapshot.getDocuments()) {
            LessonEntity lessonEntity = lessonDoc.toObject(LessonEntity.class);
            lessonEntity.setId(lessonDoc.getId());
            result.add(topicMapper.toLessonResponse(lessonEntity));
        }
        return result;
    }

    @Override
    public TopicWithLessonsResponse getTopicDetail(String topicId) throws ExecutionException, InterruptedException {
        TopicEntity topicEntity = topicRepository.getTopicCollection()
                .document(topicId)
                .get()
                .get()
                .toObject(TopicEntity.class);

        if (topicEntity == null) {
            return null;
        }

        topicEntity.setId(topicId);

        TopicWithLessonsResponse response = topicMapper.toWithLessonsResponse(topicEntity);
        response.setLessons(getLessonsByTopic(topicId));
        return response;
    }
}