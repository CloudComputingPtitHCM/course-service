package com.onlinecourse.courseservice.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModuleDTO {
    @jakarta.validation.constraints.NotBlank
    private String title;
    @JsonProperty(value = "order_index")
    @jakarta.validation.constraints.Min(0)
    private int orderIndex;
}
