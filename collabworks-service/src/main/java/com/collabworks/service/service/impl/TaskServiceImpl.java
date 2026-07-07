package com.collabworks.service.service.impl;

import com.collabworks.api.entity.Task;
import com.collabworks.service.exception.ResourceNotFoundException;
import com.collabworks.service.repository.TaskRepository;
import com.collabworks.service.service.TaskService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;

    public TaskServiceImpl(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public Task createTask(Task task) {

        task.setCreatedAt(LocalDateTime.now());

        return taskRepository.save(task);
    }

    @Override
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    @Override
    public Optional<Task> getTaskById(Long id) {
        return taskRepository.findById(id);
    }

    @Override
    public Task updateTask(Task task) {

        Task existingTask = taskRepository.findById(task.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found"));

        existingTask.setTaskName(task.getTaskName());
        existingTask.setDescription(task.getDescription());
        existingTask.setStatus(task.getStatus());
        existingTask.setPriority(task.getPriority());
        existingTask.setDueDate(task.getDueDate());
        existingTask.setProject(task.getProject());
        existingTask.setAssignedUser(task.getAssignedUser());

        return taskRepository.save(existingTask);
    }


    @Override
    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
    }
}