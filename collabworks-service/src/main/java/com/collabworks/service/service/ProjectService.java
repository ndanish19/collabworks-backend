package com.collabworks.service.service;

import com.collabworks.api.entity.Project;
import com.collabworks.api.entity.User;
import org.springframework.security.core.Authentication;

import java.util.List;

public interface ProjectService {

    Project createProject(Project project, Authentication authentication);



    Project getProjectById(Long id);

    Project updateProject(Project project);

    void deleteProject(Long id);

    List<Project> getMyProjects(Authentication authentication);

    List<User> getProjectMembers(Long projectId);

    List<User> getProjectEmployees(Long projectId);
    List<Project> getAllProjects(Authentication authentication);
}