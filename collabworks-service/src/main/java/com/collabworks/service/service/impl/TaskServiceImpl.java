package com.collabworks.service.service.impl;

import com.collabworks.api.entity.Project;
import com.collabworks.api.entity.Task;
import com.collabworks.service.exception.ResourceNotFoundException;
import com.collabworks.service.repository.ProjectRepository;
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
    private final ProjectRepository projectRepository;

    public TaskServiceImpl(TaskRepository taskRepository,
                           ProjectRepository projectRepository) {

        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
    }

    @Override
    @PreAuthorize("hasAnyRole('MANAGER','TEAM_LEAD')")
    public Task createTask(Task task) {

        Project managedProject = projectRepository.findById(task.getProject().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found"));

        task.setProject(managedProject);

        task.setCreatedAt(LocalDateTime.now());

        validateAssignment(task);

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

        Project managedProject = projectRepository.findById(task.getProject().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project not found"));

        existingTask.setTaskName(task.getTaskName());
        existingTask.setDescription(task.getDescription());
        existingTask.setStatus(task.getStatus());
        existingTask.setPriority(task.getPriority());
        existingTask.setDueDate(task.getDueDate());
        existingTask.setProject(managedProject);
        existingTask.setAssignedUser(task.getAssignedUser());

        validateAssignment(existingTask);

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

    /**
     * Validates that the assigned user belongs to the selected project.
     */
    private void validateAssignment(Task task) {

        if (task.getProject() == null || task.getAssignedUser() == null) {
            return;
        }

        boolean isMember = task.getProject()
                .getUsers()
                .stream()
                .anyMatch(user ->
                        user.getId().equals(task.getAssignedUser().getId()));

        if (!isMember) {
            throw new IllegalArgumentException(
                    "Assigned user is not a member of this project"
            );
        }
    }
}