package com.lms.backend.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import com.lms.backend.entity.ConversationEntity;
import com.lms.backend.mapper.ConversationFirestoreMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Repository
@RequiredArgsConstructor
public class ConversationRepository {

    private static final String COLLECTION_NAME = "conversations";

    private final ConversationFirestoreMapper firestoreMapper;

    private Firestore firestore() {
        return FirestoreClient.getFirestore();
    }

    // CREATE / UPDATE
    public ConversationEntity save(ConversationEntity conversation) {

        try {

            DocumentReference ref;

            if (conversation.getId() == null) {

                ref = firestore()
                        .collection(COLLECTION_NAME)
                        .document();

                conversation.setId(ref.getId());

            } else {

                ref = firestore()
                        .collection(COLLECTION_NAME)
                        .document(conversation.getId());
            }

            ref.set(firestoreMapper.toMap(conversation)).get();

            return conversation;

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot save conversation", e);
        }
    }

    // FIND BY ID
    public ConversationEntity findById(String id) {

        try {

            DocumentSnapshot snapshot = firestore()
                    .collection(COLLECTION_NAME)
                    .document(id)
                    .get()
                    .get();

            if (!snapshot.exists()) {
                return null;
            }

            return firestoreMapper.fromDocument(snapshot);

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot find conversation", e);
        }
    }

    // GET ALL CONVERSATIONS OF A USER
    public List<ConversationEntity> findByParticipant(String accountId) {

        try {

            List<ConversationEntity> conversations = new ArrayList<>();

            Query query = firestore()
                    .collection(COLLECTION_NAME)
                    .whereArrayContains("participants", accountId);

            for (DocumentSnapshot doc : query.get().get().getDocuments()) {
                conversations.add(firestoreMapper.fromDocument(doc));
            }

            return conversations;

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot get conversations", e);
        }
    }

    // FIND EXISTING CONVERSATION BETWEEN 2 USERS (dùng khi tạo mới, tránh trùng)
    public ConversationEntity findByTwoParticipants(String accountId1, String accountId2) {

        try {

            Query query = firestore()
                    .collection(COLLECTION_NAME)
                    .whereArrayContains("participants", accountId1);

            for (DocumentSnapshot doc : query.get().get().getDocuments()) {

                ConversationEntity conversation = firestoreMapper.fromDocument(doc);

                if (conversation.getParticipants() != null
                        && conversation.getParticipants().contains(accountId2)) {
                    return conversation;
                }
            }

            return null;

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot find conversation", e);
        }
    }
}