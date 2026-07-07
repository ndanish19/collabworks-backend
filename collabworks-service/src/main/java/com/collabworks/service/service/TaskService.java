package com.collabworks.service.service;

import com.collabworks.api.entity.Task;

import java.util.List;
import java.util.Optional;

public interface TaskService {

    Task createTask(Task task);

    List<Task> getAllTasks();

    Optional<Task> getTaskById(Long id);

    Task updateTask(Task task);

    void deleteTask(Long id);
}