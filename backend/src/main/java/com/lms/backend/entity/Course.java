package com.lms.backend.entity;

import com.google.cloud.firestore.annotation.DocumentId;
import com.google.cloud.firestore.annotation.PropertyName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Course {

    @DocumentId
    private String id;

    @PropertyName("courseName")
    private String courseName;

    @PropertyName("description")
    private String description;

    @PropertyName("deleted")
    private boolean deleted;

    @PropertyName("createdAt")
    private LocalDateTime createdAt;

    @PropertyName("updatedAt")
    private LocalDateTime updatedAt;

    @PropertyName("createdBy")
    private String createdBy;

    @PropertyName("updatedBy")
    private String updatedBy;
}