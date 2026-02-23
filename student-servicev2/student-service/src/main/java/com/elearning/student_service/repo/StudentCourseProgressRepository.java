package com.elearning.student_service.repo;
import com.elearning.student_service.model.StudentCourseProgress;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentCourseProgressRepository extends MongoRepository<StudentCourseProgress, String> {
    Optional<StudentCourseProgress> findByStudentNameAndCourseName(String studentName, String courseName);
}