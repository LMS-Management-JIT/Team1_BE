package com.lms.backend.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.Query;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.lms.backend.entity.CourseEntity;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

@Repository
public class CourseRepository {

    private final Firestore firestore;

    public CourseRepository(Firestore firestore) {
        this.firestore = firestore;
    }

    private static final String COLLECTION_NAME = "courses";

    /**
     * Lấy tất cả khóa học chưa bị xóa
     */
    public List<CourseEntity> findAll() throws Exception {

        ApiFuture<QuerySnapshot> future = firestore
                .collection(COLLECTION_NAME)
                .whereEqualTo("deleted", false)
                .orderBy("createAt", Query.Direction.DESCENDING)
                .get();

        QuerySnapshot snapshot = future.get();

        List<QueryDocumentSnapshot> documents = snapshot.getDocuments();

        List<CourseEntity> courses = new ArrayList<>();

        for (QueryDocumentSnapshot document : documents) {
            CourseEntity course = document.toObject(CourseEntity.class);
            if (course != null) {
                course.setId(document.getId());
                courses.add(course);
            }
        }

        return courses;
    }


    public Optional<CourseEntity> findById(String id) throws ExecutionException, InterruptedException {
        DocumentSnapshot snapshot = firestore.collection(COLLECTION_NAME)
                .document(id)
                .get()
                .get();

        if (!snapshot.exists()) {
            return Optional.empty();
        }

        CourseEntity course = snapshot.toObject(CourseEntity.class);
        if (course != null) {
            course.setId(snapshot.getId());
        }

        return Optional.ofNullable(course);
    }
}
