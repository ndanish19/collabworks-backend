package com.collabworks.controller;

import com.collabworks.entity.File;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Optional;

public interface FileController {

    File createFile(@RequestBody File file);

    List<File> getAllFiles();

    Optional<File> getFileById(@PathVariable Long id);

    File updateFile(@PathVariable Long id,
                    @RequestBody File file);

    void deleteFile(@PathVariable Long id);

}