package com.onlinecourse.courseservice.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseDetailResponse {
    private Long id;
    private String title;
    private String description;
    private String thumbnail;
    private Double price;
    private int isPublished;
    private InstructorInfo instructor;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class InstructorInfo {
        private Long id;
        private String name;
        private String email;
    }

    public static CourseDetailResponse fromCourse(Course course, UserInfoResponse userInfo) {
        return CourseDetailResponse.builder()
                .id(course.getId())
                .title(course.getTitle())
                .description(course.getDescription())
                .thumbnail(course.getThumbnail())
                .price(course.getPrice())
                .isPublished(course.getIsPublished())
                .instructor(InstructorInfo.builder()
                        .id(course.getInstructorId())
                        .name(userInfo.getName())
                        .email(userInfo.getEmail())
                        .build())
                .build();
    }
}
