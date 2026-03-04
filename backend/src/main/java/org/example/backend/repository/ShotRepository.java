package org.example.backend.repository;

import org.example.backend.entity.Shot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShotRepository extends JpaRepository<Shot, Long> {
    void deleteBySceneIdIn(List<Long> sceneIds);
    Optional<Shot> findFirstBySceneIdOrderBySeqAsc(Long sceneId);
}
