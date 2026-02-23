package com.elearning.student_service.repo;

import com.elearning.student_service.model.Student;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentRepository extends MongoRepository<Student, String> {

    Optional<Student> findByStudentName(String studentName);
    boolean existsByStudentName(String studentName);

    void deleteByStudentName(String studentName);
}
