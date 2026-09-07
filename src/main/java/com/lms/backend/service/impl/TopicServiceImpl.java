package com.lms.backend.service.impl;

import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.lms.backend.dto.response.LessonSummaryResponse;
import com.lms.backend.dto.response.TopicWithLessonsResponse;
import com.lms.backend.entity.LessonEntity;
import com.lms.backend.entity.TopicEntity;
import com.lms.backend.entity.ModuleTopicEntity;
import com.lms.backend.entity.TopicLessonEntity;
import com.lms.backend.mapper.LessonFirestoreMapper;
import com.lms.backend.mapper.TopicFirestoreMapper;
import com.lms.backend.mapper.TopicMapper;
import com.lms.backend.repository.TopicRepository;
import com.lms.backend.repository.ModuleTopicRepository;
import com.lms.backend.repository.TopicLessonRepository;
import com.lms.backend.service.lTopicService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TopicServiceImpl implements lTopicService {

    private final TopicRepository topicRepository;
    private final ModuleTopicRepository moduleTopicRepository;
    private final TopicLessonRepository topicLessonRepository;
    private final TopicMapper topicMapper;
    private final TopicFirestoreMapper topicFirestoreMapper;
    private final LessonFirestoreMapper lessonFirestoreMapper;

    @Override
    public List<TopicWithLessonsResponse> getTopicsByModule(String moduleId)
            throws ExecutionException, InterruptedException {

        List<ModuleTopicEntity> relations = moduleTopicRepository.findByModuleId(moduleId)
                .stream()
                .filter(r -> !Boolean.TRUE.equals(r.getDeleted()))
                .toList();

        if (relations.isEmpty()) {
            return new ArrayList<>();
        }

        // Gộp toàn bộ topic cần lấy thành 1 lượt gọi Firestore duy nhất (thay vì .get() từng cái)
        List<DocumentReference> topicRefs = relations.stream()
                .map(r -> topicRepository.getTopicCollection().document(r.getTopicId()))
                .toList();

        List<DocumentSnapshot> topicDocs = topicRepository.getFirestore()
                .getAll(topicRefs.toArray(new DocumentReference[0]))
                .get();

        List<TopicWithLessonsResponse> result = new ArrayList<>();

        for (DocumentSnapshot topicDoc : topicDocs) {

            if (!topicDoc.exists()) continue;

            TopicEntity topicEntity = topicFirestoreMapper.fromDocument(topicDoc);

            if (topicEntity == null || topicEntity.isDeleted()) continue;

            TopicWithLessonsResponse topicWithLessons = topicMapper.toWithLessonsResponse(topicEntity);
            topicWithLessons.setLessons(getLessonsByTopic(topicDoc.getId()));

            result.add(topicWithLessons);
        }

        return result;
    }

    @Override
    public List<LessonSummaryResponse> getLessonsByTopic(String topicId)
            throws ExecutionException, InterruptedException {

        // topic_lessons là bảng trung gian dùng hard-delete (không còn field "deleted"),
        // nên mọi document trả về từ findByTopicId() đều đang có hiệu lực, không cần lọc thêm.
        List<TopicLessonEntity> relations = topicLessonRepository.findByTopicId(topicId);

        if (relations.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, Integer> lessonOrderById = relations.stream()
                .collect(Collectors.toMap(
                        TopicLessonEntity::getLessonId,
                        r -> r.getLessonOrder() == null ? 0 : r.getLessonOrder(),
                        (a, b) -> a
                ));

        List<DocumentReference> lessonRefs = relations.stream()
                .map(r -> topicRepository.getLessonCollection().document(r.getLessonId()))
                .toList();

        List<DocumentSnapshot> lessonDocs = topicRepository.getFirestore()
                .getAll(lessonRefs.toArray(new DocumentReference[0]))
                .get();

        List<LessonSummaryResponse> result = new ArrayList<>();

        for (DocumentSnapshot lessonDoc : lessonDocs) {

            if (!lessonDoc.exists()) continue;

            LessonEntity lessonEntity = lessonFirestoreMapper.fromDocument(lessonDoc);

            if (lessonEntity == null || lessonEntity.isDeleted()) continue;

            LessonSummaryResponse summary = topicMapper.toLessonSummaryResponse(lessonEntity);
            summary.setLessonOrder(lessonOrderById.getOrDefault(lessonDoc.getId(), summary.getLessonOrder()));
            result.add(summary);
        }

        result.sort(Comparator.comparing(
                LessonSummaryResponse::getLessonOrder,
                Comparator.nullsLast(Integer::compareTo)
        ));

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

        if (topicEntity == null || topicEntity.isDeleted()) {
            throw new RuntimeException("Không tìm thấy Topic");
        }

        TopicWithLessonsResponse response =
                topicMapper.toWithLessonsResponse(topicEntity);

        response.setLessons(getLessonsByTopic(topicId));

        return response;
    }
}