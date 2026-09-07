package com.lms.backend.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum LessonType {

    READING,
    LECTURE,
    PRACTICE,
    QUIZ;
}