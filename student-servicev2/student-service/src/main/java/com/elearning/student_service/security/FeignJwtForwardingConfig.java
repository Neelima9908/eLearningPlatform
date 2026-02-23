package com.elearning.student_service.security;

import feign.RequestInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class FeignJwtForwardingConfig  {

    @Bean
    public RequestInterceptor jwtForwardingInterceptor() {
        return requestTemplate -> {

            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

            if (attributes == null) return;

            HttpServletRequest request = attributes.getRequest();

            String authorizationHeader = request.getHeader("Authorization");

            if (authorizationHeader != null) {
                requestTemplate.header("Authorization", authorizationHeader);
            }
        };
    }
}
