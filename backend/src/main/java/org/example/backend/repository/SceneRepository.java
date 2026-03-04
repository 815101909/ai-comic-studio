package org.example.backend.repository;

import org.example.backend.entity.Scene;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SceneRepository extends JpaRepository<Scene, Long> {
    List<Scene> findByProjectId(Long projectId);
    Optional<Scene> findByProjectIdAndSeq(Long projectId, Integer seq);
    void deleteByProjectId(Long projectId);
}
