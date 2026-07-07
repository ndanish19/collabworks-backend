package com.collabworks.service.service.impl;

import com.collabworks.api.entity.File;
import com.collabworks.api.entity.Project;
import com.collabworks.api.entity.User;

import com.collabworks.service.exception.ResourceNotFoundException;
import com.collabworks.service.repository.FileRepository;
import com.collabworks.service.repository.ProjectRepository;
import com.collabworks.service.repository.UserRepository;
import com.collabworks.service.service.FileService;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class FileServiceImpl implements FileService {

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

    @Override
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
    public List<File> getAllFiles() {
        return fileRepository.findAll();
    }

    @Override
    public Optional<File> getFileById(Long id) {
        return fileRepository.findById(id);
    }

    @Override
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

    @Override
    public void deleteFile(Long id) {

        fileRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("File not found"));

        fileRepository.deleteById(id);
    }
}