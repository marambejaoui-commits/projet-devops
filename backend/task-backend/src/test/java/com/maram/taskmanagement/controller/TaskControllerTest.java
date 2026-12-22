package com.maram.taskmanagement.controller;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.maram.taskmanagement.entity.Task;
import com.maram.taskmanagement.service.TaskService;
 
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @Test
void testGetAllTasks() throws Exception {

    // Arrange
    Task task1 = new Task();
    task1.setId(1L);
    task1.setTitle("Apprendre Docker");
    task1.setDescription("Pratiquer Docker");
    task1.setCompleted(false);

    Task task2 = new Task();
    task2.setId(2L);
    task2.setTitle("Apprendre Jenkins");
    task2.setDescription("Pratiquer Jenkins");
    task2.setCompleted(true);

    when(taskService.getAllTasks())
            .thenReturn(List.of(task1, task2));

    // Act + Assert
    mockMvc.perform(get("/api/tasks"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].title")
                    .value("Apprendre Docker"))
            .andExpect(jsonPath("$[1].title")
                    .value("Apprendre Jenkins"));

    verify(taskService, times(1)).getAllTasks();
}
@Test
void testGetTaskById() throws Exception {

    // Arrange
    Task task = new Task();
    task.setId(1L);
    task.setTitle("Apprendre Docker");
    task.setDescription("Pratiquer Docker");
    task.setCompleted(false);

    when(taskService.getTaskById(1L))
            .thenReturn(task);

    // Act + Assert
    mockMvc.perform(get("/api/tasks/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.title")
                    .value("Apprendre Docker"))
            .andExpect(jsonPath("$.description")
                    .value("Pratiquer Docker"))
            .andExpect(jsonPath("$.completed").value(false));

    verify(taskService, times(1)).getTaskById(1L);
}
@Test
void testCreateTask() throws Exception {

    // Arrange
    when(taskService.createTask(any(Task.class)))
            .thenAnswer(invocation -> {
                Task task = invocation.getArgument(0);
                task.setId(3L);
                return task;
            });

    String json = """
            {
                "title": "Apprendre Docker",
                "description": "Pratiquer Docker",
                "completed": false
            }
            """;

    // Act + Assert
    mockMvc.perform(post("/api/tasks")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(3))
            .andExpect(jsonPath("$.title")
                    .value("Apprendre Docker"))
            .andExpect(jsonPath("$.description")
                    .value("Pratiquer Docker"))
            .andExpect(jsonPath("$.completed").value(false));

    verify(taskService, times(1)).createTask(any(Task.class));
}
@Test
void testUpdateTask() throws Exception {

    // Arrange
    when(taskService.updateTask(eq(1L), any(Task.class)))
            .thenAnswer(invocation -> {
                Task task = invocation.getArgument(1);
                task.setId(1L);
                return task;
            });

    String json = """
            {
                "title": "Docker avancé",
                "description": "Pratiquer Docker et Kubernetes",
                "completed": true
            }
            """;

    // Act + Assert
    mockMvc.perform(put("/api/tasks/1")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.title")
                    .value("Docker avancé"))
            .andExpect(jsonPath("$.description")
                    .value("Pratiquer Docker et Kubernetes"))
            .andExpect(jsonPath("$.completed").value(true));

    verify(taskService, times(1))
            .updateTask(eq(1L), any(Task.class));
}
@Test
void testDeleteTask() throws Exception {

    // Arrange
    doNothing().when(taskService).deleteTask(1L);

    // Act + Assert
    mockMvc.perform(delete("/api/tasks/1"))
            .andExpect(status().isOk());

    verify(taskService, times(1)).deleteTask(1L);
}
@Test
void testGetTaskById_NotFound() throws Exception {

    when(taskService.getTaskById(99L))
            .thenThrow(new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Task not found"
            ));

    mockMvc.perform(get("/api/tasks/99"))
            .andExpect(status().isNotFound());

    verify(taskService, times(1)).getTaskById(99L);
}
@Test
void testUpdateTask_NotFound() throws Exception {

    when(taskService.updateTask(eq(99L), any(Task.class)))
            .thenThrow(new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Task not found"
            ));

    String json = """
            {
                "title": "Nouvelle tâche",
                "description": "Description",
                "completed": false
            }
            """;

    mockMvc.perform(put("/api/tasks/99")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
            .andExpect(status().isNotFound());

    verify(taskService, times(1))
            .updateTask(eq(99L), any(Task.class));
}
@Test
void testDeleteTask_NotFound() throws Exception {

    doThrow(new ResponseStatusException(
            HttpStatus.NOT_FOUND, "Task not found"
    )).when(taskService).deleteTask(99L);

    mockMvc.perform(delete("/api/tasks/99"))
            .andExpect(status().isNotFound());

    verify(taskService, times(1)).deleteTask(99L);
}
@Test
void testCreateTask_InvalidTitle() throws Exception {

    String json = """
            {
                "title": "",
                "description": "Description",
                "completed": false
            }
            """;

    mockMvc.perform(post("/api/tasks")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
            .andExpect(status().isBadRequest());

    verify(taskService, never()).createTask(any(Task.class));
}
@Test
void testUpdateTask_InvalidTitle() throws Exception {

    String json = """
            {
                "title": "",
                "description": "Description",
                "completed": false
            }
            """;

    mockMvc.perform(put("/api/tasks/1")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
            .andExpect(status().isBadRequest());

    verify(taskService, never())
            .updateTask(anyLong(), any(Task.class));
}
}