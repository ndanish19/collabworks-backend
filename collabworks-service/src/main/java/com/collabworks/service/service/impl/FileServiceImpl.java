package com.collabworks.service.service.impl;

import com.collabworks.api.entity.File;
import com.collabworks.api.entity.Project;
import com.collabworks.api.entity.User;

import com.collabworks.service.exception.ResourceNotFoundException;
import com.collabworks.service.repository.FileRepository;
import com.collabworks.service.repository.ProjectRepository;
import com.collabworks.service.repository.UserRepository;
import com.collabworks.service.service.FileService;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {

    private static final String UPLOAD_DIR = "uploads";

    private final FileRepository fileRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public FileServiceImpl(FileRepository fileRepository,
                           ProjectRepository projectRepository,
                           UserRepository userRepository) {

        this.fileRepository = fileRepository;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    // ---------- Existing CRUD (unchanged) ----------

    @Override
    @PreAuthorize("hasAnyRole('MANAGER','TEAM_LEAD','EMPLOYEE')")
    public File createFile(File file) {

        file.setUploadedAt(LocalDateTime.now());

        Project project = projectRepository.findById(
                file.getProject().getId()
        ).orElseThrow(() ->
                new ResourceNotFoundException("Project not found"));

        User uploadedBy = userRepository.findById(
                file.getUploadedBy().getId()
        ).orElseThrow(() ->
                new ResourceNotFoundException("User not found"));

        file.setProject(project);
        file.setUploadedBy(uploadedBy);

        return fileRepository.save(file);
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','TEAM_LEAD','EMPLOYEE','CLIENT')")
    public List<File> getAllFiles() {
        return fileRepository.findAll();
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','TEAM_LEAD','EMPLOYEE','CLIENT')")
    public File getFileById(Long id) {
        return fileRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("File not found"));
    }

    @Override
    @PreAuthorize("hasAnyRole('MANAGER','TEAM_LEAD','EMPLOYEE')")
    public File updateFile(File file) {

        File existingFile = fileRepository.findById(file.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("File not found"));

        existingFile.setFileName(file.getFileName());
        existingFile.setFilePath(file.getFilePath());
        existingFile.setFileType(file.getFileType());
        existingFile.setFileSize(file.getFileSize());

        Project project = projectRepository.findById(
                file.getProject().getId()
        ).orElseThrow(() ->
                new ResourceNotFoundException("Project not found"));

        User uploadedBy = userRepository.findById(
                file.getUploadedBy().getId()
        ).orElseThrow(() ->
                new ResourceNotFoundException("User not found"));

        existingFile.setProject(project);
        existingFile.setUploadedBy(uploadedBy);

        return fileRepository.save(existingFile);
    }

    // ---------- Delete: physical file + DB record ----------

    @Override
    @PreAuthorize("hasAnyRole('MANAGER','TEAM_LEAD')")
    public void deleteFile(Long id) {

        File file = fileRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("File not found"));

        Path path = Paths.get(file.getFilePath());

        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Failed to delete physical file: " + path, e);
        }

        fileRepository.delete(file);
    }

    // ---------- Upload: now resolves user by email, not client-supplied ID ----------

    @Override
    @PreAuthorize("hasAnyRole('MANAGER','TEAM_LEAD','EMPLOYEE')")
    public File uploadFile(MultipartFile multipartFile, Long projectId, String email) {

        if (multipartFile == null || multipartFile.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file is empty");
        }

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found"));

        User uploadedBy = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        try {
            Path uploadDirPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadDirPath)) {
                Files.createDirectories(uploadDirPath);
            }

            String originalFilename = sanitizeFilename(multipartFile.getOriginalFilename());
            String storedFilename = UUID.randomUUID() + "_" + originalFilename;

            Path targetPath = uploadDirPath.resolve(storedFilename);
            Files.copy(multipartFile.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            File file = new File(
                    originalFilename,
                    targetPath.toString(),
                    multipartFile.getContentType(),
                    multipartFile.getSize(),
                    LocalDateTime.now(),
                    project,
                    uploadedBy
            );

            return fileRepository.save(file);

        } catch (IOException e) {
            throw new UncheckedIOException("Failed to store uploaded file", e);
        }
    }

    private String sanitizeFilename(String filename) {
        if (filename == null || filename.isBlank()) {
            return "unnamed_file";
        }
        String cleaned = Paths.get(filename).getFileName().toString();
        return cleaned.replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    // ---------- Project-scoped listing ----------

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','TEAM_LEAD','EMPLOYEE','CLIENT')")
    public List<File> getFilesByProject(Long projectId) {

        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("Project not found");
        }

        return fileRepository.findByProjectId(projectId);
    }

    // ---------- Download ----------

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','TEAM_LEAD','EMPLOYEE','CLIENT')")
    public Resource downloadFile(Long id) {

        File file = fileRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("File not found"));

        Path path = Paths.get(file.getFilePath());

        try {
            Resource resource = new UrlResource(path.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException(
                        "Physical file missing on disk: " + file.getFileName());
            }

            return resource;

        } catch (MalformedURLException e) {
            throw new UncheckedIOException(new IOException(e));
        }
    }
}