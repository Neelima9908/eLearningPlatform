package com.eLearning.api_gateway;

import com.elearning.api_gateway.ApiGatewayApplication;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mockStatic;

class ApiGatewayApplicationTests {

    @Test
    void main_shouldInvokeSpringApplicationRun() {

        try (MockedStatic<SpringApplication> mocked =
                     mockStatic(SpringApplication.class)) {

            // Call main method
            ApiGatewayApplication.main(new String[]{});

            // Verify SpringApplication.run was called
            mocked.verify(() ->
                    SpringApplication.run(
                            ApiGatewayApplication.class,
                            new String[]{}
                    )
            );
        }
    }

    @Test
    void constructor_shouldCreateInstance() {

        ApiGatewayApplication app =
                new ApiGatewayApplication();

        assertNotNull(app);
    }
}
