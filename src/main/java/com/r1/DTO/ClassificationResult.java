package com.r1.DTO;

import lombok.Data;

@Data
public class ClassificationResult {
    private Long documentId;
    private Long chunkId;
    private String text;
    private String assignedTopic;
    private Double confidenceScore;
    private Integer chunkIndex;
}