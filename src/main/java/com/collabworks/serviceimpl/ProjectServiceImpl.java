package com.collabworks.serviceimpl;

import com.collabworks.entity.Project;
import com.collabworks.exception.ResourceNotFoundException;
import com.collabworks.repository.ProjectRepository;
import com.collabworks.service.ProjectService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Override
    public Project createProject(Project project) {
        return projectRepository.save(project);
    }

    @Override
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    @Override
    public Optional<Project> getProjectById(Long id) {
        return projectRepository.findById(id);
    }

    @Override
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
    public void deleteProject(Long id) {
        projectRepository.deleteById(id);
    }
}