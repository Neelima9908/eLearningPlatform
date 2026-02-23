package com.elearning.student_service.controller;


import com.elearning.student_service.service.ProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST Controller responsible for managing student course progress.
 *
 * <p>
 * Provides endpoints to:
 * <ul>
 *     <li>Record content consumption (video or quiz completion)</li>
 *     <li>Retrieve overall progress percentage for a course</li>
 * </ul>
 * </p>
 *
 * <p>
 * Base URL: /api/students/progress
 * </p>
 */
@RestController
@RequestMapping("/api/students/progress")
@RequiredArgsConstructor
public class ProgressController {

    /**
     * Service layer responsible for handling student progress logic.
     */
    private final ProgressService progressService;

    /**
     * Records the completion of a learning item (video or quiz)
     * for a specific student and course.
     *
     * <p>
     * This endpoint is typically called when a student finishes:
     * <ul>
     *     <li>A video</li>
     *     <li>A quiz</li>
     * </ul>
     * The service calculates and updates the progress percentage
     * accordingly.
     * </p>
     *
     * @param studentName name of the student
     * @param courseName  name of the course
     * @param itemType    type of content consumed (e.g., VIDEO or QUIZ)
     * @param itemKey     unique identifier of the item (URL, ID, or slug)
     * @return a map containing:
     *         <ul>
     *             <li>studentName</li>
     *             <li>courseName</li>
     *             <li>progressPercent</li>
     *         </ul>
     */
    @PatchMapping("/{studentName}/{courseName}/consume")

    public Map<String, Object> recordd(
            @PathVariable String studentName,
            @PathVariable String courseName,
            @RequestParam String itemType,  // VIDEO | QUIZ
            @RequestParam String itemKey   // URL string or quiz id/slug

    ) {
        String percent = progressService.recordConsumption(studentName,courseName, itemType, itemKey);
        return Map.of("studentName",studentName, "courseName", courseName, "progressPercent", percent);
    }

    /**
     * Retrieves the current progress percentage of a student
     * for a specific course.
     *
     * @param studentName name of the student
     * @param courseName  name of the course
     * @return a map containing:
     *         <ul>
     *             <li>studentName</li>
     *             <li>courseName</li>
     *             <li>progressPercent</li>
     *         </ul>
     */
    @GetMapping("/{studentName}/{courseName}")
    public Map<String, Object> getProgress(
            @PathVariable String studentName,
            @PathVariable String courseName) {
        String percent = progressService.getProgressPercent(studentName, courseName);
        return Map.of("studentName", studentName, "courseName", courseName, "progressPercent", percent);
    }
}

