package com.samuelgarrote.taskmanager.mapper;

import org.springframework.stereotype.Component;

import com.samuelgarrote.taskmanager.dto.ProjectResponse;
import com.samuelgarrote.taskmanager.model.Project;

@Component
public class ProjectMapper {
  public ProjectResponse toResponse(Project project) {
    return new ProjectResponse(project.getId(), project.getName());
  }
}
