package com.collabworks.api.controller;

import com.collabworks.api.entity.Project;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.security.core.Authentication;
import java.util.List;
import java.util.Optional;
import com.collabworks.api.entity.User;

public interface ProjectController {





    Project getProjectById(@PathVariable("id") Long id);

    Project updateProject(
            @PathVariable("id") Long id,
            @RequestBody Project project
    );

    void deleteProject(@PathVariable("id") Long id);
    Project createProject(@RequestBody Project project, Authentication authentication);

    List<Project> getAllProjects(Authentication authentication);

    List<Project> getMyProjects(Authentication authentication);

    List<User> getProjectMembers(@PathVariable("id") Long id);

    List<User> getProjectEmployees(@PathVariable("id") Long id);
}