package com.collabworks.service.service.impl;

import com.collabworks.api.entity.Project;
import com.collabworks.service.exception.ResourceNotFoundException;
import com.collabworks.service.repository.ProjectRepository;
import com.collabworks.service.service.ProjectService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Override
    @PreAuthorize("hasRole('MANAGER')")
    public Project createProject(Project project) {
        return projectRepository.save(project);
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','TEAM_LEAD','EMPLOYEE','CLIENT')")
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','TEAM_LEAD','EMPLOYEE','CLIENT')")
    public Project getProjectById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("project not found with id " + id));
    }

    @Override
    @PreAuthorize("hasRole('MANAGER')")
    public Project updateProject(Project project) {

        Project existingProject = projectRepository.findById(project.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found"));

        existingProject.setProjectName(project.getProjectName());
        existingProject.setDescription(project.getDescription());
        existingProject.setStatus(project.getStatus());
        existingProject.setDeadline(project.getDeadline());
        existingProject.setUsers(project.getUsers());

        return projectRepository.save(existingProject);
    }

    @Override
    @PreAuthorize("hasRole('MANAGER')")
    public void deleteProject(Long id) {

        Project project = projectRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found"));

        projectRepository.delete(project);
    }
}