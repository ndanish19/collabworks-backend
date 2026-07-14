package com.collabworks.service.service.impl;

import com.collabworks.api.entity.Project;
import com.collabworks.api.entity.User;
import com.collabworks.service.exception.ResourceNotFoundException;
import com.collabworks.service.repository.ProjectRepository;
import com.collabworks.service.repository.UserRepository;
import com.collabworks.service.service.ProjectService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    @Override
    @PreAuthorize("hasRole('MANAGER')")
    public Project createProject(Project project, Authentication authentication) {
        String email = authentication.getName();
        User manager = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email " + email));

        project.setCreatedBy(manager);
        resolveManagedUsers(project);
        return projectRepository.save(project);
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public List<Project> getAllProjects(Authentication authentication) {
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email " + email));

        boolean isAdmin = user.getRole() != null
                && "ADMIN".equalsIgnoreCase(user.getRole().getRoleName());

        if (isAdmin) {
            return projectRepository.findAll();
        }
        return projectRepository.findByCreatedBy(user);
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
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        existingProject.setProjectName(project.getProjectName());
        existingProject.setDescription(project.getDescription());
        existingProject.setStatus(project.getStatus());
        existingProject.setDeadline(project.getDeadline());

        resolveManagedUsers(project);
        existingProject.setUsers(project.getUsers());

        return projectRepository.save(existingProject);
    }

    @Override
    @PreAuthorize("hasRole('MANAGER')")
    public void deleteProject(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
        projectRepository.delete(project);
    }

    // ---------------- New methods ----------------

    @Override
    @PreAuthorize("hasAnyRole('MANAGER','TEAM_LEAD','EMPLOYEE','CLIENT')")
    public List<Project> getMyProjects(Authentication authentication) {
        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email " + email));

        return projectRepository.findByUsersContaining(user);
    }

    @Override
    @PreAuthorize("hasAnyRole('MANAGER','TEAM_LEAD','EMPLOYEE','CLIENT')")
    public List<User> getProjectMembers(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id " + projectId));

        return new ArrayList<>(project.getUsers());
    }

    @Override
    @PreAuthorize("hasAnyRole('MANAGER','TEAM_LEAD')")
    public List<User> getProjectEmployees(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id " + projectId));

        return project.getUsers().stream()
                .filter(u -> u.getRole() != null && "EMPLOYEE".equalsIgnoreCase(u.getRole().getRoleName()))
                .collect(Collectors.toList());
    }

    // ---------------- Helper ----------------

    /**
     * The frontend sends User objects containing only IDs (e.g. {"id": 3}).
     * Hibernate will reject these as detached entities on save unless we
     * re-fetch the *managed* User rows first. Otherwise you'll either get
     * a PersistentObjectException or, worse, Hibernate silently trying to
     * re-insert "users" rows.
     */
    private void resolveManagedUsers(Project project) {
        if (project.getUsers() == null || project.getUsers().isEmpty()) {
            return;
        }
        List<Long> ids = project.getUsers().stream()
                .map(User::getId)
                .collect(Collectors.toList());

        List<User> managedUsers = userRepository.findAllById(ids);
        project.setUsers(new java.util.HashSet<>(managedUsers));
    }
}