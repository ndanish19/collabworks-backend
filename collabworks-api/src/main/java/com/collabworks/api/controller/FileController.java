package com.collabworks.api.controller;

import com.collabworks.api.entity.File;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileController {

    // Existing CRUD - unchanged
    File createFile(@RequestBody File file);

    List<File> getAllFiles();

    File getFileById(@PathVariable("id") Long id);

    File updateFile(
            @PathVariable("id") Long id,
            @RequestBody File file
    );

    void deleteFile(@PathVariable("id") Long id);

    // Upload - now derives the uploader from the authenticated JWT principal
    File uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("projectId") Long projectId,
            Authentication authentication
    );

    // Project-scoped listing
    List<File> getFilesByProject(@PathVariable("projectId") Long projectId);

    // Download
    ResponseEntity<Resource> downloadFile(@PathVariable("id") Long id);
}