package com.elearning.course_service.model;

//import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

//@Entity
@Document(collection = "courses")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Course {

    @Id
    String courseId;

    private String courseName;
    private String description;
    private String instructorName;
    private String instructorInfo;
    private Double courseDuration;

    // ORDERED VIDEOS
//    @ElementCollection
//    @CollectionTable(name = "course_videos", joinColumns = @JoinColumn(name = "course_id"))
//    @MapKeyColumn(name = "video_name")              // key (video name)
    private Map<String, CourseItem> videos = new LinkedHashMap<>();

    // ORDERED QUIZZES
//    @ElementCollection
//    @CollectionTable(name = "course_quizzes", joinColumns = @JoinColumn(name = "course_id"))
//    @MapKeyColumn(name = "quiz_name")
    private Map<String, CourseItem> quizzes = new LinkedHashMap<>();

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}