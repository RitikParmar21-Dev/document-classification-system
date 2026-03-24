package com.r1.Entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "classified_text")
@Data
@NoArgsConstructor
public class ClassifiedText {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;
    
    @Column(columnDefinition = "TEXT", nullable = false)
    private String textChunk;
    
    @ManyToOne
    @JoinColumn(name = "assigned_topic_id")
    private Topic assignedTopic;
    
    @Column(name = "confidence_score")
    private Double confidenceScore;
    
    @Column(name = "chunk_index")
    private Integer chunkIndex;
}