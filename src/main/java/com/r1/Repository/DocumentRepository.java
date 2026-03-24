package com.r1.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.r1.Entity.Document;

public interface DocumentRepository extends JpaRepository<Document, Long> {
}