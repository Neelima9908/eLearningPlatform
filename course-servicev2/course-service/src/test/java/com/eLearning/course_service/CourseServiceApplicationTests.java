package com.eLearning.course_service;

import com.elearning.course_service.CourseServiceApplication;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;


import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mockStatic;

class CourseServiceApplicationTests {

	@Test
	void main_shouldInvokeSpringApplicationRun() {

		try (MockedStatic<SpringApplication> mocked =
					 mockStatic(SpringApplication.class)) {

			// Call main method
			CourseServiceApplication.main(new String[]{});

			// Verify SpringApplication.run was called
			mocked.verify(() ->
					SpringApplication.run(
							CourseServiceApplication.class,
							new String[]{}
					)
			);
		}
	}

	@Test
	void constructor_shouldCreateInstance() {

		CourseServiceApplication app =
				new CourseServiceApplication();

		assertNotNull(app);
	}
}

