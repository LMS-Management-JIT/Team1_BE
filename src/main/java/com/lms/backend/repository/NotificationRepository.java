package com.lms.backend.repository;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.Query;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

@Repository
@RequiredArgsConstructor
public class NotificationRepository {

    private final Firestore firestore;
    private static final String[] COLLECTIONS = {"system", "class", "attendance"};

    // Lấy tất cả thông báo của 1 học sinh, gộp lại và sắp xếp mới nhất
    public List<Map<String, Object>> getMyInbox(String accountId) throws ExecutionException, InterruptedException {
        List<Map<String, Object>> result = new ArrayList<>();

        for (String colName : COLLECTIONS) {
            ApiFuture<QuerySnapshot> future = firestore.collection("user_notifications")
                    .document(accountId)
                    .collection(colName)
                    .orderBy("created_at", Query.Direction.DESCENDING)
                    .get();

            for (QueryDocumentSnapshot doc : future.get().getDocuments()) {
                Map<String, Object> item = new HashMap<>(doc.getData());
                item.put("id", doc.getId());
                result.add(item);
            }
        }

        // Sắp xếp giảm dần theo thời gian
        result.sort((a, b) -> {
            String timeA = (String) a.getOrDefault("created_at", "");
            String timeB = (String) b.getOrDefault("created_at", "");
            return timeB.compareTo(timeA);
        });

        return result;
    }
}
