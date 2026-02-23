package com.elearning.course_service.repo;

import com.elearning.course_service.model.Course;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CourseRepository extends MongoRepository<Course, String> {
    Optional<Course> findByCourseName(String courseName);

    Boolean existsByCourseName(String courseName);

    void deleteById(String courseId);
}
