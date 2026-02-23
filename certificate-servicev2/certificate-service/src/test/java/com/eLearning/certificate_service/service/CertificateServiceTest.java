package com.eLearning.certificate_service.service;

import com.elearning.certificate_service.dto.CertificateRequest;
import com.elearning.certificate_service.dto.CertificateResponse;
import com.elearning.certificate_service.dto.LoginRequest;
import com.elearning.certificate_service.model.Admin;
import com.elearning.certificate_service.model.Certificate;
import com.elearning.certificate_service.repo.AdminRepository;
import com.elearning.certificate_service.repo.CertificateRepository;

import com.elearning.certificate_service.service.CertificateService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CertificateServiceTest {

    @Mock
    private CertificateRepository certificateRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AdminRepository adminRepository;

    @InjectMocks
    private CertificateService certificateService;

    private Admin admin;

    @BeforeEach
    void setup() {
        admin = new Admin("admin1", "admin@mail.com", "encodedPassword");
    }

    // ========================= ADMIN TESTS =========================

    @Test
    void shouldCreateAdminSuccessfully() {

        when(adminRepository.existsByAdminName("admin1")).thenReturn(false);
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");

        Admin input = new Admin("admin1", "admin@mail.com", "password");

        when(adminRepository.save(any(Admin.class))).thenReturn(admin);

        Admin result = certificateService.createAdmin(input);

        assertEquals("admin1", result.getAdminName());
        verify(adminRepository).save(any(Admin.class));
    }

    @Test
    void shouldThrowIfAdminAlreadyExists() {

        when(adminRepository.existsByAdminName("admin1")).thenReturn(true);

        Admin input = new Admin("admin1", "admin@mail.com", "password");

        assertThrows(Exception.class, () ->
                certificateService.createAdmin(input));

        verify(adminRepository, never()).save(any());
    }

    // ========================= AUTH TESTS =========================

    @Test
    void shouldAuthenticateSuccessfully() {

        when(adminRepository.findByAdminName("admin1"))
                .thenReturn(Optional.of(admin));

        when(passwordEncoder.matches("password", "encodedPassword"))
                .thenReturn(true);

        LoginRequest request = new LoginRequest("admin1", "password");

        Admin result = certificateService.authenticate(request);

        assertEquals("admin1", result.getAdminName());
    }

    @Test
    void shouldFailAuthenticationIfPasswordWrong() {

        when(adminRepository.findByAdminName("admin1"))
                .thenReturn(Optional.of(admin));

        when(passwordEncoder.matches("wrong", "encodedPassword"))
                .thenReturn(false);

        LoginRequest request = new LoginRequest("admin1", "wrong");

        assertThrows(IllegalArgumentException.class, () ->
                certificateService.authenticate(request));
    }

    // ========================= CERTIFICATE TESTS =========================

    @Test
    void shouldReturnCertificateById() {

        Certificate cert = new Certificate();
        cert.setCertificateId("c1");
        cert.setStudentName("john");
        cert.setCourseName("java");
        cert.setIssuanceDate(LocalDateTime.now());
        cert.setCompletionDate(LocalDateTime.now());
        cert.setIsValid(true);

        when(certificateRepository.findById("c1"))
                .thenReturn(Optional.of(cert));

        CertificateResponse response =
                certificateService.getCertificate("c1");

        assertEquals("john", response.getStudentName());
    }

    @Test
    void shouldValidateCertificate() {

        Certificate cert = new Certificate();
        cert.setCertificateId("c1");
        cert.setIsValid(true);

        when(certificateRepository.findById("c1"))
                .thenReturn(Optional.of(cert));

        Boolean valid = certificateService.validateCertificate("c1");

        assertTrue(valid);
    }

    @Test
    void shouldReturnCertificatesByStudent() {

        Certificate cert = new Certificate();
        cert.setCertificateId("c1");
        cert.setStudentName("john");
        cert.setCourseName("java");
        cert.setIssuanceDate(LocalDateTime.now());
        cert.setCompletionDate(LocalDateTime.now());
        cert.setIsValid(true);

        when(certificateRepository.findByStudentName("john"))
                .thenReturn(List.of(cert));

        List<CertificateResponse> list =
                certificateService.getCertificatesByStudent("john");

        assertEquals(1, list.size());
    }

    // ========================= KAFKA LISTENER TEST =========================

    @Test
    void shouldIssueCertificateWhenNotExists() {

        CertificateRequest request = new CertificateRequest(
                "john",
                "java",
                LocalDateTime.now()
        );

        when(certificateRepository.existsByStudentNameAndCourseName("john", "java"))
                .thenReturn(false);

        certificateService.issueCertificate(request);

        verify(certificateRepository).save(any(Certificate.class));
    }

    @Test
    void shouldNotDuplicateCertificate() {

        CertificateRequest request = new CertificateRequest(
                "john",
                "java",
                LocalDateTime.now()
        );

        when(certificateRepository.existsByStudentNameAndCourseName("john", "java"))
                .thenReturn(true);

        when(certificateRepository.findAll()).thenReturn(List.of());

        assertThrows(RuntimeException.class, () ->
                certificateService.issueCertificate(request));

    }
}
