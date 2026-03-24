package com.r1.Service;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.similarity.LevenshteinDistance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.r1.Entity.ClassifiedText;
import com.r1.Entity.Document;
import com.r1.Entity.Topic;
import com.r1.Repository.ClassifiedTextRepository;
import com.r1.Repository.TopicRepository;

import java.util.*;
import java.util.regex.Pattern;

@Service
@Slf4j
public class ClassificationService {
    
    @Autowired
    private TopicRepository topicRepository;
    
    @Autowired
    private ClassifiedTextRepository classifiedTextRepository;
    
    private static final double FUZZY_MATCH_THRESHOLD = 0.8;
    private static final Pattern SENTENCE_SPLITTER = Pattern.compile("[.!?]+\\s+");
    
    public List<ClassifiedText> processDocument(Document document, String text) {
        log.info("Processing document: {}", document.getId());
        
        // Split text into sentences
        List<String> chunks = splitIntoSentences(text);
        log.info("Document split into {} chunks", chunks.size());
        
        // Get all topics
        List<Topic> topics = topicRepository.findAll();
        
        // Classify each chunk
        List<ClassifiedText> classifiedTexts = new ArrayList<>();
        for (int i = 0; i < chunks.size(); i++) {
            String chunk = chunks.get(i).trim();
            if (!chunk.isEmpty()) {
                ClassifiedText classified = classifyChunk(document, chunk, topics, i);
                classifiedTexts.add(classified);
            }
        }
        
        // Save all results
        List<ClassifiedText> savedResults = classifiedTextRepository.saveAll(classifiedTexts);
        log.info("Saved {} classification results", savedResults.size());
        
        return savedResults;
    }
    
    private List<String> splitIntoSentences(String text) {
        if (text == null || text.isEmpty()) {
            return Collections.emptyList();
        }
        
        // Remove extra whitespace and normalize
        String normalized = text.replaceAll("\\s+", " ").trim();
        
        // Split by sentence boundaries
        String[] sentences = SENTENCE_SPLITTER.split(normalized);
        
        // Filter out empty sentences and trim
        return Arrays.stream(sentences)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
    
    private ClassifiedText classifyChunk(Document document, String chunk, List<Topic> topics, int index) {
        ClassifiedText classified = new ClassifiedText();
        classified.setDocument(document);
        classified.setTextChunk(chunk);
        classified.setChunkIndex(index);
        
        if (topics.isEmpty()) {
            classified.setAssignedTopic(null);
            classified.setConfidenceScore(0.0);
            return classified;
        }
        
        // Calculate scores for each topic
        Map<Topic, Double> scores = new HashMap<>();
        for (Topic topic : topics) {
            double score = calculateScore(chunk, topic);
            if (score > 0) {
                scores.put(topic, score);
            }
        }
        
        // Find best match
        if (!scores.isEmpty()) {
            Topic bestTopic = scores.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse(null);
            
            double bestScore = scores.getOrDefault(bestTopic, 0.0);
            
            if (bestScore > 0) {
                classified.setAssignedTopic(bestTopic);
                classified.setConfidenceScore(normalizeConfidence(bestScore, bestTopic));
                log.debug("Chunk '{}' classified as '{}' with score: {}", 
                    chunk.substring(0, Math.min(50, chunk.length())), 
                    bestTopic.getTitle(), 
                    bestScore);
            } else {
                classified.setAssignedTopic(null);
                classified.setConfidenceScore(0.0);
            }
        } else {
            classified.setAssignedTopic(null);
            classified.setConfidenceScore(0.0);
        }
        
        return classified;
    }
    
    private double calculateScore(String text, Topic topic) {
        double score = 0.0;
        String[] keywords = topic.getKeywords().split(",");
        String lowerText = text.toLowerCase();
        
        for (String keyword : keywords) {
            String lowerKeyword = keyword.trim().toLowerCase();
            
            // Exact match
            if (lowerText.contains(lowerKeyword)) {
                score += 1.0;
                continue;
            }
            
            // Fuzzy match for partial keywords
            LevenshteinDistance levenshtein = new LevenshteinDistance();
            String[] words = lowerText.split("\\s+");
            
            for (String word : words) {
                int distance = levenshtein.apply(lowerKeyword, word);
                int maxLen = Math.max(lowerKeyword.length(), word.length());
                if (maxLen > 0) {
                    double similarity = 1.0 - (double) distance / maxLen;
                    if (similarity >= FUZZY_MATCH_THRESHOLD) {
                        score += similarity;
                        break;
                    }
                }
            }
        }
        
        return score;
    }
    
    private double normalizeConfidence(double rawScore, Topic topic) {
        int totalKeywords = topic.getKeywords().split(",").length;
        double maxPossibleScore = totalKeywords;
        
        if (maxPossibleScore == 0) {
            return 0.0;
        }
        
        double confidence = rawScore / maxPossibleScore;
        return Math.min(1.0, confidence);
    }
}