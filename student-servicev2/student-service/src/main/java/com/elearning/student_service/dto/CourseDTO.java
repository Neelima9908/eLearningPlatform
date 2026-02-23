package com.elearning.student_service.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseDTO {

    private String courseId;

    private String courseName;
    private String description;
    private String instructorName;
    private String instructorInfo;
    private Double courseDuration;

    // Keep maps to mirror the entity shape precisely
    // Use LinkedHashMap for deterministic order in JSON
    private Map<String, CourseItemDTO> videos = new LinkedHashMap<>();
    private Map<String, CourseItemDTO> quizzes = new LinkedHashMap<>();

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}