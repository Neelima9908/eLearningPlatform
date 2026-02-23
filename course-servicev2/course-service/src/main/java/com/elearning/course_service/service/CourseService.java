package com.elearning.course_service.service;

import com.elearning.course_service.dto.CourseRequirementsDTO;
import com.elearning.course_service.dto.ItemDTO;
import com.elearning.course_service.dto.LoginRequest;
import com.elearning.course_service.exception.ResourceNotFoundException;
import com.elearning.course_service.model.Course;
import com.elearning.course_service.model.Instructor;
import com.elearning.course_service.repo.CourseRepository;
import com.elearning.course_service.repo.InstructorRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Service layer responsible for handling business logic related to:
 * <ul>
 *     <li>Instructor registration and authentication</li>
 *     <li>Course creation</li>
 *     <li>Course retrieval</li>
 *     <li>Course update</li>
 *     <li>Course deletion</li>
 *     <li>Course existence validation</li>
 * </ul>
 *
 * <p>
 * This class acts as an intermediary between the controller layer
 * and repository layer, applying validation and business rules
 * before interacting with the database.
 * </p>
 */
@Service
@Slf4j
public class CourseService {

    private final CourseRepository courseRepository;
    InstructorRepository instructorRepository;
    PasswordEncoder passwordEncoder;

    /**
     * Constructor-based dependency injection.
     *
     * @param courseRepository     repository for course persistence
     * @param instructorRepository repository for instructor persistence
     */

    CourseService(CourseRepository courseRepository, InstructorRepository instructorRepository, PasswordEncoder passwordEncoder) {
        this.courseRepository = courseRepository;
        this.instructorRepository = instructorRepository;
        this.passwordEncoder = passwordEncoder;

    }

    /**
     * Registers a new Instructor.
     *
     * <p>
     * Checks whether an instructor with the same username already exists.
     * If so, throws {@link ResponseStatusException} with HTTP 409 (CONFLICT).
     * The password is encoded before storing in the database.
     * </p>
     *
     * @param instructor instructor entity containing registration details
     * @return saved Instructor entity
     * @throws ResponseStatusException if instructor already exists
     */
    public Instructor createInstructor(Instructor instructor) {

        Boolean existing = instructorRepository.existsByInstructorName(instructor.getInstructorName());
        if (Boolean.TRUE.equals(existing)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Instructor with username '" + instructor.getInstructorName()+ "' already exists"
            );
        }
        Instructor user = new Instructor(
                instructor.getInstructorName(),
                instructor.getEmail(),
                passwordEncoder.encode(instructor.getPassword())
        );
        log.info("ins created");
        return instructorRepository.save(user);
    }


    /**
     * Creates a new course.
     *
     * <p>
     * Validates that no course exists with the same course name.
     * Sets instructor name and timestamps before saving.
     * </p>
     *
     * @param instructorName name of the authenticated instructor
     * @param course         course details to create
     * @return saved Course entity
     * @throws ResponseStatusException if course already exists
     */
    public Course createCourse(String instructorName,Course course) {
        String coursename = course.getCourseName();
        if (Boolean.TRUE.equals(courseRepository.existsByCourseName(coursename))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Course already exists with code: " + coursename);
        }
        course.setInstructorName(instructorName);
        course.setCreatedAt(LocalDateTime.now());
        course.setUpdatedAt(LocalDateTime.now());


        try {
            return courseRepository.save(course);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Course already exists with code: " + coursename, e);
        }
    }



    /**
     * Retrieves a course by its name.
     *
     * @param courseName name of the course
     * @return matching Course entity
     * @throws ResourceNotFoundException if course is not found
     */
    public Course getCourseByName(String courseName) {
        return courseRepository.findByCourseName(courseName)
                .orElseThrow(() -> new ResourceNotFoundException("Course with name"+ courseName +" not found"));
    }

    /**
     * Updates an existing course identified by its name.
     *
     * <p>
     * Updates all editable course fields and sets the updated timestamp.
     * Returns {@code null} if course does not exist.
     * </p>
     *
     * @param courseName    name of the course to update
     * @param courseDetails updated course details
     * @return updated Course entity, or {@code null} if not found
     */

    public Course updateCourse(String courseName, Course courseDetails) {

        Course course = courseRepository.findByCourseName(courseName).orElse(null);
        if (course != null) {
            course.setCourseName(courseDetails.getCourseName());
            course.setDescription(courseDetails.getDescription());
            course.setInstructorName(courseDetails.getInstructorName());
            course.setInstructorInfo(courseDetails.getInstructorInfo());
            course.setCourseDuration(courseDetails.getCourseDuration());
            course.setVideos(courseDetails.getVideos());
            course.setQuizzes(courseDetails.getQuizzes());
            course.setUpdatedAt(LocalDateTime.now());
            return courseRepository.save(course);
        }
        return null;
    }

    /**
     * Deletes a course by its unique ID.
     *
     * @param courseId unique identifier of the course
     */
    public void deleteCourse(String courseId) {
        courseRepository.deleteById(courseId);
    }

    /**
     * Authenticates an instructor using username and password.
     *
     * <p>
     * Verifies instructor existence and validates password
     * using {@link PasswordEncoder}.
     * </p>
     *
     * @param request login request containing username and password
     * @return authenticated Instructor entity
     * @throws RuntimeException        if instructor not found
     * @throws IllegalArgumentException if password does not match
     */

    public Instructor authenticate(LoginRequest request) {
        Instructor instructor =instructorRepository.findByInstructorName(request.getUserName())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        if (!passwordEncoder.matches(
                request.getPassword(),
                instructor.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        return instructor;
    }

    /**
     * Retrieves all courses.
     *
     * @return list of all Course entities
     */
    public List<Course> getAllCourses() {

        return courseRepository.findAll();
    }

    /**
     * Checks whether a course exists by its name.
     *
     * @param courseName name of the course
     * @return true if exists, otherwise false
     */

    public Boolean existsByCourseName(String courseName) {
        return courseRepository.existsByCourseName(courseName);
    }

    public CourseRequirementsDTO getRequirements(String courseName) {
        Course c = courseRepository.findByCourseName(courseName)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));

        List<ItemDTO> videos = c.getVideos().entrySet().stream()
                .map(e -> new ItemDTO(e.getKey(),
                        e.getValue().getUrl(),
                        e.getValue().getOrderNumber()))
                .sorted(Comparator.comparing(ItemDTO::orderNumber))
                .toList();

        List<ItemDTO> quizzes = c.getQuizzes().entrySet().stream()
                .map(e -> new ItemDTO(e.getKey(),
                        e.getValue().getUrl(),
                        e.getValue().getOrderNumber()))
                .sorted(Comparator.comparing(ItemDTO::orderNumber))
                .toList();

        int total = videos.size() + quizzes.size();

        return new CourseRequirementsDTO(
                c.getCourseId(),
                c.getCourseName(),
                videos,
                quizzes,
                total
        );
    }
}
