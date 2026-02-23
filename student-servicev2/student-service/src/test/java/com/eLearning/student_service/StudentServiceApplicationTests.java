package com.eLearning.student_service;

import com.elearning.student_service.StudentServiceApplication;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;


import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mockStatic;

class StudentServiceApplicationTests {

	@Test
	void main_shouldInvokeSpringApplicationRun() {

		try (MockedStatic<SpringApplication> mocked =
					 mockStatic(SpringApplication.class)) {

			// Call main method
			StudentServiceApplication.main(new String[]{});

			// Verify SpringApplication.run was called
			mocked.verify(() ->
					SpringApplication.run(
							StudentServiceApplication.class,
							new String[]{}
					)
			);
		}
	}

	@Test
	void constructor_shouldCreateInstance() {

		StudentServiceApplication app =
				new StudentServiceApplication();

		assertNotNull(app);
	}
}

