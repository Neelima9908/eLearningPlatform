package com.elearning.course_service.repo;

import com.elearning.course_service.model.Instructor;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface InstructorRepository extends MongoRepository<Instructor, String> {

    boolean existsByInstructorName(String instructorName);

    Optional<Instructor> findByInstructorName(String instructorName);

}
