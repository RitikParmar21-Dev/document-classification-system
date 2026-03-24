package com.r1.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.r1.Entity.Topic;

import java.util.Optional;

public interface TopicRepository extends JpaRepository<Topic, Long> {
    Optional<Topic> findByTitle(String title);
    boolean existsByTitle(String title);
}