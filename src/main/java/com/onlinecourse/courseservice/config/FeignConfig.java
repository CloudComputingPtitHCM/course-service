package com.onlinecourse.courseservice.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Feign Configuration for Course Service
 * Handles header forwarding for service-to-service communication
 */
@Configuration
public class FeignConfig {
    
    private static final Logger log = LoggerFactory.getLogger(FeignConfig.class);
    
    @Bean
    public RequestInterceptor requestInterceptor() {
        return new RequestInterceptor() {
            @Override
            public void apply(RequestTemplate template) {
                ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
                
                if (attributes != null) {
                    var request = attributes.getRequest();
                    
                    // Forward Authorization header if present
                    String authorization = request.getHeader("Authorization");
                    if (authorization != null && !authorization.isEmpty()) {
                        template.header("Authorization", authorization);
                        log.debug("Forwarding Authorization header to Feign client");
                    }
                    
                    // Forward X-User-Id header if present
                    String userId = request.getHeader("X-User-Id");
                    if (userId != null && !userId.isEmpty()) {
                        template.header("X-User-Id", userId);
                        log.debug("Forwarding X-User-Id: {}", userId);
                    }
                    
                    // Forward X-User-Role header if present
                    String userRole = request.getHeader("X-User-Role");
                    if (userRole != null && !userRole.isEmpty()) {
                        template.header("X-User-Role", userRole);
                        log.debug("Forwarding X-User-Role: {}", userRole);
                    }
                    
                    log.info("Feign Request: {} {}", template.method(), template.url());
                } else {
                    log.warn("No request context available for Feign interceptor");
                }
            }
        };
    }
}
