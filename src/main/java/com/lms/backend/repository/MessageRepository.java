package com.lms.backend.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import com.lms.backend.entity.MessageEntity;
import com.lms.backend.mapper.MessageFirestoreMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Repository
@RequiredArgsConstructor
public class MessageRepository {

    private static final String COLLECTION_NAME = "messages";

    private final MessageFirestoreMapper firestoreMapper;

    private Firestore firestore() {
        return FirestoreClient.getFirestore();
    }

    // CREATE
    public MessageEntity save(MessageEntity message) {

        try {

            DocumentReference ref = firestore()
                    .collection(COLLECTION_NAME)
                    .document();

            message.setId(ref.getId());

            ref.set(firestoreMapper.toMap(message)).get();

            return message;

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot save message", e);
        }
    }

    // GET HISTORY OF A CONVERSATION (sắp xếp theo thời gian tăng dần)
    public List<MessageEntity> findByConversationId(String conversationId) {

        try {

            List<MessageEntity> messages = new ArrayList<>();

            // Chỉ lọc equality (conversationId) trên Firestore -> không cần composite index.
            // Sắp xếp theo createdAt được làm ở tầng ứng dụng (Java) bên dưới.
            Query query = firestore()
                    .collection(COLLECTION_NAME)
                    .whereEqualTo("conversationId", conversationId);

            for (DocumentSnapshot doc : query.get().get().getDocuments()) {
                messages.add(firestoreMapper.fromDocument(doc));
            }

            messages.sort(java.util.Comparator.comparing(
                    MessageEntity::getCreatedAt,
                    java.util.Comparator.nullsFirst(java.util.Comparator.naturalOrder())));

            return messages;

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot get messages", e);
        }
    }

    // MARK ALL MESSAGES IN CONVERSATION AS READ (cho người nhận)
    public void markAsRead(String conversationId, String receiverId) {

        try {

            Query query = firestore()
                    .collection(COLLECTION_NAME)
                    .whereEqualTo("conversationId", conversationId)
                    .whereEqualTo("receiverId", receiverId)
                    .whereEqualTo("status", "SENT");

            WriteBatch batch = firestore().batch();

            for (DocumentSnapshot doc : query.get().get().getDocuments()) {
                batch.update(doc.getReference(), "status", "READ");
            }

            batch.commit().get();

        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Cannot mark messages as read", e);
        }
    }
}