package com.project.taskprocessor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.taskprocessor.dto.TaskCreateRequest;
import com.project.taskprocessor.model.TaskType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TaskProcessorApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void contextLoads() {
    }

    @Test
    void shouldCreateTask() throws Exception {
        TaskCreateRequest request = new TaskCreateRequest(
                TaskType.REPORT_GENERATION,
                "{\"userId\": 42}"
        );

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.taskId").exists())
                .andExpect(jsonPath("$.status").value("QUEUED"))
                .andExpect(jsonPath("$.type").value("REPORT_GENERATION"));
    }

    @Test
    void shouldGetTaskById() throws Exception {
        // Create a task first
        TaskCreateRequest request = new TaskCreateRequest(
                TaskType.EMAIL_SENDING,
                "{\"to\": \"user@example.com\"}"
        );

        MvcResult createResult = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isAccepted())
                .andReturn();

        String taskId = objectMapper.readTree(
                createResult.getResponse().getContentAsString())
                .get("taskId").asText();

        // Fetch it
        mockMvc.perform(get("/api/tasks/" + taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.taskId").value(taskId))
                .andExpect(jsonPath("$.type").value("EMAIL_SENDING"));
    }

    @Test
    void shouldReturn404ForUnknownTask() throws Exception {
        mockMvc.perform(get("/api/tasks/nonexistent-id"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldListAllTasks() throws Exception {
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void shouldReturnMetrics() throws Exception {
        mockMvc.perform(get("/api/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeWorkers").exists())
                .andExpect(jsonPath("$.queueSize").exists())
                .andExpect(jsonPath("$.totalSubmitted").exists())
                .andExpect(jsonPath("$.tasksByStatus").exists())
                .andExpect(jsonPath("$.tasksByType").exists());
    }

    @Test
    void shouldRejectInvalidRequest() throws Exception {
        // Missing required 'type' field
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldCreateTaskWithPriority() throws Exception {
        TaskCreateRequest request = new TaskCreateRequest();
        request.setType(TaskType.PAYMENT_PROCESSING);
        request.setPayload("{\"amount\": 99.99}");
        request.setPriority(10);
        request.setMaxRetries(5);

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.priority").value(10))
                .andExpect(jsonPath("$.maxRetries").value(5));
    }
}
