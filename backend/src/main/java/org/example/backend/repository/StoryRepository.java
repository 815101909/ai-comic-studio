package org.example.backend.repository;

import org.example.backend.entity.Story;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StoryRepository extends JpaRepository<Story, Long> {
    Optional<Story> findTopByProjectIdOrderByUpdatedAtDesc(Long projectId);
}
