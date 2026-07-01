package com.lms.backend.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.Query;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.lms.backend.entity.CourseEntity;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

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
            courses.add(document.toObject(CourseEntity.class));
        }

        return courses;
    }
}