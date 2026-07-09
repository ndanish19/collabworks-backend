package com.collabworks.service.service.impl;

import com.collabworks.api.entity.Task;
import com.collabworks.service.exception.ResourceNotFoundException;
import com.collabworks.service.repository.TaskRepository;
import com.collabworks.service.service.TaskService;
import org.springframework.security.access.prepost.PreAuthorize;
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
    @PreAuthorize("hasAnyRole('MANAGER','TEAM_LEAD')")
    public Task createTask(Task task) {

        task.setCreatedAt(LocalDateTime.now());

        return taskRepository.save(task);
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','TEAM_LEAD','EMPLOYEE','CLIENT')")
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','TEAM_LEAD','EMPLOYEE','CLIENT')")
    public Optional<Task> getTaskById(Long id) {
        return taskRepository.findById(id);
    }

    @Override
    @PreAuthorize("hasAnyRole('MANAGER','TEAM_LEAD','EMPLOYEE')")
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
    @PreAuthorize("hasAnyRole('MANAGER','TEAM_LEAD')")
    public void deleteTask(Long id) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Task not found"));

        taskRepository.delete(task);
    }
}