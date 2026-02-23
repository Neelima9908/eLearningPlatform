package com.elearning.certificate_service.controller;
import com.elearning.certificate_service.dto.CertificateResponse;
import com.elearning.certificate_service.dto.LoginRequest;
import com.elearning.certificate_service.dto.LoginResponse;
import com.elearning.certificate_service.model.Admin;
import com.elearning.certificate_service.model.Certificate;
import com.elearning.certificate_service.dto.CertificateRequest;
import com.elearning.certificate_service.repo.CertificateRepository;
import com.elearning.certificate_service.security.JwtUtil;
import com.elearning.certificate_service.service.CertificateService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * REST Controller for managing Certificates and Admin authentication.
 *
 * <p>
 * This controller provides endpoints for:
 * <ul>
 *     <li>Admin registration and login</li>
 *     <li>Issuing certificates</li>
 *     <li>Fetching certificates</li>
 *     <li>Validating certificates</li>
 *     <li>Testing externalized configuration</li>
 * </ul>
 * </p>
 *
 * Base URL: /api/certificates
 */
@RestController
@RequestMapping("/api/certificates")
public class CertificateController {

    private CertificateService certificateService;
    private CertificateRepository repo;
    JwtUtil jwtUtil;

    /**
     * Constructor-based dependency injection.
     *
     * @param certficateService the certificate service
     * @param repo              the certificate repository
     * @param jwtUtil           utility class for JWT generation
     */

    CertificateController(CertificateService certficateService,CertificateRepository repo,JwtUtil jwtUtil) {
        this.certificateService = certficateService;
        this.repo = repo;
        this.jwtUtil = jwtUtil;
    }
    @PostMapping("/register")
    public ResponseEntity<Admin> register(
            @Valid @RequestBody Admin admin) {

        return ResponseEntity.ok(certificateService.createAdmin(admin));
    }

    /* ---------- LOGIN ---------- */
    /**
     * Authenticates an Admin and generates a JWT token.
     *
     * @param request login credentials (username and password)
     * @return JWT token if authentication is successful,
     *         otherwise returns 401 Unauthorized
     */

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        try {
            Admin admin = certificateService.authenticate(request);
            String token = jwtUtil.generateToken(admin.getAdminName());
            return ResponseEntity.ok(new LoginResponse(token));
        } catch (RuntimeException _) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new LoginResponse("invalid credentials found"));
        }
    }

    /**
     * Issues a certificate for a student.
     *
     * <p>
     * This endpoint is idempotent:
     * If a certificate already exists for the same student and course,
     * the existing certificate is returned instead of creating a new one.
     * </p>
     *
     * @param request certificate issuance request
     * @return issued or existing certificate details
     */

    /**
     * Converts a Certificate entity into a CertificateResponse DTO.
     *
     * @param c the certificate entity
     * @return certificate response DTO
     */



    /**
     * Retrieves a certificate by its ID.
     *
     * @param adminName authenticated admin principal
     * @param certificateId unique certificate identifier
     * @return certificate details
     */

    @GetMapping("/{certificateId}")
    public ResponseEntity<CertificateResponse> getCertificate(@AuthenticationPrincipal Admin adminName,@PathVariable String certificateId) {
        return ResponseEntity.ok(certificateService.getCertificate(certificateId));
    }

    /**
     * Retrieves all certificates issued to a specific student.
     * @param studentName student name
     * @return list of certificates for the student
     */

    @GetMapping("/student")
    public ResponseEntity<List<CertificateResponse>> getCertificatesByStudent(@RequestParam("studentName") String studentName) {
        return ResponseEntity.ok(certificateService.getCertificatesByStudent(studentName));
    }

    /**
     * Retrieves all certificates in the system.
     *
     * @param adminName authenticated admin principal
     * @return list of all certificates
     */

    @GetMapping
    public ResponseEntity<List<CertificateResponse>> getAllCertificates(@AuthenticationPrincipal Admin adminName) {
        return ResponseEntity.ok(certificateService.getAllCertificates());
    }

    /**
     * Validates a certificate by its ID.
     *
     * @param certificateId certificate identifier
     * @return true if certificate is valid, otherwise false
     */

    @PostMapping("/{certificateId}/validate")
    public ResponseEntity<Boolean> validateCertificate(@PathVariable String certificateId) {
        return ResponseEntity.ok(certificateService.validateCertificate(certificateId));
    }
}


