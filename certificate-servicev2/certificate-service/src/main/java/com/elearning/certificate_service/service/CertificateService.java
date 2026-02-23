package com.elearning.certificate_service.service;

import com.elearning.certificate_service.dto.CertificateRequest;
import com.elearning.certificate_service.dto.CertificateResponse;
import com.elearning.certificate_service.dto.LoginRequest;
import com.elearning.certificate_service.model.Admin;
import com.elearning.certificate_service.model.Certificate;
import com.elearning.certificate_service.repo.AdminRepository;
import com.elearning.certificate_service.repo.CertificateRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service layer responsible for handling business logic related to:
 * <ul>
 *     <li>Admin registration and authentication</li>
 *     <li>Certificate generation</li>
 *     <li>Certificate retrieval</li>
 *     <li>Certificate validation</li>
 * </ul>
 *
 * <p>
 * This class acts as an intermediary between the controller layer
 * and the repository layer.
 * </p>
 */
@Slf4j
@Service
public class CertificateService {

    private final CertificateRepository certificateRepository;
    PasswordEncoder passwordEncoder;
    AdminRepository adminRepository;

    /**
     * Constructor-based dependency injection.
     *
     * @param certificateRepository repository for certificate persistence
     * @param passwordEncoder       encoder for securing admin passwords
     * @param adminRepository       repository for admin persistence
     */

    CertificateService(CertificateRepository certificateRepository, PasswordEncoder passwordEncoder,AdminRepository adminRepository) {
        this.certificateRepository = certificateRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminRepository = adminRepository;

    }

    /**
     * Registers a new Admin.
     *
     * <p>
     * Checks if an admin with the same username already exists.
     * If yes, throws {@link ResponseStatusException} with HTTP 409 (CONFLICT).
     * Password is securely encoded before saving.
     * </p>
     *
     * @param admin the admin entity containing username, email, and password
     * @return the saved Admin entity
     * @throws ResponseStatusException if admin username already exists
     */

    public Admin createAdmin(Admin admin) {
        log.info("Admin registered");

        Boolean existing = adminRepository.existsByAdminName(admin.getAdminName());
        if (Boolean.TRUE.equals(existing)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Admin with username '" + admin.getAdminName() + "' already exists"
            );
        }

        Admin user = new Admin(
                admin.getAdminName(),
                admin.getEmail(),
                passwordEncoder.encode(admin.getPassword())
        );

        return adminRepository.save(user);
    }
    /**
     * Retrieves a certificate by its ID.
     *
     * @param certificateId unique certificate identifier
     * @return certificate details as {@link CertificateResponse}
     * @throws RuntimeException if certificate is not found
     */
    public CertificateResponse getCertificate(String certificateId) {
        return certificateRepository.findById(certificateId)
                .map(this::convertToDTO)
                .orElseThrow(() -> new RuntimeException("Certificate not found"));
    }

    /**
     * Retrieves all certificates associated with a specific student.
     *
     * @param studentName name of the student
     * @return list of certificates as {@link CertificateResponse}
     */

    public List<CertificateResponse> getCertificatesByStudent(String studentName) {
        log.info("getCertificatesByStudent");
        return certificateRepository.findByStudentName(studentName)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    /**
     * Retrieves all certificates in the system.
     *
     * @return list of all certificates as {@link CertificateResponse}
     */

    public List<CertificateResponse> getAllCertificates() {
        return certificateRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    /**
     * Validates whether a certificate is marked as valid.
     *
     * @param certificateId certificate identifier
     * @return true if certificate is valid, false otherwise
     * @throws RuntimeException if certificate is not found
     */

    public Boolean validateCertificate(String certificateId) {
        Certificate certificate = certificateRepository.findById(certificateId)
                .orElseThrow(() -> new RuntimeException("Certificate not found"));
        return certificate.getIsValid();
    }

    /**
     * Converts a {@link Certificate} entity into a {@link CertificateResponse} DTO.
     *
     * @param certificate certificate entity
     * @return certificate response DTO
     */
    private CertificateResponse convertToDTO(Certificate certificate) {
        return new CertificateResponse(
                certificate.getCertificateId(),
                certificate.getStudentName(),
                certificate.getCourseName(),
                certificate.getIssuanceDate(),
                certificate.getCompletionDate(),
                certificate.getIsValid()
        );
    }
    /**
     * Authenticates an admin using username and password.
     *
     * <p>
     * Verifies that the admin exists and that the provided password
     * matches the stored encoded password.
     * </p>
     *
     * @param request login request containing admin name and password
     * @return authenticated Admin entity
     * @throws RuntimeException      if admin is not found
     * @throws IllegalArgumentException if password does not match
     */
    public Admin authenticate(LoginRequest request) {
        Admin admin =adminRepository.findByAdminName(request.getAdminName())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!passwordEncoder.matches(
                request.getPassword(),
                admin.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        return admin;
    }

    @KafkaListener(topics="get-certificate",groupId = "management-service")
    public void issueCertificate(CertificateRequest request) {
        // Idempotency: avoid duplicates
        if (certificateRepository.existsByStudentNameAndCourseName(request.getStudentName(), request.getCourseName())) {
            certificateRepository.findAll().stream()
                    .filter(c -> c.getStudentName().equals(request.getStudentName())
                            && c.getCourseName().equals(request.getCourseName()))
                    .findFirst()
                    .orElseThrow(()->new RuntimeException("already issued Certificate to the student"+request.getStudentName()));
        }

        Certificate c = new Certificate();
        c.setCourseName(request.getCourseName());
        c.setStudentName(request.getStudentName());
        c.setCompletionDate(request.getCompletionDate());
        c.setIssuanceDate(LocalDateTime.now());
        c.setIsValid(true);
        certificateRepository.save(c);
    }
}
