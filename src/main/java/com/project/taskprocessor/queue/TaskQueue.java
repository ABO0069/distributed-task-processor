package com.project.taskprocessor.queue;

import com.project.taskprocessor.model.Task;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe priority queue for task scheduling.
 *
 * Tasks are ordered by:
 *   1. Priority (descending — higher priority first)
 *   2. Submission order (ascending — FIFO within same priority)
 *
 * Uses PriorityBlockingQueue which is thread-safe and blocks on poll()
 * when empty — perfect for producer-consumer patterns.
 */
@Component
public class TaskQueue {

    private static final Logger log = LoggerFactory.getLogger(TaskQueue.class);

    /**
     * Wrapper that adds ordering metadata to tasks.
     */
    public record QueuedTask(Task task, long sequenceNumber) {}

    private final AtomicLong sequenceCounter = new AtomicLong(0);

    private final PriorityBlockingQueue<QueuedTask> queue =
            new PriorityBlockingQueue<>(100,
                    Comparator
                        // Higher priority first (descending)
                        .comparingInt((QueuedTask qt) -> -qt.task().getPriority())
                        // Then FIFO order (ascending sequence)
                        .thenComparingLong(QueuedTask::sequenceNumber)
            );

    /**
     * Add a task to the queue.
     */
    public void enqueue(Task task) {
        long seq = sequenceCounter.incrementAndGet();
        queue.offer(new QueuedTask(task, seq));
        log.debug("Task enqueued: id={}, type={}, priority={}, queueSize={}",
                task.getId(), task.getType(), task.getPriority(), queue.size());
    }

    /**
     * Retrieve and remove the highest-priority task.
     * Returns null if queue is empty (non-blocking).
     */
    public Task poll() {
        QueuedTask qt = queue.poll();
        if (qt != null) {
            log.debug("Task dequeued: id={}, queueSize={}", qt.task().getId(), queue.size());
            return qt.task();
        }
        return null;
    }

    /**
     * Current number of tasks waiting in the queue.
     */
    public int size() {
        return queue.size();
    }

    /**
     * Check if the queue has pending tasks.
     */
    public boolean isEmpty() {
        return queue.isEmpty();
    }
}
