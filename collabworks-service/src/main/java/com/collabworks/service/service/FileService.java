package com.collabworks.service.service;

import com.collabworks.api.entity.File;

import java.util.List;
import java.util.Optional;

public interface FileService {

    File createFile(File file);

    List<File> getAllFiles();

    Optional<File> getFileById(Long id);

    File updateFile(File file);

    void deleteFile(Long id);

}