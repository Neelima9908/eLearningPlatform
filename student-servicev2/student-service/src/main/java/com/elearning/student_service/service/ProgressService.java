package com.elearning.student_service.service;

import com.elearning.student_service.dto.CertificateRequest;
import com.elearning.student_service.dto.CertificateResponse;
import com.elearning.student_service.dto.CourseRequirementsDTO;
import com.elearning.student_service.dto.ItemDTO; // <-- make sure you have this DTO mirroring course_service
import com.elearning.student_service.feign.CourseClient;
import com.elearning.student_service.model.Certificate;
import com.elearning.student_service.model.Enrollment;
import com.elearning.student_service.model.Student;
import com.elearning.student_service.model.StudentCourseProgress;
import com.elearning.student_service.repo.EnrollmentRepository;
import com.elearning.student_service.repo.StudentCourseProgressRepository;
import com.elearning.student_service.repo.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import java.util.Objects;
/**
 * Service responsible for managing student course progress.
 *
 * <p>
 * Handles:
 * <ul>
 *     <li>Recording consumption of course items (videos/quizzes)</li>
 *     <li>Enforcing ordered completion (no skipping rule)</li>
 *     <li>Computing progress percentage</li>
 *     <li>Updating enrollment progress snapshot</li>
 *     <li>Issuing certificates upon 100% completion</li>
 * </ul>
 * </p>
 *
 * <p>
 * Integrates with:
 * <ul>
 *     <li>Course Service (via {@code CourseClient}) to fetch course requirements</li>
 *     <li>Certificate Service (via {@code CertificateClient}) to issue certificates</li>
 *     <li>Persistence repositories for storing progress and certificate snapshots</li>
 * </ul>
 * </p>
 */

@Service
@Slf4j
@RequiredArgsConstructor
public class ProgressService {

    private final StudentCourseProgressRepository repo;
    private final CourseClient courseClient;
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    @Autowired
    private final KafkaTemplate<String, CertificateRequest> kafkaTemplate;

    /**
     * Records consumption of an item (video/quiz) for an enrolled student.
     * Enforces ordered completion (no skipping) and issues a certificate at 100%.
     */
    // @Transactional
    public String recordConsumption(String studentName, String courseName, String itemType, String itemKey) {
        // 1) Validate student exists (method name must match your StudentRepository)
        Student student = studentRepository.findByStudentName(studentName)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Student not found: " + studentName));

        // 2) Validate enrollment exists (404 is more appropriate than 409 here)
        for(Enrollment enrollment : student.getEnrollments()) {
            {
                if(!enrollment.getCourseName().equals(courseName)){
                    throw new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Student '" + studentName + "' is not enrolled in course '" + courseName + "'"
                    );
                }
            }
        }
        log.info("after ennn");
        // 3) Load progress row by business key (use the same normalization you used at save time)

        StudentCourseProgress p = repo.findByStudentNameAndCourseName(studentName, courseName)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student '" + studentName + "' is not enrolled in course '" + courseName + "'"
                ));

        log.info("after checking prog repo");
        // 4) Fetch ordered requirements (null-safe) and build ordered list by name
        CourseRequirementsDTO req = courseClient.getRequirements(courseName);
        List<ItemDTO> videos = Objects.requireNonNullElse(req.videos(), List.<ItemDTO>of())
                .stream()
                .sorted(Comparator.comparing(ItemDTO::orderNumber))
                .toList();
        List<ItemDTO> quizzes = Objects.requireNonNullElse(req.quizzes(), List.<ItemDTO>of())
                .stream()
                .sorted(Comparator.comparing(ItemDTO::orderNumber))
                .toList();

        List<String> orderedItems = Stream.concat(
                        videos.stream().map(ItemDTO::name),
                        quizzes.stream().map(ItemDTO::name)
                )
                .toList();

        // 5) Validate inputs
        final String type = itemType == null ? "" : itemType.trim().toUpperCase(Locale.ROOT);
        if (!type.equals("VIDEO") && !type.equals("QUIZ")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown itemType: " + itemType);
        }
        if (!orderedItems.contains(itemKey)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown itemKey: " + itemKey);
        }

        // 6) Enforce no-skip rule
        final int completedCount = p.getCompletedVideos().size() + p.getCompletedQuizzes().size();
        if (completedCount >= orderedItems.size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "All items for course '" + courseName + "' are already completed"
            );
        }
        String nextRequired = orderedItems.get(completedCount);
        if (!nextRequired.equals(itemKey)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "You must complete '" + nextRequired + "' before '" + itemKey + "'"
            );
        }

        // 7) Apply completion (sets prevent duplicates)
        boolean changed = type.equals("VIDEO")
                ? p.getCompletedVideos().add(itemKey)
                : p.getCompletedQuizzes().add(itemKey);

        if (changed) {
            if (p.getStartedAt() == null) {
                p.setStartedAt(LocalDateTime.now());
            }
            p.setLastUpdatedAt(LocalDateTime.now());
            // Keep optional snapshots in sync (useful for reports)
            p.setTotalVideosSnapshot(videos.size());
            p.setTotalQuizzesSnapshot(quizzes.size());
            p.setCourseNameSnapshot(req.courseName());
            repo.save(p);
        }

        // 8) Compute progress
        int total = orderedItems.size();
        int completed = p.getCompletedVideos().size() + p.getCompletedQuizzes().size();
        int percent = computePercent(completed, total);

        for(Enrollment enrollment : student.getEnrollments()) {
            {
                if(enrollment.getCourseName().equals(courseName)){
                    enrollment.setProgress(percent);
                    enrollment.setCompleted(percent==100);
                    enrollmentRepository.save(enrollment);
                }
            }
        }

        // 9) Complete & issue certificate at 100%
        if (total > 0 && completed>=total && !p.isCompleted()) {
            p.setCompleted(true);
            p.setCompletedAt(LocalDateTime.now());
            repo.save(p);

            CertificateRequest require=new CertificateRequest(
                    studentName,
                    courseName,
                    p.getCompletedAt()
            );
            kafkaTemplate.send("get-certificate",require);
            log.info("kafka request sent for certificate generation");

            return "progress is 100% certificate issued";
        }
        return "progress is:"+percent;
    }

    //@Transactional
    public String getProgressPercent(String studentName, String courseName) {
        String ns = normalize(studentName);
        String nc = normalize(courseName);
        StudentCourseProgress p = repo.findByStudentNameAndCourseName(ns, nc)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student '" + studentName + "' is not enrolled in course '" + courseName + "'"
                ));

        CourseRequirementsDTO req = courseClient.getRequirements(courseName);
        int total = (req.totalItems() > 0
                ? req.totalItems()
                : ( (req.videos() == null ? 0 : req.videos().size())
                + (req.quizzes() == null ? 0 : req.quizzes().size()) ));
        int completed = p.getCompletedVideos().size() + p.getCompletedQuizzes().size();

        int computedPercent = computePercent(completed, total);

        return "computedPercent"+computedPercent;
    }

    private static int computePercent(int completed, int total) {
        if (total <= 0) return 0;
        int capped = Math.min(Math.max(completed, 0), total);
        return (int) Math.round((capped * 100.0) / total);
    }

    private Certificate toEntity(CertificateResponse dto) {
        Certificate c = new Certificate();
        c.setCertificateId(dto.getCertificateId());
        c.setStudentName(dto.getStudentName());
        c.setCourseName(dto.getCourseName());
        c.setIssuanceDate(dto.getIssuanceDate());
        c.setCompletionDate(dto.getCompletionDate());
        c.setIsValid(dto.getIsValid());
        return c;
    }

    private static String normalize(String s) {
        // Keep this consistent with how you SAVE values initially.
        // If you decide to do case-insensitive matches, also lowercase here AND when saving.
        return s == null ? null : s.trim();
    }
}
