package com.r1.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.r1.Entity.ClassifiedText;
import com.r1.Entity.Document;

import java.util.List;

public interface ClassifiedTextRepository extends JpaRepository<ClassifiedText, Long> {
    List<ClassifiedText> findByDocument(Document document);
    
    @Query("SELECT COUNT(c) FROM ClassifiedText c WHERE c.document.id = :documentId")
    long countByDocumentId(@Param("documentId") Long documentId);
    
    @Query("SELECT c.assignedTopic.title, COUNT(c) FROM ClassifiedText c WHERE c.document.id = :documentId GROUP BY c.assignedTopic.title")
    List<Object[]> getTopicDistributionByDocument(@Param("documentId") Long documentId);
}