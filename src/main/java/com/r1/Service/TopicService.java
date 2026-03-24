package com.r1.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.r1.DTO.TopicRequest;
import com.r1.Entity.Topic;
import com.r1.Exception.ResourceNotFoundException;
import com.r1.Repository.TopicRepository;

import java.util.List;

@Service
public class TopicService {
    
    @Autowired
    private TopicRepository topicRepository;
    
    @Transactional
    public Topic createTopic(TopicRequest request) {
        // Check if topic already exists
        if (topicRepository.existsByTitle(request.getTitle())) {
            throw new IllegalArgumentException("Topic with title '" + request.getTitle() + "' already exists");
        }
        
        // Create new topic
        Topic topic = new Topic();
        topic.setTitle(request.getTitle());
        topic.setKeywords(String.join(",", request.getKeywords()));
        
        return topicRepository.save(topic);
    }
    
    @Transactional(readOnly = true)
    public List<Topic> getAllTopics() {
        return topicRepository.findAll();
    }
    
    @Transactional(readOnly = true)
    public Topic getTopic(Long id) {
        return topicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Topic not found with id: " + id));
    }
    
    @Transactional
    public void deleteTopic(Long id) {
        if (!topicRepository.existsById(id)) {
            throw new ResourceNotFoundException("Topic not found with id: " + id);
        }
        topicRepository.deleteById(id);
    }
}