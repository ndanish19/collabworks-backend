package com.collabworks.service.controllerimpl;

import com.collabworks.api.controller.FileController;
import com.collabworks.api.entity.File;
import com.collabworks.service.service.impl.FileServiceImpl;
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
    public Optional<File> getFileById(@PathVariable("id") Long id) {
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
}