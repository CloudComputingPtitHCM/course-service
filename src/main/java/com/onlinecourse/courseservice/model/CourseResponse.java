package com.onlinecourse.courseservice.model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseResponse {
    private Long id;
    private String title;
    private String description;
    private String thumbnail;
    private Double price;
    private int isPublished;
    private String instructor;
    private String email;


    public static CourseResponse fromCourse(Course course, UserInfoResponse userInfoResponse) {
        return CourseResponse.builder()
                .id(course.getId())
                .title(course.getTitle())
                .description(course.getDescription())
                .price(course.getPrice())
                .thumbnail(course.getThumbnail())
                .isPublished(course.getIsPublished())
                .instructor(userInfoResponse.getName())
                .email(userInfoResponse.getEmail())
                .build();

    }
}
