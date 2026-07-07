package com.collabworks.api.controller;

import com.collabworks.api.entity.File;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Optional;

public interface FileController {

    File createFile(@RequestBody File file);

    List<File> getAllFiles();

    Optional<File> getFileById(@PathVariable("id") Long id);

    File updateFile(
            @PathVariable("id") Long id,
            @RequestBody File file
    );

    void deleteFile(@PathVariable("id") Long id);

}