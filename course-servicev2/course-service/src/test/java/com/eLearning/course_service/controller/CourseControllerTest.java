package com.eLearning.course_service.controller;
import com.elearning.course_service.controller.CourseController;
import com.elearning.course_service.dto.*;
import com.elearning.course_service.model.Course;
import com.elearning.course_service.model.Instructor;
import com.elearning.course_service.security.JwtUtil;
import com.elearning.course_service.service.CourseService;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(CourseController.class)
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CourseService courseService;

    @MockitoBean
    private JwtUtil jwtUtil;

    /* ---------------- REGISTER ---------------- */

    @Test
    void registerInstructor_shouldReturnInstructor() throws Exception {

        Instructor instructor = new Instructor();
        instructor.setInstructorName("John");

        Mockito.when(courseService.createInstructor(any(Instructor.class)))
                .thenReturn(instructor);

        mockMvc.perform(post("/api/courses/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "instructorName": "John",
                                  "password": "123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.instructorName").value("John"));
    }

    /* ---------------- LOGIN SUCCESS ---------------- */

    @Test
    void login_shouldReturnToken_whenValidCredentials() throws Exception {

        Instructor instructor = new Instructor();
        instructor.setInstructorName("John");

        Mockito.when(courseService.authenticate(any(LoginRequest.class)))
                .thenReturn(instructor);

        Mockito.when(jwtUtil.generateToken("John"))
                .thenReturn("mocked-token");

        mockMvc.perform(post("/api/courses/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "John",
                                  "password": "123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("mocked-token"));
    }

    /* ---------------- LOGIN FAILURE ---------------- */

    @Test
    void login_shouldReturnUnauthorized_whenInvalidCredentials() throws Exception {

        Mockito.when(courseService.authenticate(any(LoginRequest.class)))
                .thenThrow(new RuntimeException("Invalid"));

        mockMvc.perform(post("/api/courses/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "wrong",
                                  "password": "wrong"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.token").value("invalid credentials found"));
    }

    /* ---------------- CREATE COURSE ---------------- */

    @Test
    void createCourse_shouldReturnCreatedCourse() throws Exception {

        Course course = new Course();
        course.setCourseName("Java");

        Mockito.when(courseService.createCourse(any(), any(Course.class)))
                .thenReturn(course);

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "courseName": "Java"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseName").value("Java"));
    }

    /* ---------------- SEARCH COURSE ---------------- */

    @Test
    void getCourse_shouldReturnCourse() throws Exception {

        Course course = new Course();
        course.setCourseName("Java");

        Mockito.when(courseService.getCourseByName("Java"))
                .thenReturn(course);

        mockMvc.perform(get("/api/courses/search/Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseName").value("Java"));
    }

    /* ---------------- EXISTS ---------------- */

    @Test
    void existsByCourseName_shouldReturnTrue() throws Exception {

        Mockito.when(courseService.existsByCourseName("Java"))
                .thenReturn(true);

        mockMvc.perform(get("/api/courses/exists")
                        .param("courseName", "Java"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    /* ---------------- GET ALL ---------------- */

    @Test
    void getAllCourses_shouldReturnList() throws Exception {

        Course course = new Course();
        course.setCourseName("Java");

        Mockito.when(courseService.getAllCourses())
                .thenReturn(List.of(course));

        mockMvc.perform(get("/api/courses/getAllCourses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].courseName").value("Java"));
    }

    /* ---------------- UPDATE ---------------- */

    @Test
    void updateCourse_shouldReturnUpdatedCourse() throws Exception {

        Course updated = new Course();
        updated.setCourseName("Java");

        Mockito.when(courseService.updateCourse(any(), any(Course.class)))
                .thenReturn(updated);

        mockMvc.perform(put("/api/courses/Java")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "courseName": "Java"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseName").value("Java"));
    }

    /* ---------------- DELETE ---------------- */

    @Test
    void deleteCourse_shouldReturnNoContent() throws Exception {

        mockMvc.perform(delete("/api/courses/1"))
                .andExpect(status().isNoContent());
    }

    /* ---------------- REQUIREMENTS ---------------- */

    @Test
    void getRequirements_shouldReturnDTO() throws Exception {

        ItemDTO video1 = new ItemDTO("Intro Video", "http://video1.com", 1);
        ItemDTO quiz1 = new ItemDTO("Quiz 1", "http://quiz1.com", 1);

        CourseRequirementsDTO dto = new CourseRequirementsDTO(
                "C1",
                "Java",
                List.of(video1),
                List.of(quiz1),
                2
        );

        Mockito.when(courseService.getRequirements("Java"))
                .thenReturn(dto);

        mockMvc.perform(get("/api/courses/requirements")
                        .param("courseName", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseId").value("C1"))
                .andExpect(jsonPath("$.courseName").value("Java"))
                .andExpect(jsonPath("$.totalItems").value(2))
                .andExpect(jsonPath("$.videos[0].name").value("Intro Video"))
                .andExpect(jsonPath("$.videos[0].url").value("http://video1.com"))
                .andExpect(jsonPath("$.videos[0].orderNumber").value(1))
                .andExpect(jsonPath("$.quizzes[0].name").value("Quiz 1"))
                .andExpect(jsonPath("$.quizzes[0].url").value("http://quiz1.com"))
                .andExpect(jsonPath("$.quizzes[0].orderNumber").value(1));
    }

}
