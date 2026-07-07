package com.collabworks.api.controller;

import com.collabworks.api.entity.Task;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Optional;

public interface TaskController {

    Task createTask(@RequestBody Task task);

    List<Task> getAllTasks();

    Optional<Task> getTaskById(@PathVariable("id") Long id);

    Task updateTask(
            @PathVariable("id") Long id,
            @RequestBody Task task
    );

    void deleteTask(@PathVariable("id") Long id);

}