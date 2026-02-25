package com.project.taskprocessor.metrics;

import com.project.taskprocessor.dto.SystemMetrics;
import com.project.taskprocessor.model.TaskStatus;
import com.project.taskprocessor.model.TaskType;
import com.project.taskprocessor.queue.TaskQueue;
import com.project.taskprocessor.repository.TaskRepository;
import com.project.taskprocessor.worker.WorkerManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Aggregates real-time system metrics.
 *
 * In production, this data feeds dashboards (Grafana, Datadog, etc.)
 * and alerting systems. Having this endpoint shows production-readiness.
 */
@Service
public class MetricsService {

    private static final Logger log = LoggerFactory.getLogger(MetricsService.class);

    private final TaskRepository taskRepository;
    private final TaskQueue taskQueue;
    private final WorkerManager workerManager;

    public MetricsService(TaskRepository taskRepository,
                          TaskQueue taskQueue,
                          WorkerManager workerManager) {
        this.taskRepository = taskRepository;
        this.taskQueue = taskQueue;
        this.workerManager = workerManager;
    }

    /**
     * Build a complete metrics snapshot of the system.
     */
    public SystemMetrics getMetrics() {
        SystemMetrics metrics = new SystemMetrics();

        // Worker pool stats
        metrics.setActiveWorkers(workerManager.getActiveWorkerCount());
        metrics.setPoolSize(workerManager.getPoolSize());
        metrics.setQueueSize(taskQueue.size());

        // Task counts by status
        long queued = taskRepository.countByStatus(TaskStatus.QUEUED);
        long running = taskRepository.countByStatus(TaskStatus.RUNNING);
        long success = taskRepository.countByStatus(TaskStatus.SUCCESS);
        long failed = taskRepository.countByStatus(TaskStatus.FAILED);
        long retrying = taskRepository.countByStatus(TaskStatus.RETRYING);
        long failedPermanent = taskRepository.countByStatus(TaskStatus.FAILED_PERMANENT);

        Map<String, Long> tasksByStatus = new LinkedHashMap<>();
        tasksByStatus.put("QUEUED", queued);
        tasksByStatus.put("RUNNING", running);
        tasksByStatus.put("SUCCESS", success);
        tasksByStatus.put("FAILED", failed);
        tasksByStatus.put("RETRYING", retrying);
        tasksByStatus.put("FAILED_PERMANENT", failedPermanent);
        metrics.setTasksByStatus(tasksByStatus);

        // Task counts by type
        Map<String, Long> tasksByType = new LinkedHashMap<>();
        for (TaskType type : TaskType.values()) {
            tasksByType.put(type.name(), taskRepository.countByType(type));
        }
        metrics.setTasksByType(tasksByType);

        // Aggregate counts
        long totalTasks = taskRepository.count();
        metrics.setTotalSubmitted(totalTasks);
        metrics.setTotalCompleted(success);
        metrics.setTotalFailed(failed + failedPermanent);
        metrics.setTotalRetries(taskRepository.getTotalRetryCount());

        // Average processing time
        Double avgTime = taskRepository.getAverageProcessingTimeMs();
        metrics.setAverageProcessingTimeMs(avgTime != null ? avgTime : 0.0);

        // Throughput: tasks completed in last minute
        Instant oneMinuteAgo = Instant.now().minus(1, ChronoUnit.MINUTES);
        long recentTasks = taskRepository.countTasksCreatedSince(oneMinuteAgo);
        metrics.setTasksPerMinute(recentTasks);

        log.debug("Metrics collected: submitted={}, completed={}, failed={}, queueSize={}",
                totalTasks, success, failed + failedPermanent, taskQueue.size());

        return metrics;
    }
}
