package com.eLearning.certificate_service.controller;

import com.elearning.certificate_service.controller.CertificateController;
import com.elearning.certificate_service.dto.*;
import com.elearning.certificate_service.model.Admin;
import com.elearning.certificate_service.service.CertificateService;
import com.elearning.certificate_service.repo.CertificateRepository;
import com.elearning.certificate_service.security.JwtUtil;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CertificateController.class)
class CertificateControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CertificateService certificateService;

    @MockitoBean
    private CertificateRepository certificateRepository;

    @MockitoBean
    private JwtUtil jwtUtil;

    /* ---------------- REGISTER TEST ---------------- */

    @Test
    void registerAdmin_shouldReturnAdmin() throws Exception {

        Admin admin = new Admin();
        admin.setAdminName("admin1");
        admin.setPassword("password");

        Mockito.when(certificateService.createAdmin(any(Admin.class)))
                .thenReturn(admin);

        mockMvc.perform(post("/api/certificates/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "adminName": "admin1",
                                  "password": "password"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.adminName").value("admin1"));
    }

    /* ---------------- LOGIN SUCCESS ---------------- */

    @Test
    void login_shouldReturnToken_whenValidCredentials() throws Exception {

        LoginRequest request = new LoginRequest("admin1", "password");
        Admin admin = new Admin();
        admin.setAdminName("admin1");

        Mockito.when(certificateService.authenticate(any(LoginRequest.class)))
                .thenReturn(admin);

        Mockito.when(jwtUtil.generateToken("admin1"))
                .thenReturn("mocked-jwt-token");

        mockMvc.perform(post("/api/certificates/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "admin1",
                                  "password": "password"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("mocked-jwt-token"));
    }

    /* ---------------- LOGIN FAILURE ---------------- */

    @Test
    void login_shouldReturnUnauthorized_whenInvalidCredentials() throws Exception {

        Mockito.when(certificateService.authenticate(any(LoginRequest.class)))
                .thenThrow(new RuntimeException("Invalid"));

        mockMvc.perform(post("/api/certificates/login")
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

    /* ---------------- GET CERTIFICATE BY ID ---------------- */

    @Test
    void getCertificate_shouldReturnCertificate() throws Exception {

        CertificateResponse response = new CertificateResponse();
        response.setCertificateId("123");

        Mockito.when(certificateService.getCertificate("123"))
                .thenReturn(response);

        mockMvc.perform(get("/api/certificates/123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.certificateId").value("123"));
    }

    /* ---------------- GET CERTIFICATES BY STUDENT ---------------- */

    @Test
    void getCertificatesByStudent_shouldReturnList() throws Exception {

        CertificateResponse response = new CertificateResponse();
        response.setStudentName("John");

        Mockito.when(certificateService.getCertificatesByStudent("John"))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/certificates/student")
                        .param("studentName", "John"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentName").value("John"));
    }

    /* ---------------- GET ALL CERTIFICATES ---------------- */

    @Test
    void getAllCertificates_shouldReturnList() throws Exception {

        CertificateResponse response = new CertificateResponse();
        response.setCertificateId("111");

        Mockito.when(certificateService.getAllCertificates())
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/certificates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].certificateId").value("111"));
    }

    /* ---------------- VALIDATE CERTIFICATE ---------------- */

    @Test
    void validateCertificate_shouldReturnTrue() throws Exception {

        Mockito.when(certificateService.validateCertificate("123"))
                .thenReturn(true);

        mockMvc.perform(post("/api/certificates/123/validate"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }
}
