package com.collabworks.controllerimpl;

import com.collabworks.controller.ProjectController;
import com.collabworks.entity.Project;
import com.collabworks.serviceimpl.ProjectServiceImpl;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/projects")
public class ProjectControllerImpl implements ProjectController {

    private final ProjectServiceImpl projectService;

    public ProjectControllerImpl(ProjectServiceImpl projectService) {
        this.projectService = projectService;
    }

    @Override
    @PostMapping
    public Project createProject(@RequestBody Project project) {
        return projectService.createProject(project);
    }

    @Override
    @GetMapping
    public List<Project> getAllProjects() {
        return projectService.getAllProjects();
    }

    @Override
    @GetMapping("/{id}")
    public Optional<Project> getProjectById(@PathVariable Long id) {
        return projectService.getProjectById(id);
    }

    @Override
    @PutMapping("/{id}")
    public Project updateProject(@PathVariable Long id,
                                 @RequestBody Project project) {

        project.setId(id);
        return projectService.updateProject(project);
    }

    @Override
    @DeleteMapping("/{id}")
    public void deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);

    }
}