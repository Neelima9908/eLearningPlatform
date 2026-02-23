package com.eLearning.config_server;

import com.elearning.config_server.ConfigServerApplication;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;


import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mockStatic;

class ConfigServerApplicationTests {

	@Test
	void main_shouldInvokeSpringApplicationRun() {

		try (MockedStatic<SpringApplication> mocked =
					 mockStatic(SpringApplication.class)) {

			// Call main method
			ConfigServerApplication.main(new String[]{});

			// Verify SpringApplication.run was called
			mocked.verify(() ->
					SpringApplication.run(
							ConfigServerApplication.class,
							new String[]{}
					)
			);
		}
	}

	@Test
	void constructor_shouldCreateInstance() {

		ConfigServerApplication app =
				new ConfigServerApplication();

		assertNotNull(app);
	}
}


