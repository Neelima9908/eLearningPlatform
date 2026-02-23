package com.eLearning.student_service.service;

import com.elearning.student_service.dto.CertificateRequest;
import com.elearning.student_service.dto.CourseRequirementsDTO;
import com.elearning.student_service.dto.ItemDTO;
import com.elearning.student_service.feign.CourseClient;
import com.elearning.student_service.model.Enrollment;
import com.elearning.student_service.model.Student;
import com.elearning.student_service.model.StudentCourseProgress;

import com.elearning.student_service.repo.StudentCourseProgressRepository;
import com.elearning.student_service.repo.StudentRepository;

import com.elearning.student_service.service.ProgressService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.kafka.core.KafkaTemplate;

import java.util.*;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ProgressServiceTest {

    @Mock
    private StudentCourseProgressRepository progressRepository;

    @Mock
    private CourseClient courseClient;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private KafkaTemplate<String, CertificateRequest> kafkaTemplate;

    @InjectMocks
    private ProgressService progressService;

    private Student student;
    private StudentCourseProgress progress;

    @BeforeEach
    void setup() {

        student = new Student();
        student.setStudentName("john");

        Enrollment enrollment = new Enrollment();
        enrollment.setCourseName("java");
        enrollment.setProgress(0);
        enrollment.setCompleted(false);

        student.setEnrollments(List.of(enrollment));

        progress = new StudentCourseProgress();
        progress.setStudentName("john");
        progress.setCourseName("java");
        progress.setCompletedVideos(new HashSet<>());
        progress.setCompletedQuizzes(new HashSet<>());
        progress.setCompleted(false);
    }

    @Test
    void shouldCompleteCourseAndSendKafkaEvent() {

        when(studentRepository.findByStudentName("john"))
                .thenReturn(Optional.of(student));

        when(progressRepository.findByStudentNameAndCourseName("john", "java"))
                .thenReturn(Optional.of(progress));

        ItemDTO video1 = new ItemDTO(
                "Video1",
                "http://video1.com",
                1
        );

        CourseRequirementsDTO requirements =
                new CourseRequirementsDTO(
                        "c1",
                        "java",
                        List.of(video1),
                        List.of(),
                        1
                );

        when(courseClient.getRequirements("java"))
                .thenReturn(requirements);

        String result = progressService.recordConsumption(
                "john", "java", "VIDEO", "Video1");

        assertEquals("progress is 100% certificate issued", result);

        verify(progressRepository, atLeastOnce()).save(any());
        verify(kafkaTemplate).send(eq("get-certificate"), any(CertificateRequest.class));
    }

    @Test
    void shouldThrowExceptionIfSkippingItem() {

        when(studentRepository.findByStudentName("john"))
                .thenReturn(Optional.of(student));

        when(progressRepository.findByStudentNameAndCourseName("john", "java"))
                .thenReturn(Optional.of(progress));

        ItemDTO video1 = new ItemDTO("Video1", "url1", 1);
        ItemDTO video2 = new ItemDTO("Video2", "url2", 2);

        CourseRequirementsDTO requirements =
                new CourseRequirementsDTO(
                        "c1",
                        "java",
                        List.of(video1, video2),
                        List.of(),
                        2
                );

        when(courseClient.getRequirements("java"))
                .thenReturn(requirements);

        Exception ex = assertThrows(Exception.class, () ->
                progressService.recordConsumption(
                        "john", "java", "VIDEO", "Video2")
        );

        assertTrue(ex.getMessage().contains("You must complete"));
        verify(kafkaTemplate, never()).send(anyString(), any());
    }

    @Test
    void shouldReturnProgressPercentage() {

        progress.setCompletedVideos(new HashSet<>(Set.of("Video1")));

        when(progressRepository.findByStudentNameAndCourseName("john", "java"))
                .thenReturn(Optional.of(progress));

        ItemDTO video1 = new ItemDTO("Video1", "url1", 1);
        ItemDTO video2 = new ItemDTO("Video2", "url2", 2);

        CourseRequirementsDTO requirements =
                new CourseRequirementsDTO(
                        "c1",
                        "java",
                        List.of(video1, video2),
                        List.of(),
                        2
                );

        when(courseClient.getRequirements("java"))
                .thenReturn(requirements);

        String result = progressService.getProgressPercent("john", "java");

        assertTrue(result.contains("50"));
    }
}
