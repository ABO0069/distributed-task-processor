package com.project.taskprocessor.service;

import com.project.taskprocessor.dto.TaskCreateRequest;
import com.project.taskprocessor.exception.RateLimitExceededException;
import com.project.taskprocessor.exception.TaskNotFoundException;
import com.project.taskprocessor.model.Task;
import com.project.taskprocessor.model.TaskStatus;
import com.project.taskprocessor.queue.TaskQueue;
import com.project.taskprocessor.repository.TaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Core service layer.
 * Handles task lifecycle management, rate limiting, and orchestration.
 */
@Service
public class TaskService {

    private static final Logger log = LoggerFactory.getLogger(TaskService.class);

    private final TaskRepository taskRepository;
    private final TaskQueue taskQueue;

    @Value("${task.rate-limit.max-per-minute:60}")
    private int maxTasksPerMinute;

    public TaskService(TaskRepository taskRepository, TaskQueue taskQueue) {
        this.taskRepository = taskRepository;
        this.taskQueue = taskQueue;
    }

    /**
     * Create a new task, persist it, and add to the processing queue.
     * Enforces rate limiting before accepting the task.
     */
    @Transactional
    public Task createTask(TaskCreateRequest request) {
        // === Rate Limiting Check ===
        Instant oneMinuteAgo = Instant.now().minus(1, ChronoUnit.MINUTES);
        long recentTasks = taskRepository.countTasksCreatedSince(oneMinuteAgo);

        if (recentTasks >= maxTasksPerMinute) {
            throw new RateLimitExceededException(
                String.format("Rate limit exceeded: %d tasks in last minute (max: %d)",
                    recentTasks, maxTasksPerMinute));
        }

        // === Create and persist task ===
        Task task = new Task(
            request.getType(),
            request.getPayload(),
            request.getMaxRetries(),
            request.getPriority()
        );

        task = taskRepository.save(task);
        log.info("Task created: id={}, type={}, priority={}",
                task.getId(), task.getType(), task.getPriority());

        // === Enqueue for processing ===
        taskQueue.enqueue(task);

        return task;
    }

    /**
     * Get a task by ID.
     */
    public Task getTask(String taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));
    }

    /**
     * Get all tasks, optionally filtered by status.
     */
    public List<Task> getAllTasks(TaskStatus status) {
        if (status != null) {
            return taskRepository.findByStatus(status);
        }
        return taskRepository.findAll();
    }

    /**
     * Cancel a task if it's still queued (not yet running).
     */
    @Transactional
    public Task cancelTask(String taskId) {
        Task task = getTask(taskId);

        if (task.getStatus() != TaskStatus.QUEUED) {
            throw new IllegalStateException(
                "Cannot cancel task in " + task.getStatus() + " state. " +
                "Only QUEUED tasks can be cancelled.");
        }

        task.markFailedPermanent("Cancelled by user");
        task = taskRepository.save(task);
        log.info("Task cancelled: id={}", taskId);

        return task;
    }

    /**
     * Get count of tasks by status.
     */
    public long getCountByStatus(TaskStatus status) {
        return taskRepository.countByStatus(status);
    }
}
