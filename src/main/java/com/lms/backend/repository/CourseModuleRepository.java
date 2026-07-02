package com.lms.backend.repository;

import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QuerySnapshot;
import com.lms.backend.entity.CourseModuleEntity;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CourseModuleRepository {
    private static final String COLLECTION_NAME = "course_modules";
    private final Firestore firestore;

    @SneakyThrows
    public CourseModuleEntity save(CourseModuleEntity entity) {
        DocumentReference docRef = StringUtils.hasText(entity.getId())
                ? firestore.collection(COLLECTION_NAME).document(entity.getId())
                : firestore.collection(COLLECTION_NAME).document();

        entity.setId(docRef.getId());
        docRef.set(entity).get();
        return entity;
    }

    @SneakyThrows
    public Optional<CourseModuleEntity> findById(String id) {
        DocumentSnapshot doc = firestore.collection(COLLECTION_NAME).document(id).get().get();
        if (!doc.exists()) return Optional.empty();

        CourseModuleEntity entity = doc.toObject(CourseModuleEntity.class);
        return Optional.ofNullable(entity); // @DocumentId đã lo việc set ID tự động
    }

    @SneakyThrows
    public List<CourseModuleEntity> findAll() {
        QuerySnapshot querySnapshot = firestore.collection(COLLECTION_NAME).get().get();
        return querySnapshot.toObjects(CourseModuleEntity.class);
    }

    @SneakyThrows
    public void deleteById(String id) {
        firestore.collection(COLLECTION_NAME).document(id).delete().get();
    }
    @SneakyThrows
    public List<CourseModuleEntity> findByCourseId(String courseId) {
        QuerySnapshot querySnapshot = firestore.collection("course_modules")
                // ĐỔI LẠI THÀNH courseId ĐỂ KHỚP 100% VỚI FIRESTORE CỦA BẠN
                .whereEqualTo("courseId", courseId)
                .whereEqualTo("deleted", false)
                .get()
                .get();

        List<CourseModuleEntity> list = new ArrayList<>();
        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
            CourseModuleEntity entity = doc.toObject(CourseModuleEntity.class);
            if (entity != null) {
                entity.setId(doc.getId());
                list.add(entity);
            }
        }
        return list;
    }

}