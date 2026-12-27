package com.samuelgarrote.taskmanager.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.samuelgarrote.taskmanager.model.Task;

public interface TaskRepository extends JpaRepository<Task, Long> {
  List<Task> findByProjectId(Long projectId);

  Optional<Task> findByIdAndProjectUserUsername(Long id, String username);
}
