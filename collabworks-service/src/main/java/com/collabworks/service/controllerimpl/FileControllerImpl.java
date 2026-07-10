package com.collabworks.service.controllerimpl;

import com.collabworks.api.controller.FileController;
import com.collabworks.api.entity.File;
import com.collabworks.service.service.FileService;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/files")
public class FileControllerImpl implements FileController {

    private final FileService fileService;

    public FileControllerImpl(FileService fileService) {
        this.fileService = fileService;
    }

    // ---------- Existing CRUD ----------

    @Override
    @PostMapping
    public File createFile(@RequestBody File file) {
        return fileService.createFile(file);
    }

    @Override
    @GetMapping
    public List<File> getAllFiles() {
        return fileService.getAllFiles();
    }

    @Override
    @GetMapping("/{id}")
    public File getFileById(@PathVariable("id") Long id) {
        return fileService.getFileById(id);
    }

    @Override
    @PutMapping("/{id}")
    public File updateFile(@PathVariable("id") Long id,
                           @RequestBody File file) {
        file.setId(id);
        return fileService.updateFile(file);
    }

    @Override
    @DeleteMapping("/{id}")
    public void deleteFile(@PathVariable("id") Long id) {
        fileService.deleteFile(id);
    }

    // ---------- Upload ----------

    @Override
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public File uploadFile(@RequestParam("file") MultipartFile file,
                           @RequestParam("projectId") Long projectId,
                           Authentication authentication) {

        String email = authentication.getName();
        return fileService.uploadFile(file, projectId, email);
    }

    // ---------- Project-scoped listing ----------

    @Override
    @GetMapping("/project/{projectId}")
    public List<File> getFilesByProject(@PathVariable("projectId") Long projectId) {
        return fileService.getFilesByProject(projectId);
    }

    // ---------- Download ----------

    @Override
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadFile(@PathVariable("id") Long id) {

        File metadata = fileService.getFileById(id);
        Resource resource = fileService.downloadFile(id);

        String contentType = metadata.getFileType() != null
                ? metadata.getFileType()
                : "application/octet-stream";

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + metadata.getFileName() + "\"")
                .body(resource);
    }
}