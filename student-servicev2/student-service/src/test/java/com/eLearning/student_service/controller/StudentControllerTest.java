package com.eLearning.student_service.controller;

import com.elearning.student_service.controller.StudentController;
import com.elearning.student_service.dto.*;
import com.elearning.student_service.feign.CertificateClient;
import com.elearning.student_service.model.Enrollment;
import com.elearning.student_service.model.Student;
import com.elearning.student_service.security.JwtUtil;
import com.elearning.student_service.service.StudentService;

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

@WebMvcTest(StudentController.class)
@AutoConfigureMockMvc(addFilters = false)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    @MockitoBean
    private CertificateClient certificateClient;

    @MockitoBean
    private JwtUtil jwtUtil;

    /* ---------------- REGISTER ---------------- */

    @Test
    void createStudent_shouldReturnStudent() throws Exception {

        Student student = new Student();
        student.setStudentName("John");

        Mockito.when(studentService.createStudent(any(Student.class)))
                .thenReturn(student);

        mockMvc.perform(post("/api/students/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "studentName": "John",
                                  "password": "123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentName").value("John"));
    }

    /* ---------------- LOGIN SUCCESS ---------------- */

    @Test
    void login_shouldReturnToken_whenValidCredentials() throws Exception {

        Student student = new Student();
        student.setStudentName("John");

        Mockito.when(studentService.authenticate(any(LoginRequest.class)))
                .thenReturn(student);

        Mockito.when(jwtUtil.generateToken("John"))
                .thenReturn("mocked-token");

        mockMvc.perform(post("/api/students/login")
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

        Mockito.when(studentService.authenticate(any(LoginRequest.class)))
                .thenThrow(new RuntimeException("Invalid"));

        mockMvc.perform(post("/api/students/login")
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

    /* ---------------- ENROLL ---------------- */

    @Test
    void enroll_shouldReturnEnrollment() throws Exception {

        Enrollment enrollment = new Enrollment();
        enrollment.setCourseName("Java");

        Mockito.when(studentService.enroll("John", "Java"))
                .thenReturn(enrollment);

        mockMvc.perform(post("/api/students/enroll")
                        .param("courseName", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseName").value("Java"));
    }

    /* ---------------- GET ALL COURSES ---------------- */

    @Test
    void getAllCourses_shouldReturnList() throws Exception {

        CourseDTO dto = new CourseDTO();
        dto.setCourseName("Java");

        Mockito.when(studentService.getAllCourses())
                .thenReturn(List.of(dto));

        mockMvc.perform(get("/api/students/getAllCourses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].courseName").value("Java"));
    }

    /* ---------------- GET STUDENT ---------------- */

    @Test
    void getStudent_shouldReturnStudent() throws Exception {

        Student student = new Student();
        student.setStudentName("John");

        Mockito.when(studentService.getStudent("John"))
                .thenReturn(student);

        mockMvc.perform(get("/api/students/getStudent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentName").value("John"));
    }

    /* ---------------- UPDATE STUDENT ---------------- */

    @Test
    void updateStudent_shouldReturnUpdatedStudent() throws Exception {

        Student updated = new Student();
        updated.setStudentName("John");

        Mockito.when(studentService.updateStudent(any(), any(StudentDTO.class)))
                .thenReturn(updated);

        mockMvc.perform(put("/api/students/updateStudent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "john@gmail.com"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentName").value("John"));
    }

    /* ---------------- DELETE STUDENT ---------------- */

    @Test
    void deleteStudent_shouldReturnSuccessMessage() throws Exception {

        mockMvc.perform(delete("/api/students"))
                .andExpect(status().isOk())
                .andExpect(content().string("student with name null deleted successfully"));
    }

    /* ---------------- GET CERTIFICATES ---------------- */

    @Test
    void getCertificates_shouldReturnList() throws Exception {

        CertificateResponse response = new CertificateResponse();
        response.setCourseName("Java");

        Mockito.when(certificateClient.getCertificatesByStudent(any()))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/students/getCertificate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].courseName").value("Java"));
    }
}
