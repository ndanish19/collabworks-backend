package com.collabworks.service.controllerimpl;

import com.collabworks.api.controller.ProjectController;
import com.collabworks.api.entity.Project;
import com.collabworks.service.service.impl.ProjectServiceImpl;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import java.util.List;
import java.util.Optional;
import com.collabworks.api.entity.User;

@RestController
@RequestMapping("/api/projects")
public class ProjectControllerImpl implements ProjectController {

    private final ProjectServiceImpl projectService;

    public ProjectControllerImpl(ProjectServiceImpl projectService) {
        this.projectService = projectService;
    }

    @Override
    @PostMapping
    public Project createProject(@RequestBody Project project, Authentication authentication) {
        return projectService.createProject(project, authentication);
    }

    @Override
    @GetMapping
    public List<Project> getAllProjects(Authentication authentication) {
        return projectService.getAllProjects(authentication);
    }

    @Override
    @GetMapping("/{id}")
    public Project getProjectById(@PathVariable("id") Long id) {
        System.out.println("inside project controller");
        return projectService.getProjectById(id);
    }

    @Override
    @PutMapping("/{id}")
    public Project updateProject(@PathVariable("id") Long id, @RequestBody Project project) {

        project.setId(id);
        return projectService.updateProject(project);
    }

    @Override
    @DeleteMapping("/{id}")
    public void deleteProject(@PathVariable("id") Long id) {
        projectService.deleteProject(id);

    }
    @Override
    @GetMapping("/my-projects")
    public List<Project> getMyProjects(Authentication authentication) {
        return projectService.getMyProjects(authentication);
    }

    @Override
    @GetMapping("/{id}/members")
    public List<User> getProjectMembers(@PathVariable("id") Long id) {
        return projectService.getProjectMembers(id);
    }

    @Override
    @GetMapping("/{id}/employees")
    public List<User> getProjectEmployees(@PathVariable("id") Long id) {
        return projectService.getProjectEmployees(id);
    }
}