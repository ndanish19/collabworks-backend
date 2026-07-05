package com.collabworks.controllerimpl;

import com.collabworks.controller.FileController;
import com.collabworks.entity.File;
import com.collabworks.serviceimpl.FileServiceImpl;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/files")
public class FileControllerImpl implements FileController {

    private final FileServiceImpl fileService;

    public FileControllerImpl(FileServiceImpl fileService) {
        this.fileService = fileService;
    }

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
    public Optional<File> getFileById(@PathVariable Long id) {
        return fileService.getFileById(id);
    }

    @Override
    @PutMapping("/{id}")
    public File updateFile(@PathVariable Long id,
                           @RequestBody File file) {

        file.setId(id);

        return fileService.updateFile(file);
    }

    @Override
    @DeleteMapping("/{id}")
    public void deleteFile(@PathVariable Long id) {
        fileService.deleteFile(id);
    }
}