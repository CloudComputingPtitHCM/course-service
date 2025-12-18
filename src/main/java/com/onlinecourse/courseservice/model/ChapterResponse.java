package com.onlinecourse.courseservice.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChapterResponse {
    private Long id;
    private String title;
    private String description;
    private String videoUrl;
    private Long moduleId;
    private String moduleTitle;
    private int orderIndex;
}
