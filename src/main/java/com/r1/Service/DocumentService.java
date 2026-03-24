package com.r1.Service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.r1.DTO.ClassificationResult;
import com.r1.Entity.ClassifiedText;
import com.r1.Entity.Document;
import com.r1.Exception.ResourceNotFoundException;
import com.r1.Repository.ClassifiedTextRepository;
import com.r1.Repository.DocumentRepository;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DocumentService {
    
    @Autowired
    private DocumentRepository documentRepository;
    
    @Autowired
    private ClassifiedTextRepository classifiedTextRepository;
    
    @Autowired
    private PDFTextExtractor pdfTextExtractor;
    
    @Autowired
    private ClassificationService classificationService;
    
    @Transactional
    public Document uploadDocument(MultipartFile file) throws IOException {
        log.info("Uploading document: {}", file.getOriginalFilename());
        
        // Extract text from file
        String extractedText = pdfTextExtractor.extractText(file);
        
        if (extractedText.isEmpty()) {
            throw new IllegalArgumentException("No text content found in the document");
        }
        
        // Create document entity
        Document document = new Document();
        document.setOriginalText(extractedText);
        document.setFileName(file.getOriginalFilename());
        
        // Save document
        Document savedDocument = documentRepository.save(document);
        
        // Process classification asynchronously
        processClassificationAsync(savedDocument, extractedText);
        
        return savedDocument;
    }
    
    @Async
    public CompletableFuture<Void> processClassificationAsync(Document document, String text) {
        log.info("Processing classification for document: {}", document.getId());
        classificationService.processDocument(document, text);
        return CompletableFuture.completedFuture(null);
    }
    
    @Transactional(readOnly = true)
    public Document getDocument(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with id: " + id));
    }
    
    @Transactional(readOnly = true)
    public List<ClassificationResult> getClassificationResults(Long documentId) {
        Document document = getDocument(documentId);
        List<ClassifiedText> classifiedTexts = classifiedTextRepository.findByDocument(document);
        
        return classifiedTexts.stream()
                .map(this::mapToResult)
                .collect(Collectors.toList());
    }
    
    private ClassificationResult mapToResult(ClassifiedText classifiedText) {
        ClassificationResult result = new ClassificationResult();
        result.setDocumentId(classifiedText.getDocument().getId());
        result.setChunkId(classifiedText.getId());
        result.setText(classifiedText.getTextChunk());
        result.setAssignedTopic(classifiedText.getAssignedTopic() != null ? 
            classifiedText.getAssignedTopic().getTitle() : "UNCLASSIFIED");
        result.setConfidenceScore(classifiedText.getConfidenceScore());
        result.setChunkIndex(classifiedText.getChunkIndex());
        return result;
    }
}