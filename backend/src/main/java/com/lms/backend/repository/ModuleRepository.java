package com.lms.backend.repository;

import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QuerySnapshot;
import com.lms.backend.entity.Module;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ModuleRepository {
    private static final String COLLECTION_NAME = "modules";
    private final Firestore firestore;

    public Module save(Module module) {
        try {
            DocumentReference documentReference = StringUtils.hasText(module.getId())
                    ? firestore.collection(COLLECTION_NAME).document(module.getId())
                    : firestore.collection(COLLECTION_NAME).document();
            module.setId(documentReference.getId());
            documentReference.set(module).get();
            return module;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while saving module", exception);
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to save module", exception);
        }
    }

    public List<Module> findAll() {
        try {
            QuerySnapshot querySnapshot = firestore.collection(COLLECTION_NAME).get().get();
            List<Module> modules = new ArrayList<>();
            for (DocumentSnapshot documentSnapshot : querySnapshot.getDocuments()) {
                Module module = documentSnapshot.toObject(Module.class);
                if (module == null) continue;
                module.setId(documentSnapshot.getId());
                modules.add(module);
            }
            return modules;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while reading modules", exception);
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to read modules", exception);
        }
    }

    public Optional<Module> findById(String id) {
        try {
            DocumentSnapshot documentSnapshot = firestore.collection(COLLECTION_NAME).document(id).get().get();
            if (!documentSnapshot.exists()) return Optional.empty();

            Module module = documentSnapshot.toObject(Module.class);
            if (module == null) return Optional.empty();

            module.setId(documentSnapshot.getId());
            return Optional.of(module);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while reading module", exception);
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to read module", exception);
        }
    }

    public void deleteById(String id) {
        try {
            firestore.collection(COLLECTION_NAME).document(id).delete().get();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while deleting module", exception);
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to delete module", exception);
        }
    }
}