package com.r1.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.r1.DTO.DashboardResponse;
import com.r1.Entity.ClassifiedText;
import com.r1.Repository.ClassifiedTextRepository;
import com.r1.Repository.DocumentRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {
    
    @Autowired
    private DocumentRepository documentRepository;
    
    @Autowired
    private ClassifiedTextRepository classifiedTextRepository;
    
    public DashboardResponse getDashboardStats() {
        DashboardResponse response = new DashboardResponse();
        
        // Get total documents
        response.setTotalDocuments(documentRepository.count());
        
        // Get total chunks
        response.setTotalChunks(classifiedTextRepository.count());
        
        // Get topic distribution across all documents
        Map<String, Long> distribution = getTopicDistribution();
        response.setTopicDistribution(distribution);
        
        // Calculate average confidence
        response.setAverageConfidence(calculateAverageConfidence());
        
        return response;
    }
    
    private Map<String, Long> getTopicDistribution() {
        List<ClassifiedText> allResults = classifiedTextRepository.findAll();
        Map<String, Long> distribution = new HashMap<>();
        
        for (ClassifiedText result : allResults) {
            String topicName = result.getAssignedTopic() != null ? 
                result.getAssignedTopic().getTitle() : "UNCLASSIFIED";
            distribution.put(topicName, distribution.getOrDefault(topicName, 0L) + 1);
        }
        
        return distribution;
    }
    
    private Double calculateAverageConfidence() {
        List<ClassifiedText> allResults = classifiedTextRepository.findAll();
        
        if (allResults.isEmpty()) {
            return 0.0;
        }
        
        double totalConfidence = allResults.stream()
                .mapToDouble(ct -> ct.getConfidenceScore() != null ? ct.getConfidenceScore() : 0.0)
                .sum();
        
        return totalConfidence / allResults.size();
    }
}