package org.example.backend.repository;

import org.example.backend.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    Optional<Project> findByIdAndUserId(Long id, Long userId);
    List<Project> findByUserIdOrderByUpdatedAtDesc(Long userId);
}
