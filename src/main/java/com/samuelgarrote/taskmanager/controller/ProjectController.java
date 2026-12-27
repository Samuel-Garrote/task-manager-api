package com.samuelgarrote.taskmanager.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.samuelgarrote.taskmanager.dto.ProjectRequest;
import com.samuelgarrote.taskmanager.dto.ProjectResponse;
import com.samuelgarrote.taskmanager.mapper.ProjectMapper;
import com.samuelgarrote.taskmanager.model.Project;
import com.samuelgarrote.taskmanager.service.ProjectService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/projects")
public class ProjectController {
  private final ProjectService projectService;
  private final ProjectMapper projectMapper;

  ProjectController(ProjectService projectService, ProjectMapper projectMapper) {
    this.projectService = projectService;
    this.projectMapper = projectMapper;
  }

  @PostMapping
  public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody ProjectRequest request,
      Principal principal) {
    Project createdProject = projectService.createProject(request.name(), principal.getName());
    return ResponseEntity.status(HttpStatus.CREATED).body(projectMapper.toResponse(createdProject));
  }

  @GetMapping
  public ResponseEntity<List<ProjectResponse>> findAll(Principal principal) {
    List<ProjectResponse> projects = projectService.findAllProjects(principal.getName()).stream()
        .map(project -> projectMapper.toResponse(project))
        .toList();
    return ResponseEntity.ok(projects);
  }
}
