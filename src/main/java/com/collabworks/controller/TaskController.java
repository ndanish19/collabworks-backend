package com.collabworks.controller;

import com.collabworks.entity.Task;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Optional;

public interface TaskController {

    Task createTask(@RequestBody Task task);

    List<Task> getAllTasks();

    Optional<Task> getTaskById(@PathVariable Long id);

    Task updateTask(@PathVariable Long id,
                    @RequestBody Task task);

    void deleteTask(@PathVariable Long id);
}