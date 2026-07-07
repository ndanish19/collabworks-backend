package com.collabworks.service.repository;

import com.collabworks.api.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;


public interface ProjectRepository extends JpaRepository<Project,Long>{
}
