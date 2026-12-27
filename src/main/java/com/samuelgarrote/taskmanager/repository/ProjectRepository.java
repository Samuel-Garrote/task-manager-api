package com.samuelgarrote.taskmanager.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.samuelgarrote.taskmanager.model.Project;

public interface ProjectRepository extends JpaRepository<Project, Long> {
  List<Project> findByUserUsername(String username);

  Optional<Project> findByIdAndUserUsername(Long id, String username);
}
