package com.samuelgarrote.taskmanager.mapper;

import org.springframework.stereotype.Component;

import com.samuelgarrote.taskmanager.dto.TaskResponse;
import com.samuelgarrote.taskmanager.model.Task;

@Component
public class TaskMapper {
  public TaskResponse toResponse(Task task) {
    return new TaskResponse(task.getId(), task.getTitle(), task.getProject().getId());
  }
}
