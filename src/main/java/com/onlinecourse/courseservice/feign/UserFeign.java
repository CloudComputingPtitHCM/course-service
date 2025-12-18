package com.onlinecourse.courseservice.feign;

import com.onlinecourse.courseservice.config.FeignConfig;
import com.onlinecourse.courseservice.model.UserInfoResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Feign Client for User Service
 * Communicates directly with USER-SERVICE via Eureka
 */
@FeignClient(name = "USER-SERVICE", configuration = FeignConfig.class)
public interface UserFeign {
    
    /**
     * Get enrolled user names by user IDs
     * Internal endpoint - bypasses gateway authentication
     */
    @GetMapping("/api/user-service/user/enrolled")
    ResponseEntity<List<String>> getEnrolledUsers(@RequestParam("ids") List<Long> ids);
    
    /**
     * Get instructor information by user ID
     * Internal endpoint - bypasses gateway authentication
     */
    @GetMapping("/api/user-service/user/instructor")
    ResponseEntity<UserInfoResponse> getInstructor(@RequestParam("id") Long id);
}
