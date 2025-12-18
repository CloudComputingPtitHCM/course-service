package com.onlinecourse.courseservice.model.dto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseDTO {
    private String title;
    private String description;
    private MultipartFile thumbnail;
    private Double price;
    private int isPublished;

}
