package com.project.taskprocessor.dto;

import com.project.taskprocessor.model.Task;
import com.project.taskprocessor.model.TaskStatus;
import com.project.taskprocessor.model.TaskType;

import java.time.Instant;

/**
 * Response DTO — never expose the raw entity to the client.
 * This controls exactly what the API returns.
 */
public class TaskResponse {

    private String taskId;
    private TaskType type;
    private TaskStatus status;
    private String payload;
    private String result;
    private String errorMessage;
    private int retryCount;
    private int maxRetries;
    private int priority;
    private Instant createdAt;
    private Instant startedAt;
    private Instant finishedAt;

    // === Factory Method (Entity → DTO) ===

    public static TaskResponse fromEntity(Task task) {
        TaskResponse response = new TaskResponse();
        response.taskId = task.getId();
        response.type = task.getType();
        response.status = task.getStatus();
        response.payload = task.getPayload();
        response.result = task.getResult();
        response.errorMessage = task.getErrorMessage();
        response.retryCount = task.getRetryCount();
        response.maxRetries = task.getMaxRetries();
        response.priority = task.getPriority();
        response.createdAt = task.getCreatedAt();
        response.startedAt = task.getStartedAt();
        response.finishedAt = task.getFinishedAt();
        return response;
    }

    // === Getters ===

    public String getTaskId() { return taskId; }
    public TaskType getType() { return type; }
    public TaskStatus getStatus() { return status; }
    public String getPayload() { return payload; }
    public String getResult() { return result; }
    public String getErrorMessage() { return errorMessage; }
    public int getRetryCount() { return retryCount; }
    public int getMaxRetries() { return maxRetries; }
    public int getPriority() { return priority; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getFinishedAt() { return finishedAt; }
}
