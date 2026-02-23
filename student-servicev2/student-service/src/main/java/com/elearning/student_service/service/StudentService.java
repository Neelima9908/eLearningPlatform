package com.elearning.student_service.service;
import com.elearning.student_service.dto.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.elearning.student_service.exception.ResourceNotFoundException;
import com.elearning.student_service.feign.CourseClient;
import com.elearning.student_service.model.Certificate;
import com.elearning.student_service.model.Enrollment;
import com.elearning.student_service.model.Student;
import com.elearning.student_service.model.StudentCourseProgress;
import com.elearning.student_service.repo.CertificateRepository;
import com.elearning.student_service.repo.EnrollmentRepository;
import com.elearning.student_service.repo.StudentCourseProgressRepository;
import com.elearning.student_service.repo.StudentRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;

/**
 * Service layer responsible for handling student-related business logic.
 *
 * <p>
 * Responsibilities include:
 * <ul>
 *     <li>Student registration and authentication</li>
 *     <li>Course enrollment</li>
 *     <li>Student profile management</li>
 *     <li>Certificate retrieval</li>
 *     <li>Student deletion and cleanup</li>
 *     <li>Inter-service communication with Course Service</li>
 * </ul>
 * </p>
 *
 * <p>
 * Integrates with:
 * <ul>
 *     <li>{@code CourseClient} (Feign) for course validation and retrieval</li>
 *     <li>Local repositories for persistence</li>
 * </ul>
 * </p>
 */
@Service
@Slf4j
public class StudentService {

    private final StudentRepository studentRepository;

    private final EnrollmentRepository enrollmentRepository;

    private final CourseClient courseClient;

    private final CertificateRepository certificateRepository;

    private final StudentCourseProgressRepository studentCourseProgressRepository;
    PasswordEncoder passwordEncoder;
    /**
     * Constructor-based dependency injection.
     *
     * @param studentRepository                repository for student persistence
     * @param enrollmentRepository             repository for enrollment persistence
     * @param courseClient                     Feign client for Course Service
     * @param certificateRepository            repository for certificate persistence
     * @param studentCourseProgressRepository  repository for tracking course progress
     */
    StudentService(StudentRepository studentRepository,EnrollmentRepository enrollmentRepository,CourseClient courseClient,CertificateRepository certificateRepository,StudentCourseProgressRepository studentCourseProgressRepository,PasswordEncoder passwordEncoder ) {
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.courseClient = courseClient;
        this.certificateRepository = certificateRepository;
        this.studentCourseProgressRepository = studentCourseProgressRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Enrolls a student in a course.
     *
     * <p>
     * Process:
     * <ol>
     *     <li>Validate course existence via Course Service</li>
     *     <li>Validate student existence locally</li>
     *     <li>Ensure student is not already enrolled</li>
     *     <li>Create Enrollment and StudentCourseProgress record</li>
     * </ol>
     * </p>
     *
     * @param studentName student username
     * @param courseName  course name
     * @return persisted Enrollment entity
     * @throws ResponseStatusException if validation fails
     */
    public Enrollment enroll(String studentName, String courseName) {

        // Normalize course name to enforce case-insensitive uniqueness
        String normalizedCourse = normalizeCourseName(courseName);
        log.info("hii enroll");
        // 1) Check course exists (remote)
        Boolean exists = courseClient.existsByCourseName(courseName);
        if (!exists) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found: " + courseName);
        }

        // 2) Check student exists (local)
        Student student = studentRepository.findByStudentName(studentName)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found: " + studentName));

        for(Enrollment enrollment : student.getEnrollments()) {
                if(enrollment.getCourseName().equals(courseName)){
                    throw new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Student '" + studentName + "' is already enrolled in course '" + courseName + "'"
                    );
                }
        }
        // 4) Create & persist
        Enrollment enrollment = new Enrollment(courseName);

        student.addEnrollment(enrollment);
        studentRepository.save(student);

        StudentCourseProgress progress = new StudentCourseProgress();
        progress.setCourseName(normalizedCourse);
        progress.setStudentName(student.getStudentName());
        studentCourseProgressRepository.save(progress);


        try {
            // Save directly or via cascade on student—direct save is simpler and avoids collection pitfalls
            return enrollmentRepository.save(enrollment);
        } catch (DataIntegrityViolationException ex) {
            // 5) Race-condition safety: if two requests hit at once
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Student is already enrolled in this course", ex);
        }
    }

    /**
     * Normalizes course name for case-insensitive comparison.
     *
     * @param name raw course name
     * @return trimmed and lowercase course name
     */
    private String normalizeCourseName(String name) {

        return name == null ? null : name.trim().toLowerCase();
    }
    /**
     * Normalizes student identifier for consistency.
     *
     * @param studentName raw student name
     * @return trimmed and lowercase student name
     */
    private String normalizeEmail(String studentName) {
        return studentName == null ? null : studentName.trim().toLowerCase();
    }


    /**
     * Retrieves a student by username.
     *
     * @param studentName student username
     * @return Student entity
     * @throws ResourceNotFoundException if not found
     */

    public Student getStudent(String studentName) {
        return studentRepository.findByStudentName(studentName)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentName));
    }

    /**
     * Registers a new student.
     *
     * <p>
     * Ensures username uniqueness and encodes password before saving.
     * </p>
     *
     * @param student student entity containing registration details
     * @return persisted Student entity
     * @throws ResponseStatusException if username already exists
     */
    public Student createStudent(Student student) {
        Boolean existing = studentRepository.existsByStudentName(student.getStudentName());
        if (Boolean.TRUE.equals(existing)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Student with username '" + student.getStudentName()+ "' already exists"
            );
        }
        Student newstudent = new Student(
                student.getStudentName(),
                student.getEmail(),
                passwordEncoder.encode(student.getPassword())
        );
        return studentRepository.save(newstudent);
    }

    /**
     * Updates student profile information.
     *
     * <p>
     * Only non-null fields from {@link StudentDTO} are applied.
     * </p>
     *
     * @param studentName    current student username
     * @param updatedStudent updated student DTO
     * @return updated Student entity
     * @throws ResourceNotFoundException if student does not exist
     */
    public Student updateStudent(String studentName, StudentDTO updatedStudent) {
        Student existingStudent = studentRepository.findByStudentName(studentName)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentName));
    if(existingStudent!=null) {
        // Update only if a non-empty value is provided
        if (updatedStudent.getStudentName() != null) {
            existingStudent.setStudentName(updatedStudent.getStudentName());
        }

        if (updatedStudent.getEmail() != null) {
            existingStudent.setEmail(updatedStudent.getEmail());
        }

        return studentRepository.save(existingStudent);
    }
    return null;
    }

    /**
     * Deletes a student and associated data.
     *
     * <p>
     * Deletes:
     * <ul>
     *     <li>Enrollments</li>
     *     <li>Certificates</li>
     *     <li>Student record</li>
     * </ul>
     * </p>
     *
     * @param studentName student username
     */
   public void deleteStudent(String studentName)
    {
        Optional<Student> studentOptional=studentRepository.findByStudentName(studentName);
        if(studentOptional.isPresent()) {
            Student student = studentOptional.get();
            for (Enrollment e : student.getEnrollments()) {
                enrollmentRepository.deleteById(e.getEnrollmentId());
            }
        }
        certificateRepository.deleteByStudentName(studentName);
         studentRepository.deleteByStudentName(studentName);
    }


    /* ---------- AUTHENTICATION ---------- */

    /**
     * Authenticates a student using username and password.
     *
     * @param request login request DTO
     * @return authenticated Student entity
     * @throws RuntimeException         if username not found
     * @throws IllegalArgumentException if password mismatch
     */

    public Student authenticate(LoginRequest request) {

        Student student =studentRepository.findByStudentName(request.getUserName())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!passwordEncoder.matches(
                request.getPassword(),
                student.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        return student;
    }


    /**
     * Retrieves all available courses from Course Service.
     *
     * @return list of {@link CourseDTO}
     */
    public List<CourseDTO> getAllCourses() {
        return courseClient.getAllCourses();
    }
}
