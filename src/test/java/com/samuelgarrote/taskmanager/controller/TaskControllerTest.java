package com.samuelgarrote.taskmanager.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.samuelgarrote.taskmanager.dto.TaskResponse;
import com.samuelgarrote.taskmanager.exception.TaskNotFoundException;
import com.samuelgarrote.taskmanager.mapper.TaskMapper;
import com.samuelgarrote.taskmanager.model.Project;
import com.samuelgarrote.taskmanager.model.Task;
import com.samuelgarrote.taskmanager.model.User;
import com.samuelgarrote.taskmanager.security.JwtService;
import com.samuelgarrote.taskmanager.service.TaskService;

@WebMvcTest(TaskController.class)
@AutoConfigureMockMvc(addFilters = false)
public class TaskControllerTest {
  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private JwtService jwtService;
  @MockitoBean
  private TaskService taskService;
  @MockitoBean
  private TaskMapper taskMapper;

  @Test
  void shouldCreateTaskAndReturn201() throws Exception {
    // Arrange
    Task savedTask = new Task("task1", new Project("project", new User("ana", "hashed")));
    when(taskService.createTask("task1", 1L, "ana")).thenReturn(savedTask);
    when(taskMapper.toResponse(savedTask)).thenReturn(new TaskResponse(1L, "task1", 1L));

    String requestBody = """
        {
          "title": "task1",
          "projectId": 1
        }
        """;

    // Act and Assert
    mockMvc.perform(post("/tasks").principal(() -> "ana").contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").value(1L))
        .andExpect(jsonPath("$.title").value("task1"));
  }

  @Test
  void shouldReturn400WhenTitleIsBlank() throws Exception {
    String requestBody = """
        {
          "title": "",
          "projectId": 1
        }
        """;

    mockMvc.perform(post("/tasks").principal(() -> "ana").contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("Title is required"));
  }

  @Test
  void shouldReturn404WhenTaskNotFound() throws Exception {
    when(taskService.findTaskById(99L, "ana")).thenThrow(new TaskNotFoundException());

    mockMvc.perform(get("/tasks/99").principal(() -> "ana"))
        .andExpect(status().isNotFound());
  }
}
