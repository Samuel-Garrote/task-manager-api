package com.samuelgarrote.taskmanager.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.samuelgarrote.taskmanager.dto.TaskRequest;
import com.samuelgarrote.taskmanager.dto.TaskResponse;
import com.samuelgarrote.taskmanager.mapper.TaskMapper;
import com.samuelgarrote.taskmanager.model.Task;
import com.samuelgarrote.taskmanager.service.TaskService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/tasks")
public class TaskController {
  private final TaskService taskService;
  private final TaskMapper taskMapper;

  TaskController(TaskService taskService, TaskMapper taskMapper) {
    this.taskService = taskService;
    this.taskMapper = taskMapper;
  }

  @PostMapping
  public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody TaskRequest request, Principal principal) {
    Task createdTask = taskService.createTask(request.title(), request.projectId(), principal.getName());
    return ResponseEntity.status(HttpStatus.CREATED).body(taskMapper.toResponse(createdTask));
  }

  @GetMapping("/{id}")
  public ResponseEntity<TaskResponse> findById(@PathVariable Long id, Principal principal) {
    Task task = taskService.findTaskById(id, principal.getName());
    return ResponseEntity.ok(taskMapper.toResponse(task));
  }

  @PutMapping("/{id}")
  public ResponseEntity<TaskResponse> updateTask(@PathVariable Long id, @Valid @RequestBody TaskRequest request,
      Principal principal) {
    Task updatedTask = taskService.updateTask(id, request.title(), request.projectId(), principal.getName());
    return ResponseEntity.ok(taskMapper.toResponse(updatedTask));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteTask(@PathVariable Long id, Principal principal) {
    taskService.deleteTask(id, principal.getName());
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/project/{projectId}")
  public ResponseEntity<List<TaskResponse>> findByProjectId(@PathVariable Long projectId, Principal principal) {
    List<TaskResponse> tasks = taskService.findByProjectId(projectId, principal.getName()).stream()
        .map(task -> taskMapper.toResponse(task))
        .toList();
    return ResponseEntity.ok(tasks);
  }
}
