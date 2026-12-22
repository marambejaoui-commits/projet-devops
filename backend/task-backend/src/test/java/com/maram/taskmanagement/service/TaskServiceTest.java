
package com.maram.taskmanagement.service;

import com.maram.taskmanagement.entity.Task;
import com.maram.taskmanagement.repository.TaskRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void testGetAllTasks() {

        // Arrange : préparer les données
        Task task1 = new Task();
        task1.setId(1L);
        task1.setTitle("Apprendre DevOps");

        Task task2 = new Task();
        task2.setId(2L);
        task2.setTitle("Apprendre Jenkins");

        when(taskRepository.findAll())
                .thenReturn(List.of(task1, task2));

        // Act : exécuter la méthode à tester
        List<Task> result = taskService.getAllTasks();

        // Assert : vérifier le résultat
        assertEquals(2, result.size());
        assertEquals("Apprendre DevOps", result.get(0).getTitle());
        assertEquals("Apprendre Jenkins", result.get(1).getTitle());

        verify(taskRepository, times(1)).findAll();
    }

@Test
void testGetTaskById_Success() {

    // Arrange
    Task task = new Task();
    task.setId(1L);
    task.setTitle("Apprendre Jenkins");

    when(taskRepository.findById(1L))
            .thenReturn(java.util.Optional.of(task));

    // Act
    Task result = taskService.getTaskById(1L);

    // Assert
    assertNotNull(result);
    assertEquals(1L, result.getId());
    assertEquals("Apprendre Jenkins", result.getTitle());

    verify(taskRepository, times(1)).findById(1L);
}

@Test
void testGetTaskById_NotFound() {

    // Arrange
    when(taskRepository.findById(99L))
            .thenReturn(java.util.Optional.empty());

    // Act + Assert
    org.springframework.web.server.ResponseStatusException exception =
            assertThrows(
                    org.springframework.web.server.ResponseStatusException.class,
                    () -> taskService.getTaskById(99L)
            );

    assertEquals(404, exception.getStatusCode().value());

    verify(taskRepository, times(1)).findById(99L);
}

@Test
void testCreateTask() {

    // Arrange
    Task task = new Task();
    task.setTitle("Apprendre Docker");
    task.setDescription("Pratiquer Docker pour DevOps");
    task.setCompleted(false);

    when(taskRepository.save(task)).thenReturn(task);

    // Act
    Task result = taskService.createTask(task);

    // Assert
    assertNotNull(result);
    assertEquals("Apprendre Docker", result.getTitle());
    assertEquals("Pratiquer Docker pour DevOps", result.getDescription());
    assertFalse(result.isCompleted());

    verify(taskRepository, times(1)).save(task);
}
@Test
void testUpdateTask_Success() {

    // Arrange
    Task existingTask = new Task();
    existingTask.setId(1L);
    existingTask.setTitle("Ancien titre");
    existingTask.setDescription("Ancienne description");
    existingTask.setCompleted(false);

    Task newTask = new Task();
    newTask.setTitle("Nouveau titre");
    newTask.setDescription("Nouvelle description");
    newTask.setCompleted(true);

    when(taskRepository.findById(1L))
            .thenReturn(java.util.Optional.of(existingTask));

    when(taskRepository.save(existingTask))
            .thenReturn(existingTask);

    // Act
    Task result = taskService.updateTask(1L, newTask);

    // Assert
    assertEquals("Nouveau titre", result.getTitle());
    assertEquals("Nouvelle description", result.getDescription());
    assertTrue(result.isCompleted());

    verify(taskRepository, times(1)).findById(1L);
    verify(taskRepository, times(1)).save(existingTask);
}
@Test
void testUpdateTask_NotFound() {

    // Arrange
    Task newTask = new Task();
    newTask.setTitle("Nouveau titre");

    when(taskRepository.findById(99L))
            .thenReturn(java.util.Optional.empty());

    // Act + Assert
    assertThrows(ResponseStatusException.class, () -> {
        taskService.updateTask(99L, newTask);
    });

    verify(taskRepository, times(1)).findById(99L);
    verify(taskRepository, never()).save(any(Task.class));
}
@Test
void testDeleteTask_Success() {

    // Arrange
    Task task = new Task();
    task.setId(1L);
    task.setTitle("Apprendre Docker");

    when(taskRepository.findById(1L))
            .thenReturn(java.util.Optional.of(task));

    // Act
    taskService.deleteTask(1L);

    // Assert
    verify(taskRepository, times(1)).findById(1L);
    verify(taskRepository, times(1)).delete(task);
}
@Test
void testDeleteTask_NotFound() {

    // Arrange
    when(taskRepository.findById(99L))
            .thenReturn(java.util.Optional.empty());

    // Act + Assert
    assertThrows(ResponseStatusException.class, () -> {
        taskService.deleteTask(99L);
    });

    verify(taskRepository, times(1)).findById(99L);
    verify(taskRepository, never()).delete(any(Task.class));
}

}
