package com.elearning.student_service.repo;

import com.elearning.student_service.model.Certificate;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface CertificateRepository extends MongoRepository<Certificate, String> {

    Optional<Certificate> findByStudentNameAndCourseName(String studentName, String courseName);

  void deleteByStudentName(String studentName);
}
