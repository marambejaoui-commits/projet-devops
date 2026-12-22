
package com.maram.taskmanagement;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import com.maram.taskmanagement.repository.TaskRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TaskIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCompleteTaskCrudLifecycle() throws Exception {

        // 1. CREATE : créer une tâche
        String request = """
                {
                    "title": "Integration Test",
                    "description": "Test complet CRUD",
                    "completed": false
                }
                """;

        String response = mockMvc.perform(post("/api/tasks")
                        .contentType("application/json")
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value("Integration Test"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode json = objectMapper.readTree(response);
        Long id = json.get("id").asLong();

        // Vérifier l'enregistrement dans MySQL
        assertTrue(taskRepository.findById(id).isPresent());


        // 2. READ : récupérer la tâche par ID
        mockMvc.perform(get("/api/tasks/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.title").value("Integration Test"));


        // 3. UPDATE : modifier la tâche
        String updateRequest = """
                {
                    "title": "Updated Task",
                    "description": "Description modifiée",
                    "completed": true
                }
                """;

        mockMvc.perform(put("/api/tasks/" + id)
                        .contentType("application/json")
                        .content(updateRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Task"))
                .andExpect(jsonPath("$.completed").value(true));


        // Vérifier la modification dans MySQL
        assertEquals(
                "Updated Task",
                taskRepository.findById(id).get().getTitle()
        );


        // 4. DELETE : supprimer la tâche
        mockMvc.perform(delete("/api/tasks/" + id))
                .andExpect(status().isOk());

        // Vérifier la suppression dans MySQL
        assertFalse(taskRepository.findById(id).isPresent());
    }
}
