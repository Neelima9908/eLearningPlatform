package com.eLearning.course_service.service;

import com.elearning.course_service.dto.*;
import com.elearning.course_service.exception.ResourceNotFoundException;
import com.elearning.course_service.model.Course;
import com.elearning.course_service.model.CourseItem;
import com.elearning.course_service.model.Instructor;
import com.elearning.course_service.repo.CourseRepository;
import com.elearning.course_service.repo.InstructorRepository;

import com.elearning.course_service.service.CourseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private InstructorRepository instructorRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private CourseService courseService;

    private Instructor instructor;

    @BeforeEach
    void setup() {
        instructor = new Instructor("John", "john@gmail.com", "pass");
    }

    /* ================= CREATE INSTRUCTOR ================= */

    @Test
    void createInstructor_success() {
        Mockito.when(instructorRepository.existsByInstructorName("John"))
                .thenReturn(false);
        Mockito.when(passwordEncoder.encode("pass"))
                .thenReturn("encoded");
        Mockito.when(instructorRepository.save(any()))
                .thenReturn(instructor);

        Instructor result = courseService.createInstructor(instructor);

        assertNotNull(result);
    }

    @Test
    void createInstructor_conflict() {
        Mockito.when(instructorRepository.existsByInstructorName("John"))
                .thenReturn(true);

        assertThrows(ResponseStatusException.class,
                () -> courseService.createInstructor(instructor));
    }

    /* ================= CREATE COURSE ================= */

    @Test
    void createCourse_success() {
        Course course = new Course();
        course.setCourseName("Java");

        Mockito.when(courseRepository.existsByCourseName("Java"))
                .thenReturn(false);
        Mockito.when(courseRepository.save(any()))
                .thenReturn(course);

        Course result = courseService.createCourse("John", course);

        assertEquals("Java", result.getCourseName());
    }

    @Test
    void createCourse_conflict_exists() {
        Course course = new Course();
        course.setCourseName("Java");

        Mockito.when(courseRepository.existsByCourseName("Java"))
                .thenReturn(true);

        assertThrows(ResponseStatusException.class,
                () -> courseService.createCourse("John", course));
    }

    @Test
    void createCourse_dataIntegrityViolation() {
        Course course = new Course();
        course.setCourseName("Java");

        Mockito.when(courseRepository.existsByCourseName("Java"))
                .thenReturn(false);
        Mockito.when(courseRepository.save(any()))
                .thenThrow(new DataIntegrityViolationException("error"));

        assertThrows(ResponseStatusException.class,
                () -> courseService.createCourse("John", course));
    }

    /* ================= GET COURSE ================= */

    @Test
    void getCourseByName_success() {
        Course course = new Course();
        Mockito.when(courseRepository.findByCourseName("Java"))
                .thenReturn(Optional.of(course));

        assertNotNull(courseService.getCourseByName("Java"));
    }

    @Test
    void getCourseByName_notFound() {
        Mockito.when(courseRepository.findByCourseName("Java"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> courseService.getCourseByName("Java"));
    }

    /* ================= UPDATE COURSE ================= */

    @Test
    void updateCourse_success() {
        Course existing = new Course();
        existing.setCourseName("Java");

        Course updated = new Course();
        updated.setCourseName("Java Updated");

        Mockito.when(courseRepository.findByCourseName("Java"))
                .thenReturn(Optional.of(existing));
        Mockito.when(courseRepository.save(any()))
                .thenReturn(existing);

        Course result = courseService.updateCourse("Java", updated);

        assertNotNull(result);
    }

    @Test
    void updateCourse_notFound() {
        Mockito.when(courseRepository.findByCourseName("Java"))
                .thenReturn(Optional.empty());

        Course result = courseService.updateCourse("Java", new Course());

        assertNull(result);
    }

    /* ================= DELETE COURSE ================= */

    @Test
    void deleteCourse_success() {
        courseService.deleteCourse("1");
        Mockito.verify(courseRepository).deleteById("1");
    }

    /* ================= AUTHENTICATE ================= */

    @Test
    void authenticate_success() {
        LoginRequest request = new LoginRequest("John", "pass");

        Mockito.when(instructorRepository.findByInstructorName("John"))
                .thenReturn(Optional.of(instructor));
        Mockito.when(passwordEncoder.matches("pass", "pass"))
                .thenReturn(true);

        Instructor result = courseService.authenticate(request);

        assertNotNull(result);
    }

    @Test
    void authenticate_userNotFound() {
        LoginRequest request = new LoginRequest("John", "pass");

        Mockito.when(instructorRepository.findByInstructorName("John"))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> courseService.authenticate(request));
    }

    @Test
    void authenticate_wrongPassword() {
        LoginRequest request = new LoginRequest("John", "wrong");

        Mockito.when(instructorRepository.findByInstructorName("John"))
                .thenReturn(Optional.of(instructor));
        Mockito.when(passwordEncoder.matches("wrong", "pass"))
                .thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> courseService.authenticate(request));
    }

    /* ================= GET ALL ================= */

    @Test
    void getAllCourses() {
        Mockito.when(courseRepository.findAll())
                .thenReturn(List.of(new Course()));

        assertEquals(1, courseService.getAllCourses().size());
    }

    /* ================= EXISTS ================= */

    @Test
    void existsByCourseName() {
        Mockito.when(courseRepository.existsByCourseName("Java"))
                .thenReturn(true);

        assertTrue(courseService.existsByCourseName("Java"));
    }

    /* ================= REQUIREMENTS ================= */

    @Test
    void getRequirements_success() {

        Course course = new Course();
        course.setCourseId("C1");
        course.setCourseName("Java");

        // Create video item
        CourseItem videoItem = new CourseItem("url1", 1);

        Map<String, CourseItem> videos = new LinkedHashMap<>();
        videos.put("Intro Video", videoItem);

        // Create quiz item
        CourseItem quizItem = new CourseItem("url2", 2);

        Map<String, CourseItem> quizzes = new LinkedHashMap<>();
        quizzes.put("Quiz 1", quizItem);

        course.setVideos(videos);
        course.setQuizzes(quizzes);

        Mockito.when(courseRepository.findByCourseName("Java"))
                .thenReturn(Optional.of(course));

        CourseRequirementsDTO dto = courseService.getRequirements("Java");

        // Assertions
        assertEquals("C1", dto.courseId());
        assertEquals("Java", dto.courseName());
        assertEquals(1, dto.videos().size());
        assertEquals(1, dto.quizzes().size());
        assertEquals(2, dto.totalItems());

        assertEquals("Intro Video", dto.videos().get(0).name());
        assertEquals("url1", dto.videos().get(0).url());
        assertEquals(1, dto.videos().get(0).orderNumber());

        assertEquals("Quiz 1", dto.quizzes().get(0).name());
        assertEquals("url2", dto.quizzes().get(0).url());
        assertEquals(2, dto.quizzes().get(0).orderNumber());
    }


    @Test
    void getRequirements_notFound() {
        Mockito.when(courseRepository.findByCourseName("Java"))
                .thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class,
                () -> courseService.getRequirements("Java"));
    }
}
