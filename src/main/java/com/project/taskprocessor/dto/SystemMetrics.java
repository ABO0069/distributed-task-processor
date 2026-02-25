package com.project.taskprocessor.dto;

import java.time.Instant;
import java.util.Map;

/**
 * System health and performance metrics.
 * This is what production monitoring dashboards consume.
 */
public class SystemMetrics {

    private int activeWorkers;
    private int poolSize;
    private int queueSize;
    private long totalSubmitted;
    private long totalCompleted;
    private long totalFailed;
    private long totalRetries;
    private double averageProcessingTimeMs;
    private Map<String, Long> tasksByStatus;
    private Map<String, Long> tasksByType;
    private double tasksPerMinute;
    private Instant timestamp;

    public SystemMetrics() {
        this.timestamp = Instant.now();
    }

    // === Getters and Setters ===

    public int getActiveWorkers() { return activeWorkers; }
    public void setActiveWorkers(int activeWorkers) { this.activeWorkers = activeWorkers; }

    public int getPoolSize() { return poolSize; }
    public void setPoolSize(int poolSize) { this.poolSize = poolSize; }

    public int getQueueSize() { return queueSize; }
    public void setQueueSize(int queueSize) { this.queueSize = queueSize; }

    public long getTotalSubmitted() { return totalSubmitted; }
    public void setTotalSubmitted(long totalSubmitted) { this.totalSubmitted = totalSubmitted; }

    public long getTotalCompleted() { return totalCompleted; }
    public void setTotalCompleted(long totalCompleted) { this.totalCompleted = totalCompleted; }

    public long getTotalFailed() { return totalFailed; }
    public void setTotalFailed(long totalFailed) { this.totalFailed = totalFailed; }

    public long getTotalRetries() { return totalRetries; }
    public void setTotalRetries(long totalRetries) { this.totalRetries = totalRetries; }

    public double getAverageProcessingTimeMs() { return averageProcessingTimeMs; }
    public void setAverageProcessingTimeMs(double averageProcessingTimeMs) {
        this.averageProcessingTimeMs = averageProcessingTimeMs;
    }

    public Map<String, Long> getTasksByStatus() { return tasksByStatus; }
    public void setTasksByStatus(Map<String, Long> tasksByStatus) {
        this.tasksByStatus = tasksByStatus;
    }

    public Map<String, Long> getTasksByType() { return tasksByType; }
    public void setTasksByType(Map<String, Long> tasksByType) {
        this.tasksByType = tasksByType;
    }

    public double getTasksPerMinute() { return tasksPerMinute; }
    public void setTasksPerMinute(double tasksPerMinute) { this.tasksPerMinute = tasksPerMinute; }

    public Instant getTimestamp() { return timestamp; }
}
