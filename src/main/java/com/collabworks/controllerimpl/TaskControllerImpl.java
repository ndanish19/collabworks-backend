package com.collabworks.controllerimpl;

import com.collabworks.controller.TaskController;
import com.collabworks.entity.Task;
import com.collabworks.serviceimpl.TaskServiceImpl;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/tasks")
public class TaskControllerImpl implements TaskController {

    private final TaskServiceImpl taskService;

    public TaskControllerImpl(TaskServiceImpl taskService) {
        this.taskService = taskService;
    }

    @Override
    @PostMapping
    public Task createTask(@RequestBody Task task) {
        return taskService.createTask(task);
    }

    @Override
    @GetMapping
    public List<Task> getAllTasks() {
        return taskService.getAllTasks();
    }

    @Override
    @GetMapping("/{id}")
    public Optional<Task> getTaskById(@PathVariable Long id) {
        return taskService.getTaskById(id);
    }

    @Override
    @PutMapping("/{id}")
    public Task updateTask(@PathVariable Long id,
                           @RequestBody Task task) {

        task.setId(id);

        return taskService.updateTask(task);
    }

    @Override
    @DeleteMapping("/{id}")
    public void deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
    }
}