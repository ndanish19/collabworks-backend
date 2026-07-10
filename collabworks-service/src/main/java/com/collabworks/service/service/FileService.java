package com.collabworks.service.service;

import com.collabworks.api.entity.File;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileService {

    // Existing CRUD
    File createFile(File file);

    List<File> getAllFiles();

    File getFileById(Long id);

    File updateFile(File file);

    void deleteFile(Long id);               // deletes physical file + DB record

    // Upload - now takes the authenticated user's email instead of a client-supplied ID
    File uploadFile(MultipartFile file, Long projectId, String email);

    List<File> getFilesByProject(Long projectId);

    Resource downloadFile(Long id);
}