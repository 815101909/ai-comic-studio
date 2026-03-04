package org.example.backend.repository;

import org.example.backend.entity.Character;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CharacterRepository extends JpaRepository<Character, Long> {
    List<Character> findByProjectId(Long projectId);
    void deleteByProjectId(Long projectId);
}
