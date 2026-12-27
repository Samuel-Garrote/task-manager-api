package com.samuelgarrote.taskmanager.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.samuelgarrote.taskmanager.exception.InvalidCredentialsException;
import com.samuelgarrote.taskmanager.model.Project;
import com.samuelgarrote.taskmanager.model.User;
import com.samuelgarrote.taskmanager.repository.ProjectRepository;
import com.samuelgarrote.taskmanager.repository.UserRepository;

@Service
public class ProjectService {
  private final ProjectRepository projectRepository;
  private final UserRepository userRepository;

  ProjectService(ProjectRepository projectRepository, UserRepository userRepository) {
    this.projectRepository = projectRepository;
    this.userRepository = userRepository;
  }

  public Project createProject(String name, String username) {
    User user = userRepository.findByUsername(username)
        .orElseThrow(() -> new InvalidCredentialsException());
    return projectRepository.save(new Project(name, user));
  }

  public List<Project> findAllProjects(String username) {
    return projectRepository.findByUserUsername(username);
  }
}
