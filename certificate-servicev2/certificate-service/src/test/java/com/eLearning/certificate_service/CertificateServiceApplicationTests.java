package com.eLearning.certificate_service;

import com.elearning.certificate_service.CertificateServiceApplication;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;


import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mockStatic;

class CertificateServiceApplicationTests {

	@Test
	void main_shouldInvokeSpringApplicationRun() {

		try (MockedStatic<SpringApplication> mocked =
					 mockStatic(SpringApplication.class)) {

			// Call main method
			CertificateServiceApplication.main(new String[]{});

			// Verify SpringApplication.run was called
			mocked.verify(() ->
					SpringApplication.run(
							CertificateServiceApplication.class,
							new String[]{}
					)
			);
		}
	}

	@Test
	void constructor_shouldCreateInstance() {

		CertificateServiceApplication app =
				new CertificateServiceApplication();

		assertNotNull(app);
	}
}

