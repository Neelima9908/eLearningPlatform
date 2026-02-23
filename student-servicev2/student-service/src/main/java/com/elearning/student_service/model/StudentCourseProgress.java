package com.elearning.student_service.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;


@Document(collection = "student_course_progress")
@CompoundIndex(
        name = "student_course_idx",
        def = "{'student_name': 1, 'course_name': 1}",
        unique = true)

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StudentCourseProgress {

    @Id
    String id;
    private String studentName;

    private String courseName;

    private String courseNameSnapshot;
    private int totalVideosSnapshot;
    private int totalQuizzesSnapshot;


    private Set<String> completedVideos = new HashSet<>();

    private Set<String> completedQuizzes = new HashSet<>();

    private boolean completed;
    private LocalDateTime startedAt;
    private LocalDateTime lastUpdatedAt;
    private LocalDateTime completedAt;
}
