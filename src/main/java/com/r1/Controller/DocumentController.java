package com.r1.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.r1.DTO.ApiResponse;
import com.r1.DTO.ClassificationResult;
import com.r1.Entity.Document;
import com.r1.Service.DocumentService;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {
    
    @Autowired
    private DocumentService documentService;
    
    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse> uploadDocument(
          @RequestParam("file") MultipartFile file) throws IOException {
        
        Document document = documentService.uploadDocument(file);
        return ResponseEntity.status(HttpStatus.ACCEPTED)
              .body(ApiResponse.success("Document uploaded and processing started", document));
    }
    
    @GetMapping("/{id}/results")
    public ResponseEntity<ApiResponse> getResults(@PathVariable Long id) {
        
    	List<ClassificationResult> results = documentService.getClassificationResults(id);
        return ResponseEntity.ok(ApiResponse.success("Results retrieved successfully", results));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getDocument(@PathVariable Long id) {
        Document document = documentService.getDocument(id);
        return ResponseEntity.ok(ApiResponse.success("Document retrieved successfully", document));
    }
}