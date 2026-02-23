package com.elearning.certificate_service.repo;

import com.elearning.certificate_service.model.Certificate;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CertificateRepository extends MongoRepository<Certificate, String> {
    List<Certificate> findByStudentName(String studentName);
    boolean existsByStudentNameAndCourseName(String studentName, String courseName);
}
