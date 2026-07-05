package com.collabworks.controller;

import com.collabworks.entity.Project;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Optional;

public interface ProjectController {

    Project createProject(@RequestBody Project project);

    List<Project> getAllProjects();

    Optional<Project> getProjectById(@PathVariable Long id);

    Project updateProject(@PathVariable Long id,
                          @RequestBody Project project);

    void deleteProject(@PathVariable Long id);
}