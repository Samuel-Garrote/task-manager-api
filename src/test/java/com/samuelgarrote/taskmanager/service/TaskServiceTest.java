package com.samuelgarrote.taskmanager.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.samuelgarrote.taskmanager.exception.ProjectNotFoundException;
import com.samuelgarrote.taskmanager.exception.TaskNotFoundException;
import com.samuelgarrote.taskmanager.messaging.TaskEventProducer;
import com.samuelgarrote.taskmanager.model.Project;
import com.samuelgarrote.taskmanager.model.Task;
import com.samuelgarrote.taskmanager.model.User;
import com.samuelgarrote.taskmanager.repository.ProjectRepository;
import com.samuelgarrote.taskmanager.repository.TaskRepository;

@ExtendWith(MockitoExtension.class)
public class TaskServiceTest {
  @Mock
  private TaskRepository taskRepository;
  @Mock
  private ProjectRepository projectRepository;
  @Mock
  private TaskEventProducer taskEventProducer;

  @InjectMocks
  private TaskService taskService;

  private final Project project = new Project("Groceries", new User("ana", "hashed"));

  @Test
  void shouldCreateTask() {
    when(projectRepository.findByIdAndUserUsername(1L, "ana")).thenReturn(Optional.of(project));
    when(taskRepository.save(any(Task.class))).thenReturn(new Task("Buy milk", project));

    Task result = taskService.createTask("Buy milk", 1L, "ana");

    assertThat(result.getTitle()).isEqualTo("Buy milk");
    verify(taskEventProducer).publishTaskCreated(any());
  }

  @Test
  void shouldNotCreateTaskWhenProjectNotFound() {
    when(projectRepository.findByIdAndUserUsername(99L, "ana")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> taskService.createTask("Buy milk", 99L, "ana"))
        .isInstanceOf(ProjectNotFoundException.class);

    verify(taskRepository, never()).save(any());
  }

  @Test
  void shouldCreateTaskWhenKafkaFails() {
    when(projectRepository.findByIdAndUserUsername(1L, "ana")).thenReturn(Optional.of(project));
    when(taskRepository.save(any(Task.class))).thenReturn(new Task("Buy milk", project));
    doThrow(new RuntimeException("Kafka is down")).when(taskEventProducer).publishTaskCreated(any());

    Task result = taskService.createTask("Buy milk", 1L, "ana");

    assertThat(result.getTitle()).isEqualTo("Buy milk");
  }

  @Test
  void shouldReturnTaskFound() {
    when(taskRepository.findByIdAndProjectUserUsername(1L, "ana")).thenReturn(Optional.of(new Task("task1", project)));

    Task result = taskService.findTaskById(1L, "ana");

    assertThat(result.getTitle()).isEqualTo("task1");
  }

  @Test
  void shouldThrowWhenTaskNotFound() {
    when(taskRepository.findByIdAndProjectUserUsername(99L, "ana")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> taskService.findTaskById(99L, "ana")).isInstanceOf(TaskNotFoundException.class);
  }

  @Test
  void shouldUpdateTask() {
    Task task = new Task("task1", project);
    when(taskRepository.findByIdAndProjectUserUsername(1L, "ana")).thenReturn(Optional.of(task));
    when(projectRepository.findByIdAndUserUsername(1L, "ana")).thenReturn(Optional.of(project));
    when(taskRepository.save(task)).thenReturn(task);

    Task result = taskService.updateTask(1L, "Task1", 1L, "ana");

    assertThat(result.getTitle()).isEqualTo("Task1");
  }

  @Test
  void shouldDeleteTask() {
    Task task = new Task("task1", project);
    when(taskRepository.findByIdAndProjectUserUsername(1L, "ana")).thenReturn(Optional.of(task));

    taskService.deleteTask(1L, "ana");

    verify(taskRepository).delete(task);
  }

  @Test
  void shouldReturnTasksWhenProjectHasTasks() {
    when(projectRepository.findByIdAndUserUsername(1L, "ana")).thenReturn(Optional.of(project));
    when(taskRepository.findByProjectId(1L)).thenReturn(List.of(new Task("hello", project), new Task("bye", project)));

    List<Task> result = taskService.findByProjectId(1L, "ana");

    assertThat(result).hasSize(2);
    assertThat(result.get(0).getTitle()).isEqualTo("hello");
    assertThat(result.get(1).getTitle()).isEqualTo("bye");
  }
}
