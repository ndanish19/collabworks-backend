package com.collabworks.service.service;

import com.collabworks.api.entity.Project;

import java.util.List;
import java.util.Optional;

public interface ProjectService {

    Project createProject(Project project);

    List<Project> getAllProjects();

    Project getProjectById(Long id);

    Project updateProject(Project project);

    void deleteProject(Long id);

}