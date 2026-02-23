package com.eLearning.student_service.service;

import com.elearning.student_service.dto.LoginRequest;
import com.elearning.student_service.feign.CourseClient;
import com.elearning.student_service.model.Enrollment;
import com.elearning.student_service.model.Student;
import com.elearning.student_service.repo.CertificateRepository;
import com.elearning.student_service.repo.EnrollmentRepository;
import com.elearning.student_service.repo.StudentCourseProgressRepository;
import com.elearning.student_service.repo.StudentRepository;
import com.elearning.student_service.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;
    @Mock
    private EnrollmentRepository enrollmentRepository;
    @Mock
    private CourseClient courseClient;
    @Mock
    private CertificateRepository certificateRepository;
    @Mock
    private StudentCourseProgressRepository studentCourseProgressRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private StudentService studentService;

    private Student mockStudent;

    @BeforeEach
    void setUp() {
        mockStudent = new Student("JohnDoe", "john@gmail.com", "encodedPass");
        mockStudent.setEnrollments(new ArrayList<>());
    }

    @Test
    @DisplayName("Should successfully enroll a student in a course")
    void enroll_Success() {
        // Arrange
        String courseName = "Java Basics";
        String normalizedCourse = "java basics";
        when(courseClient.existsByCourseName(normalizedCourse)).thenReturn(true);
        when(studentRepository.findByStudentName("JohnDoe")).thenReturn(Optional.of(mockStudent));
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        Enrollment result = studentService.enroll("JohnDoe", courseName);

        // Assert
        assertNotNull(result);
        assertEquals(normalizedCourse, result.getCourseName());
        verify(studentRepository, times(1)).save(mockStudent);
        verify(studentCourseProgressRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Should throw exception if course does not exist")
    void enroll_CourseNotFound() {
        when(courseClient.existsByCourseName("unknown")).thenReturn(false);

        assertThrows(ResponseStatusException.class, () -> {
            studentService.enroll("JohnDoe", "unknown");
        });
    }

    @Test
    @DisplayName("Should create a new student with encoded password")
    void createStudent_Success() {
        // Arrange
        Student inputStudent = new Student("NewUser", "test@test.com", "rawPass");
        when(studentRepository.existsByStudentName("NewUser")).thenReturn(false);
        when(passwordEncoder.encode("rawPass")).thenReturn("encodedPass");
        when(studentRepository.save(any(Student.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        Student result = studentService.createStudent(inputStudent);

        // Assert
        assertEquals("encodedPass", result.getPassword());
        verify(studentRepository).save(any(Student.class));
    }

    @Test
    @DisplayName("Should throw exception if student name already exists")
    void createStudent_Conflict() {
        when(studentRepository.existsByStudentName("JohnDoe")).thenReturn(true);

        assertThrows(ResponseStatusException.class, () -> {
            studentService.createStudent(mockStudent);
        });
    }

    @Test
    @DisplayName("Should authenticate student with correct credentials")
    void authenticate_Success() {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUserName("JohnDoe");
        loginRequest.setPassword("rawPass");

        when(studentRepository.findByStudentName("JohnDoe")).thenReturn(Optional.of(mockStudent));
        when(passwordEncoder.matches("rawPass", "encodedPass")).thenReturn(true);

        // Act
        Student result = studentService.authenticate(loginRequest);

        // Assert
        assertNotNull(result);
        assertEquals("JohnDoe", result.getStudentName());
    }

    @Test
    @DisplayName("Should fail authentication with wrong password")
    void authenticate_WrongPassword() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUserName("JohnDoe");
        loginRequest.setPassword("wrongPass");

        when(studentRepository.findByStudentName("JohnDoe")).thenReturn(Optional.of(mockStudent));
        when(passwordEncoder.matches("wrongPass", "encodedPass")).thenReturn(false);

        assertThrows(RuntimeException.class, () -> {
            studentService.authenticate(loginRequest);
        });
    }
}