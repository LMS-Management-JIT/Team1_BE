package com.lms.backend.service.impl;

import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.lms.backend.dto.response.LessonSummaryResponse;
import com.lms.backend.dto.response.TopicSummaryResponse;
import com.lms.backend.dto.response.TopicWithLessonsResponse;
import com.lms.backend.entity.LessonEntity;
import com.lms.backend.entity.TopicEntity;
import com.lms.backend.mapper.LessonFirestoreMapper;
import com.lms.backend.mapper.TopicFirestoreMapper;
import com.lms.backend.mapper.TopicMapper;
import com.lms.backend.repository.TopicRepository;
import com.lms.backend.service.lTopicService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Service
@RequiredArgsConstructor
public class TopicServiceImpl implements lTopicService {

    private final TopicRepository topicRepository;
    private final TopicMapper topicMapper;
    private final TopicFirestoreMapper topicFirestoreMapper;
    private final LessonFirestoreMapper lessonFirestoreMapper;

    @Override
    public List<TopicSummaryResponse> getTopicsByModule(String moduleId)
            throws ExecutionException, InterruptedException {

        QuerySnapshot topicSnapshot = topicRepository.getTopicCollection()
                .whereEqualTo("module_id", moduleId)
                .whereEqualTo("deleted", false)
                .get()
                .get();

        List<TopicSummaryResponse> result = new ArrayList<>();

        for (QueryDocumentSnapshot topicDoc : topicSnapshot.getDocuments()) {

            TopicEntity topicEntity =
                    topicFirestoreMapper.fromDocument(topicDoc);

            result.add(topicMapper.toSummaryResponse(topicEntity));
        }

        return result;
    }

    @Override
    public List<LessonSummaryResponse> getLessonsByTopic(String topicId)
            throws ExecutionException, InterruptedException {

        QuerySnapshot lessonSnapshot = topicRepository.getLessonCollection()
                .whereEqualTo("topic_id", topicId)
                .whereEqualTo("deleted", false)
                .get()
                .get();

        List<LessonSummaryResponse> result = new ArrayList<>();

        for (QueryDocumentSnapshot lessonDoc : lessonSnapshot.getDocuments()) {

            LessonEntity lessonEntity =
                    lessonFirestoreMapper.fromDocument(lessonDoc);

            result.add(topicMapper.toLessonSummaryResponse(lessonEntity));
        }

        return result;
    }

    @Override
    public TopicWithLessonsResponse getTopicDetail(String topicId)
            throws ExecutionException, InterruptedException {

        DocumentSnapshot document = topicRepository.getTopicCollection()
                .document(topicId)
                .get()
                .get();

        TopicEntity topicEntity =
                topicFirestoreMapper.fromDocument(document);

        if (topicEntity == null) {
            throw new RuntimeException("Không tìm thấy Topic");
        }

        TopicWithLessonsResponse response =
                topicMapper.toWithLessonsResponse(topicEntity);

        response.setLessons(getLessonsByTopic(topicId));

        return response;
    }
}