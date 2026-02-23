package com.elearning.course_service.controller;

import com.elearning.course_service.dto.CourseRequirementsDTO;
import com.elearning.course_service.dto.LoginRequest;
import com.elearning.course_service.dto.LoginResponse;
import com.elearning.course_service.model.Course;
import com.elearning.course_service.model.Instructor;
import com.elearning.course_service.security.JwtUtil;
import com.elearning.course_service.service.CourseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
/**
 * REST Controller for managing Courses and Instructor authentication.
 *
 * <p>
 * This controller provides endpoints for:
 * <ul>
 *     <li>Instructor registration and login</li>
 *     <li>Course creation</li>
 *     <li>Course retrieval and search</li>
 *     <li>Course update</li>
 *     <li>Course deletion</li>
 *     <li>Course existence validation</li>
 * </ul>
 * </p>
 *
 * Base URL: /api/courses
 */
@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;
    JwtUtil jwtUtil;

    /**
     * Constructor-based dependency injection.
     *
     * @param courseService service handling course business logic
     * @param jwtUtil       utility class for generating JWT tokens
     */

    CourseController(CourseService courseService, JwtUtil jwtUtil) {
        this.courseService = courseService;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Registers a new Instructor.
     *
     * @param instructor instructor details (name, email, password, etc.)
     * @return the created Instructor entity
     */
    @PostMapping("/register")
    public ResponseEntity<Instructor> register(@RequestBody Instructor instructor) {
        return ResponseEntity.ok(courseService.createInstructor(instructor));
    }

    /* ---------- LOGIN ---------- */
    /**
     * Authenticates an Instructor and generates a JWT token.
     *
     * @param request login request containing instructor name and password
     * @return JWT token if authentication is successful,
     *         otherwise returns 401 Unauthorized
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {

        try {
            Instructor instructor = courseService.authenticate(request);
            String token = jwtUtil.generateToken(instructor.getInstructorName());
            return ResponseEntity.ok(new LoginResponse(token));
        } catch (RuntimeException _) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new LoginResponse("invalid credentials found"));
        }
    }

    /**
     * Creates a new Course.
     *
     * <p>
     * The authenticated instructor is extracted from the security context.
     * </p>
     *
     * @param instructorName name of the authenticated instructor
     * @param course         course details to be created
     * @return created Course entity
     */

    @PostMapping
    public ResponseEntity<Course> createCourse(@AuthenticationPrincipal String instructorName,@RequestBody Course course) {
        return ResponseEntity.ok(courseService.createCourse(instructorName, course));
    }
    /**
     * Retrieves a Course by its name.
     *
     * @param courseName name of the course
     * @return matching Course entity
     */
    @GetMapping("/search/{courseName}")
    public ResponseEntity<Course> getCourse(@PathVariable String courseName) {
        return ResponseEntity.ok(courseService.getCourseByName(courseName));
    }

    /**
     * Checks whether a course exists by its name.
     *
     * @param courseName name of the course
     * @return true if the course exists, otherwise false
     */
    @GetMapping("/exists")
    public ResponseEntity<Boolean> existsByCourseName(@RequestParam("courseName") String courseName)
    {
        return ResponseEntity.ok(courseService.existsByCourseName(courseName));
    }

    /**
     * Retrieves all available courses.
     *
     * @return list of all Course entities
     */
    @GetMapping("/getAllCourses")
    public ResponseEntity<List<Course>> getAllCourses() {
        return ResponseEntity.ok(courseService.getAllCourses());
    }

    /**
     * Updates an existing course identified by its name.
     *
     * @param courseName name of the course to update
     * @param course     updated course details
     * @return updated Course entity
     */

    @PutMapping("/{courseName}")
    public ResponseEntity<Course> updateCourse(@PathVariable String courseName, @RequestBody Course course) {
        return ResponseEntity.ok(courseService.updateCourse(courseName, course));
    }
    /**
     * Deletes a course by its ID.
     *
     * @param courseId unique identifier of the course
     * @return HTTP 204 No Content if deletion is successful
     */
    @DeleteMapping("/{courseId}")
    public ResponseEntity<Void> deleteCourse(@PathVariable String courseId) {
        courseService.deleteCourse(courseId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/requirements")
    public ResponseEntity<CourseRequirementsDTO> getRequirements(@RequestParam("courseName") String courseName) {
        return ResponseEntity.ok(courseService.getRequirements(courseName));
    }
}
