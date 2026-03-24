package com.r1.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.List;

@Data
public class TopicRequest {
    @NotBlank(message = "Title is required")
    private String title;
    
    @NotEmpty(message = "At least one keyword is required")
    private List<String> keywords;
}