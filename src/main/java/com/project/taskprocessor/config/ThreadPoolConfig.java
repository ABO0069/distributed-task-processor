package com.project.taskprocessor.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * Configures the worker thread pool.
 *
 * This is production-critical: too few threads = slow processing,
 * too many = resource exhaustion. Configurable via application.properties.
 */
@Configuration
public class ThreadPoolConfig {

    private static final Logger log = LoggerFactory.getLogger(ThreadPoolConfig.class);

    @Value("${task.worker.pool-size:4}")
    private int poolSize;

    @Value("${task.worker.queue-capacity:100}")
    private int queueCapacity;

    @Value("${task.worker.thread-prefix:task-worker-}")
    private String threadPrefix;

    /**
     * Creates a configurable thread pool for async task execution.
     * Uses CallerRunsPolicy: if pool is full, the calling thread runs the task.
     * This provides natural backpressure instead of rejecting tasks.
     */
    @Bean(name = "taskWorkerPool")
    public Executor taskWorkerPool() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(poolSize);
        executor.setMaxPoolSize(poolSize * 2);
        executor.setQueueCapacity(queueCapacity);
        executor.setThreadNamePrefix(threadPrefix);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();

        log.info("Worker thread pool initialized: coreSize={}, maxSize={}, queueCapacity={}",
                poolSize, poolSize * 2, queueCapacity);

        return executor;
    }
}
