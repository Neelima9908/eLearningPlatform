package com.elearning.student_service.feign;

import com.elearning.student_service.dto.CourseDTO;
import com.elearning.student_service.dto.CourseRequirementsDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "course-service", url = "${course.service.url:http://localhost:8096}", path = "/api/courses")
public interface CourseClient {
    @GetMapping("/exists")
    Boolean existsByCourseName(@RequestParam("courseName") String courseName);

    @GetMapping("/requirements")
    CourseRequirementsDTO getRequirements(@RequestParam("courseName") String courseName);

    @GetMapping("/getAllCourses")
    List<CourseDTO> getAllCourses();

}