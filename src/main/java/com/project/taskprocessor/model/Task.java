package com.project.taskprocessor.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/**
 * Core entity representing a background task.
 * Tracks full lifecycle: creation → queuing → execution → completion/failure.
 */
@Entity
@Table(name = "tasks", indexes = {
    @Index(name = "idx_task_status", columnList = "status"),
    @Index(name = "idx_task_created", columnList = "createdAt")
})
public class Task {

    @Id
    @Column(length = 36, nullable = false, updatable = false)
    private String id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status;

    @Column(columnDefinition = "TEXT")
    private String payload;

    @Column(columnDefinition = "TEXT")
    private String result;

    @Column(columnDefinition = "TEXT")
    private String errorMessage;

    @Column(nullable = false)
    private int retryCount = 0;

    @Column(nullable = false)
    private int maxRetries = 3;

    @Column(nullable = false)
    private Instant createdAt;

    private Instant startedAt;

    private Instant finishedAt;

    @Column(nullable = false)
    private int priority = 0;  // higher = more urgent

    // === Constructors ===

    public Task() {
        this.id = UUID.randomUUID().toString();
        this.status = TaskStatus.QUEUED;
        this.createdAt = Instant.now();
    }

    public Task(TaskType type, String payload, int maxRetries, int priority) {
        this();
        this.type = type;
        this.payload = payload;
        this.maxRetries = maxRetries;
        this.priority = priority;
    }

    // === State Transition Methods (enforces FSM rules) ===

    public void markRunning() {
        if (this.status != TaskStatus.QUEUED && this.status != TaskStatus.RETRYING) {
            throw new IllegalStateException(
                "Cannot transition to RUNNING from " + this.status);
        }
        this.status = TaskStatus.RUNNING;
        this.startedAt = Instant.now();
    }

    public void markSuccess(String result) {
        if (this.status != TaskStatus.RUNNING) {
            throw new IllegalStateException(
                "Cannot transition to SUCCESS from " + this.status);
        }
        this.status = TaskStatus.SUCCESS;
        this.result = result;
        this.finishedAt = Instant.now();
    }

    public void markFailed(String errorMessage) {
        if (this.status != TaskStatus.RUNNING) {
            throw new IllegalStateException(
                "Cannot transition to FAILED from " + this.status);
        }
        this.status = TaskStatus.FAILED;
        this.errorMessage = errorMessage;
        this.finishedAt = Instant.now();
    }

    public void markRetrying() {
        if (this.status != TaskStatus.FAILED) {
            throw new IllegalStateException(
                "Cannot transition to RETRYING from " + this.status);
        }
        this.retryCount++;
        this.status = TaskStatus.RETRYING;
        this.errorMessage = null;
        this.finishedAt = null;
    }

    public void markFailedPermanent(String errorMessage) {
        this.status = TaskStatus.FAILED_PERMANENT;
        this.errorMessage = errorMessage;
        this.finishedAt = Instant.now();
    }

    public boolean canRetry() {
        return this.retryCount < this.maxRetries;
    }

    /**
     * Calculate exponential backoff delay for retries.
     * Formula: initialDelay * multiplier^(retryCount - 1)
     */
    public long getBackoffDelayMs(long initialDelayMs, double multiplier) {
        if (retryCount <= 0) return 0;
        return (long) (initialDelayMs * Math.pow(multiplier, retryCount - 1));
    }

    // === Getters and Setters ===

    public String getId() { return id; }

    public TaskType getType() { return type; }
    public void setType(TaskType type) { this.type = type; }

    public TaskStatus getStatus() { return status; }

    public String getPayload() { return payload; }
    public void setPayload(String payload) { this.payload = payload; }

    public String getResult() { return result; }

    public String getErrorMessage() { return errorMessage; }

    public int getRetryCount() { return retryCount; }

    public int getMaxRetries() { return maxRetries; }
    public void setMaxRetries(int maxRetries) { this.maxRetries = maxRetries; }

    public Instant getCreatedAt() { return createdAt; }

    public Instant getStartedAt() { return startedAt; }

    public Instant getFinishedAt() { return finishedAt; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    @Override
    public String toString() {
        return "Task{id='" + id + "', type=" + type + ", status=" + status +
               ", retries=" + retryCount + "/" + maxRetries + "}";
    }
}
