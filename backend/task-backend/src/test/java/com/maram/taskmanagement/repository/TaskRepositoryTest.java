
package com.maram.taskmanagement.repository;

import com.maram.taskmanagement.entity.Task;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(
    replace = AutoConfigureTestDatabase.Replace.NONE
)
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    // Méthode utilitaire pour créer une tâche
    private Task createTask(String title) {
        Task task = new Task();
        task.setTitle(title);
        task.setDescription("Description de " + title);
        task.setCompleted(false);
        return task;
    }

    // 1. Vérifier que le Repository est accessible
    @Test
    void repositoryShouldBeAccessible() {
        assertNotNull(taskRepository);
    }

    // 2. Enregistrer une tâche
    @Test
    void shouldSaveTask() {
        Task task = createTask("Apprendre Spring Boot");

        Task savedTask = taskRepository.save(task);

        assertNotNull(savedTask.getId());
        assertEquals("Apprendre Spring Boot", savedTask.getTitle());
        assertFalse(savedTask.isCompleted());
    }

    // 3. Récupérer toutes les tâches
    @Test
    void shouldFindAllTasks() {

        Task task1 = createTask("Task 1");
        Task task2 = createTask("Task 2");

        taskRepository.save(task1);
        taskRepository.save(task2);

        List<Task> tasks = taskRepository.findAll();

        assertTrue(tasks.size() >= 2);
        assertTrue(tasks.stream()
                .anyMatch(t -> t.getTitle().equals("Task 1")));
        assertTrue(tasks.stream()
                .anyMatch(t -> t.getTitle().equals("Task 2")));
    }

    // 4. Rechercher une tâche par ID
    @Test
    void shouldFindTaskById() {
        Task task = createTask("Task à rechercher");

        Task savedTask = taskRepository.save(task);

        Optional<Task> result =
                taskRepository.findById(savedTask.getId());

        assertTrue(result.isPresent());
        assertEquals("Task à rechercher",
                     result.get().getTitle());
    }

    // 5. Vérifier l'existence d'une tâche
    @Test
    void shouldCheckTaskExistsById() {
        Task task = createTask("Task existante");

        Task savedTask = taskRepository.save(task);

        boolean exists =
                taskRepository.existsById(savedTask.getId());

        assertTrue(exists);
    }

    // 6. Vérifier qu'une tâche inexistante n'est pas trouvée
    @Test
    void shouldReturnEmptyWhenTaskDoesNotExist() {
        Optional<Task> result = taskRepository.findById(-1L);

        assertTrue(result.isEmpty());
    }

    // 7. Modifier une tâche
    @Test
    void shouldUpdateTask() {
        Task task = createTask("Ancien titre");

        Task savedTask = taskRepository.save(task);

        savedTask.setTitle("Nouveau titre");
        savedTask.setCompleted(true);

        Task updatedTask = taskRepository.save(savedTask);

        assertEquals("Nouveau titre", updatedTask.getTitle());
        assertTrue(updatedTask.isCompleted());
    }

    // 8. Supprimer une tâche par ID
    @Test
    void shouldDeleteTaskById() {
        Task task = createTask("Task à supprimer");

        Task savedTask = taskRepository.save(task);
        Long id = savedTask.getId();

        taskRepository.deleteById(id);

        assertFalse(taskRepository.existsById(id));
    }

    // 9. Supprimer une tâche avec delete()
    @Test
    void shouldDeleteTask() {
        Task task = createTask("Task à supprimer avec delete");

        Task savedTask = taskRepository.save(task);
        Long id = savedTask.getId();

        taskRepository.delete(savedTask);

        assertFalse(taskRepository.existsById(id));
    }

    // 10. Compter les tâches
   @Test
   void shouldCountTasks() {
        // Arrange : récupérer le nombre initial de tâches
        long initialCount = taskRepository.count();

        // Act : ajouter 3 tâches
        taskRepository.save(createTask("Task 1"));
        taskRepository.save(createTask("Task 2"));
        taskRepository.save(createTask("Task 3"));

        // Assert : vérifier l'augmentation de 3
        long count = taskRepository.count();

        assertEquals(initialCount + 3, count);
    }
}
