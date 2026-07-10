package com.collabworks.service.repository;

import com.collabworks.api.entity.File;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FileRepository extends JpaRepository<File, Long> {

    List<File> findByProjectId(Long projectId);

}