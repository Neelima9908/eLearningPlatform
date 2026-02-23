package com.eLearning.eureka_server;

import com.elearning.eureka_server.EurekaServerApplication;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;


import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mockStatic;

class EurekaServerApplicationTests {

	@Test
	void main_shouldInvokeSpringApplicationRun() {

		try (MockedStatic<SpringApplication> mocked =
					 mockStatic(SpringApplication.class)) {

			// Call main method
			EurekaServerApplication.main(new String[]{});

			// Verify SpringApplication.run was called
			mocked.verify(() ->
					SpringApplication.run(
							EurekaServerApplication.class,
							new String[]{}
					)
			);
		}
	}

	@Test
	void constructor_shouldCreateInstance() {

		EurekaServerApplication app =
				new EurekaServerApplication();

		assertNotNull(app);
	}
}

