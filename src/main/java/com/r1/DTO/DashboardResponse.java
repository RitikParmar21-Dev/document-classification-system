package com.r1.DTO;

import lombok.Data;
import java.util.Map;

@Data
public class DashboardResponse {
    private Long totalDocuments;
    private Long totalChunks;
    private Map<String, Long> topicDistribution;
    private Double averageConfidence;
}