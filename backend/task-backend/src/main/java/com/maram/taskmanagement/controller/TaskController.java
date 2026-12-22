
package com.maram.taskmanagement.controller;
import jakarta.validation.Valid;
import com.maram.taskmanagement.dto.TaskRequest;
import com.maram.taskmanagement.dto.TaskResponse;
import com.maram.taskmanagement.entity.Task;
import com.maram.taskmanagement.service.TaskService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:50174")
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // Convertir une entité Task en TaskResponse
    private TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.isCompleted()
        );
    }

    // Convertir TaskRequest en entité Task
    private Task toEntity(TaskRequest request) {
        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setCompleted(request.isCompleted());
        return task;
    }

    // GET : afficher toutes les tâches
    @GetMapping
    public List<TaskResponse> getAllTasks() {
        return taskService.getAllTasks()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // GET : afficher une tâche par ID
    @GetMapping("/{id}")
    public TaskResponse getTaskById(@PathVariable Long id) {
        return toResponse(taskService.getTaskById(id));
    }

    // POST : ajouter une tâche
    @PostMapping
    public TaskResponse createTask(@Valid @RequestBody TaskRequest request) {
        Task task = toEntity(request);
        return toResponse(taskService.createTask(task));
    }

    // PUT : modifier une tâche
    @PutMapping("/{id}")
    public TaskResponse updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request) {

        Task task = toEntity(request);
        return toResponse(taskService.updateTask(id, task));
    }

    // DELETE : supprimer une tâche
    @DeleteMapping("/{id}")
    public void deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
    }
}
