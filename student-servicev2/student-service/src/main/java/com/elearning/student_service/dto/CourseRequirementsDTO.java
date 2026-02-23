
// course_service
package com.elearning.student_service.dto;

import java.util.List;

public record CourseRequirementsDTO(
        String courseId,
        String courseName,
        List<ItemDTO> videos,
        List<ItemDTO> quizzes,
        int totalItems
) {}
