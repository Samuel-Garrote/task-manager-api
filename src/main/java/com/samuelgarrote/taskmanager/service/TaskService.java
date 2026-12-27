package com.samuelgarrote.taskmanager.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.samuelgarrote.taskmanager.exception.ProjectNotFoundException;
import com.samuelgarrote.taskmanager.exception.TaskNotFoundException;
import com.samuelgarrote.taskmanager.messaging.TaskCreatedEvent;
import com.samuelgarrote.taskmanager.messaging.TaskEventProducer;
import com.samuelgarrote.taskmanager.model.Project;
import com.samuelgarrote.taskmanager.model.Task;
import com.samuelgarrote.taskmanager.repository.ProjectRepository;
import com.samuelgarrote.taskmanager.repository.TaskRepository;

@Service
public class TaskService {
  private static final Logger log = LoggerFactory.getLogger(TaskService.class);

  private final TaskRepository taskRepository;
  private final ProjectRepository projectRepository;
  private final TaskEventProducer taskEventProducer;

  TaskService(TaskRepository taskRepository, ProjectRepository projectRepository,
      TaskEventProducer taskEventProducer) {
    this.taskRepository = taskRepository;
    this.projectRepository = projectRepository;
    this.taskEventProducer = taskEventProducer;
  }

  public Task createTask(String title, Long projectId, String username) {
    Project project = findProject(projectId, username);
    Task savedTask = taskRepository.save(new Task(title, project));

    // If Kafka fails, the task is still created
    try {
      taskEventProducer.publishTaskCreated(new TaskCreatedEvent(savedTask.getId(), savedTask.getTitle()));
    } catch (Exception e) {
      log.error("Failed to publish TaskCreatedEvent for task id={}", savedTask.getId(), e);
    }

    return savedTask;
  }

  public Task findTaskById(Long id, String username) {
    return taskRepository.findByIdAndProjectUserUsername(id, username)
        .orElseThrow(() -> new TaskNotFoundException());
  }

  public Task updateTask(Long id, String title, Long projectId, String username) {
    Task task = findTaskById(id, username);
    task.setTitle(title);
    task.setProject(findProject(projectId, username));
    return taskRepository.save(task);
  }

  public void deleteTask(Long id, String username) {
    Task task = findTaskById(id, username);
    taskRepository.delete(task);
  }

  public List<Task> findByProjectId(Long projectId, String username) {
    findProject(projectId, username);
    return taskRepository.findByProjectId(projectId);
  }

  private Project findProject(Long projectId, String username) {
    return projectRepository.findByIdAndUserUsername(projectId, username)
        .orElseThrow(() -> new ProjectNotFoundException());
  }
}
