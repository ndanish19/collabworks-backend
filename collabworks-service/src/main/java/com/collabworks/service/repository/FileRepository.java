package com.collabworks.service.repository;

import com.collabworks.api.entity.File;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FileRepository extends JpaRepository<File, Long> {

}