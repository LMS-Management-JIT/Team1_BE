package com.lms.backend.dto.request;

import com.lms.backend.entity.LessonType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LessonRequest {

    private String lessonName;

    private Integer lessonOrder;

    private Boolean published;

    private String content;

    private String videoUrl;

    private String imageUrl;

    private Integer duration;

    private String description;

    private String starterCode;

    private String language;

    private LessonType type;
}