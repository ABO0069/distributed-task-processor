# Distributed Task Processing System

A production-grade backend service that accepts tasks via REST API and processes them asynchronously using worker threads, a priority queue, and retry logic with exponential backoff.

## Architecture

```
Client → REST API → Task Queue → Worker Pool → Task Processor
                        ↓
                    Task Store (H2 DB)
```

### Module Structure

```
com.project.taskprocessor
├── controller/      # REST endpoints (TaskController, MetricsController)
├── service/         # Business logic + rate limiting (TaskService)
├── queue/           # Thread-safe priority queue (TaskQueue)
├── worker/          # Worker pool + retry engine (WorkerManager, TaskProcessor)
├── model/           # JPA entity + enums (Task, TaskStatus, TaskType)
├── repository/      # Database layer (TaskRepository)
├── config/          # Thread pool configuration (ThreadPoolConfig)
├── metrics/         # Monitoring aggregation (MetricsService)
├── dto/             # Request/Response DTOs
└── exception/       # Global exception handling
```

## Task State Machine

```
QUEUED → RUNNING → SUCCESS
               ↘ FAILED → RETRYING → (back to RUNNING)
                                  ↘ FAILED_PERMANENT
```

## Key Features

| Feature                  | Implementation                                      |
|--------------------------|-----------------------------------------------------|
| Async Processing         | ThreadPoolTaskExecutor with configurable pool size   |
| Priority Queue           | PriorityBlockingQueue with FIFO within same priority |
| Retry + Backoff          | Exponential backoff: delay × multiplier^(attempt-1)  |
| Rate Limiting            | Per-minute task submission cap                       |
| State Machine            | Enforced state transitions in the Task entity        |
| Metrics Endpoint         | Real-time workers, queue size, throughput, averages   |
| Clean Error Handling     | Global @RestControllerAdvice with proper HTTP codes  |
| Docker Ready             | Multi-stage build with non-root user                 |

## API Reference

### Submit Task
```
POST /api/tasks
Content-Type: application/json

{
  "type": "REPORT_GENERATION",
  "payload": "{\"userId\": 42}",
  "maxRetries": 3,
  "priority": 5
}

→ 202 Accepted
{
  "taskId": "abc-123",
  "status": "QUEUED",
  "type": "REPORT_GENERATION",
  ...
}
```

### Check Status
```
GET /api/tasks/{taskId}

→ 200 OK
{
  "taskId": "abc-123",
  "status": "SUCCESS",
  "result": "Report generated successfully.",
  "retryCount": 1,
  "startedAt": "...",
  "finishedAt": "..."
}
```

### List Tasks
```
GET /api/tasks
GET /api/tasks?status=RUNNING
```

### Cancel Task
```
DELETE /api/tasks/{taskId}
```

### System Metrics
```
GET /api/metrics

→ 200 OK
{
  "activeWorkers": 2,
  "poolSize": 4,
  "queueSize": 7,
  "totalSubmitted": 150,
  "totalCompleted": 130,
  "totalFailed": 5,
  "averageProcessingTimeMs": 3200.5,
  "tasksByStatus": { "QUEUED": 7, "RUNNING": 2, ... },
  "tasksByType": { "REPORT_GENERATION": 45, ... },
  "tasksPerMinute": 12.0
}
```

### Task Types
`REPORT_GENERATION`, `EMAIL_SENDING`, `IMAGE_PROCESSING`, `PAYMENT_PROCESSING`, `DATA_EXPORT`, `ANALYTICS_JOB`

## Running

### With Maven
```bash
mvn clean package
java -jar target/task-processor-1.0.0.jar
```

### With Docker
```bash
docker build -t task-processor .
docker run -p 8080:8080 task-processor
```

### With Docker Compose
```bash
docker-compose up --build
```

### Quick Test
```bash
# Submit a task
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"type":"REPORT_GENERATION","payload":"{\"userId\":42}","priority":5}'

# Check metrics
curl http://localhost:8080/api/metrics
```

## Configuration

All settings in `application.properties`:

| Property                           | Default | Description                     |
|------------------------------------|---------|---------------------------------|
| `task.worker.pool-size`            | 4       | Number of worker threads        |
| `task.worker.queue-capacity`       | 100     | Thread pool queue capacity      |
| `task.retry.max-attempts`          | 3       | Default max retries             |
| `task.retry.initial-delay-ms`      | 1000    | First retry delay               |
| `task.retry.multiplier`            | 2.0     | Backoff multiplier              |
| `task.rate-limit.max-per-minute`   | 60      | Max task submissions per minute |

## Tech Stack

- **Framework**: Spring Boot 3.2
- **Concurrency**: ThreadPoolTaskExecutor + PriorityBlockingQueue
- **Database**: H2 (swap to PostgreSQL for production)
- **Build**: Maven
- **Logging**: SLF4J + Logback
- **Container**: Docker (multi-stage, non-root)
- **Testing**: JUnit 5 + MockMvc
