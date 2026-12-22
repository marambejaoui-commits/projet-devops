
package com.maram.taskmanagement.service;
import com.maram.taskmanagement.entity.Task;
import com.maram.taskmanagement.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    // Afficher toutes les tâches
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    // Afficher une tâche par ID
    public Task getTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Task not found"));
    }

    // Ajouter une tâche
    public Task createTask(Task task) {
        return taskRepository.save(task);
    }

    // Modifier une tâche
    public Task updateTask(Long id, Task newTask) {
        Task task = getTaskById(id);

        task.setTitle(newTask.getTitle());
        task.setDescription(newTask.getDescription());
        task.setCompleted(newTask.isCompleted());

        return taskRepository.save(task);
    }

    // Supprimer une tâche
    public void deleteTask(Long id) {
        Task task = getTaskById(id);
        taskRepository.delete(task);
    }
}
