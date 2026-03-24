package com.r1.Controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.r1.DTO.ApiResponse;
import com.r1.DTO.TopicRequest;
import com.r1.Entity.Topic;
import com.r1.Service.TopicService;

import java.util.List;

@RestController
@RequestMapping("/api/topics")
public class TopicController {
    
    @Autowired
    private TopicService topicService;
    
    @PostMapping
    public ResponseEntity<ApiResponse> createTopic(@Valid @RequestBody TopicRequest request) {
        Topic topic = topicService.createTopic(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Topic created successfully", topic));
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse> getAllTopics() {
        List<Topic> topics = topicService.getAllTopics();
        return ResponseEntity.ok(ApiResponse.success("Topics retrieved successfully", topics));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getTopic(@PathVariable Long id) {
        Topic topic = topicService.getTopic(id);
        return ResponseEntity.ok(ApiResponse.success("Topic retrieved successfully", topic));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteTopic(@PathVariable Long id) {
        topicService.deleteTopic(id);
        return ResponseEntity.ok(ApiResponse.success("Topic deleted successfully", null));
    }
}