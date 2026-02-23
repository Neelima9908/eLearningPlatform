package com.elearning.student_service.controller;
import com.elearning.student_service.dto.*;
import com.elearning.student_service.feign.CertificateClient;
import com.elearning.student_service.model.Certificate;
import com.elearning.student_service.model.Enrollment;
import com.elearning.student_service.model.Student;
import com.elearning.student_service.security.JwtUtil;
import com.elearning.student_service.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller responsible for managing student operations.
 *
 * <p>
 * Provides endpoints for:
 * <ul>
 *     <li>Student registration and authentication</li>
 *     <li>Course enrollment</li>
 *     <li>Retrieving available courses</li>
 *     <li>Fetching and updating student profile</li>
 *     <li>Deleting student account</li>
 *     <li>Retrieving issued certificates</li>
 * </ul>
 * </p>
 *
 * <p>
 * Base URL: /api/students
 * </p>
 */
@RestController
@RequestMapping("/api/students")
public class StudentController {
    StudentService studentService;
    CertificateClient certificateClient;

    JwtUtil jwtUtil;

    /**
     * Constructor for injecting JWT utility.
     *
     * @param jwtUtil utility class for generating JWT tokens
     */

    public StudentController(JwtUtil jwtUtil, StudentService studentService, CertificateClient certificateClient)
    {
        this.jwtUtil = jwtUtil;
        this.studentService = studentService;
        this.certificateClient = certificateClient;

    }

    public static class EnrollRequest {
         String courseName;
    }
    /**
     * Registers a new student.
     *
     * @param student student details (username, email, password, etc.)
     * @return created Student entity
     */

    @PostMapping("/register")
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        return ResponseEntity.ok(studentService.createStudent(student));
    }

    /**
     * Authenticates a student and generates a JWT token.
     *
     * @param request login request containing student credentials
     * @return JWT token if authentication is successful,
     *         otherwise returns HTTP 401 Unauthorized
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        try {
            Student student = studentService.authenticate(request);
            String token = jwtUtil.generateToken(student.getStudentName());
            return ResponseEntity.ok(new LoginResponse(token));
        } catch (RuntimeException _) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new LoginResponse("invalid credentials found"));
        }
    }

    /**
     * Enrolls the authenticated student in a course.
     *
     * @param studentName authenticated student's username
     * @return Enrollment details
     */
    @PostMapping("/enroll")
    public ResponseEntity<Enrollment> enroll(@AuthenticationPrincipal String studentName, @RequestParam String courseName) {
        Enrollment e = studentService.enroll(studentName,courseName);
        return ResponseEntity.ok(e);
    }

    /**
     * Retrieves all available courses.
     *
     * @return list of CourseDTO objects
     */
    @GetMapping("/getAllCourses")
    public List<CourseDTO> getAllCourses() {
        return studentService.getAllCourses();
    }

    /**
     * Retrieves the authenticated student's profile details.
     *
     * @param studentName authenticated student's username
     * @return Student entity
     */
    @GetMapping("/getStudent")
    public ResponseEntity<Student> getStudent(@AuthenticationPrincipal String studentName) {
        return ResponseEntity.ok(studentService.getStudent(studentName));
    }

    /**
     * Updates the authenticated student's profile information.
     *
     * @param studentName    authenticated student's username
     * @param updatedStudent updated student details
     * @return updated Student entity
     */
    @PutMapping("/updateStudent")
    public ResponseEntity<Student> updateStudent(@AuthenticationPrincipal String studentName, @RequestBody StudentDTO updatedStudent) {
        Student result = studentService.updateStudent(studentName, updatedStudent);
        return ResponseEntity.ok(result);
    }

    /**
     * Deletes the authenticated student's account.
     *
     * @param studentName authenticated student's username
     * @return success message
     */
    @DeleteMapping
    public ResponseEntity<String> deleteStudent(@AuthenticationPrincipal String studentName) {
        studentService.deleteStudent(studentName);
        return ResponseEntity.ok("student with name " + studentName + " deleted successfully");
    }

    /**
     * Retrieves a certificate for a specific course
     * issued to the authenticated student.
     *
     * @param studentName authenticated student's username
     * @return Certificate entity
     */
    @GetMapping("/getCertificate")
    public ResponseEntity<List<CertificateResponse>> getCertificates(@AuthenticationPrincipal String studentName) {
        List<CertificateResponse> response = certificateClient.getCertificatesByStudent(studentName);
        return ResponseEntity.ok(response);
    }

}
