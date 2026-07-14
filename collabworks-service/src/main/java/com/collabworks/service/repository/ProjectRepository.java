package com.collabworks.service.repository;

import com.collabworks.api.entity.Project;
import com.collabworks.api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByUsersContaining(User user);
    List<Project> findByCreatedBy(User createdBy);

}