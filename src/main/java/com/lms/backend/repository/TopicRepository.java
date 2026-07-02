package com.lms.backend.repository;

import com.google.cloud.firestore.CollectionReference;
import com.google.cloud.firestore.Firestore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class TopicRepository {
    @Autowired
    private Firestore firestore;

    public CollectionReference getTopicCollection() {
        return firestore.collection("topics");
    }

    public CollectionReference getLessonCollection() {
        return firestore.collection("lessons");
    }

    public Firestore getFirestore() {
        return firestore;
    }
}