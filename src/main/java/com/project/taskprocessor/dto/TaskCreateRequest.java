package com.project.taskprocessor.dto;

import com.project.taskprocessor.model.TaskType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO for creating a new task.
 * Validates input before it reaches the service layer.
 */
public class TaskCreateRequest {

    @NotNull(message = "Task type is required")
    private TaskType type;

    private String payload;

    @Min(value = 0, message = "Max retries must be >= 0")
    @Max(value = 10, message = "Max retries must be <= 10")
    private int maxRetries = 3;

    @Min(value = 0, message = "Priority must be >= 0")
    @Max(value = 10, message = "Priority must be <= 10")
    private int priority = 0;

    // === Constructors ===

    public TaskCreateRequest() {}

    public TaskCreateRequest(TaskType type, String payload) {
        this.type = type;
        this.payload = payload;
    }

    // === Getters and Setters ===

    public TaskType getType() { return type; }
    public void setType(TaskType type) { this.type = type; }

    public String getPayload() { return payload; }
    public void setPayload(String payload) { this.payload = payload; }

    public int getMaxRetries() { return maxRetries; }
    public void setMaxRetries(int maxRetries) { this.maxRetries = maxRetries; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }
}
